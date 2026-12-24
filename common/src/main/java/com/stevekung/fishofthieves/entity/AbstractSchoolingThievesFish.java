package com.stevekung.fishofthieves.entity;

import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.entity.ai.AbstractSchoolingThievesFishAi;
import com.stevekung.fishofthieves.entity.ai.AbstractThievesFishAi;
import com.stevekung.fishofthieves.entity.debug.SchoolingFishDebug;
import com.stevekung.fishofthieves.entity.variant.AbstractFishVariant;
import com.stevekung.fishofthieves.registry.FOTMemoryModuleTypes;
import com.stevekung.fishofthieves.registry.FOTSensorTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public abstract class AbstractSchoolingThievesFish<T extends AbstractFishVariant> extends AbstractFlockFish implements ThievesFish<T>
{
    private static final EntityDataAccessor<Boolean> TROPHY = SynchedEntityData.defineId(AbstractSchoolingThievesFish.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_FED = SynchedEntityData.defineId(AbstractSchoolingThievesFish.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> NO_FLIP = SynchedEntityData.defineId(AbstractSchoolingThievesFish.class, EntityDataSerializers.BOOLEAN);

    protected static final List<SensorType<? extends Sensor<? super AbstractFlockFish>>> SENSOR_TYPES = List.of(
            SensorType.NEAREST_LIVING_ENTITIES,
            FOTSensorTypes.NON_CREATIVE_NEAREST_PLAYERS,
            FOTSensorTypes.NEAREST_SCHOOLING_THIEVES_FISH,
            FOTSensorTypes.NEAREST_MAGMA_BLOCK,
            FOTSensorTypes.NEAREST_FLOCK_LEADER,
            SensorType.HURT_BY
    );
    protected static final List<MemoryModuleType<?>> MEMORY_TYPES = List.of(
            // Common AI
            MemoryModuleType.LOOK_TARGET,
            MemoryModuleType.WALK_TARGET,
            MemoryModuleType.NEAREST_LIVING_ENTITIES,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
            MemoryModuleType.PATH,

            // Avoid Repellent AI
            MemoryModuleType.NEAREST_REPELLENT,

            // Avoid Player AI
            MemoryModuleType.NEAREST_VISIBLE_PLAYER,
            MemoryModuleType.AVOID_TARGET,

            // Follow Flock AI
            FOTMemoryModuleTypes.SCHOOL_SIZE,
            FOTMemoryModuleTypes.FLOCK_LEADER,
            FOTMemoryModuleTypes.IS_FLOCK_LEADER,
            FOTMemoryModuleTypes.IS_FLOCK_FOLLOWER,
            FOTMemoryModuleTypes.FLOCK_FOLLOWERS,
            FOTMemoryModuleTypes.MERGE_FROM_OTHER_FLOCK,
            FOTMemoryModuleTypes.NEAREST_VISIBLE_SCHOOLING_THIEVES_FISH,
            FOTMemoryModuleTypes.FOLLOW_FLOCK_COOLDOWN_TICKS,
            FOTMemoryModuleTypes.NEAREST_VISIBLE_FLOCK_LEADER,

            // Tempting AI
            MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
            MemoryModuleType.IS_TEMPTED,
            MemoryModuleType.TEMPTING_PLAYER,
            MemoryModuleType.BREED_TARGET,
            MemoryModuleType.IS_PANICKING,

            // Jump AI
            MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS,
            FOTMemoryModuleTypes.BREACHED_TICK
    );

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final ResourceKey<T> resourceKey;
    private final DataComponentType<Holder<T>> dataComponentType;

    protected AbstractSchoolingThievesFish(EntityType<? extends AbstractSchoolingFish> entityType, Level level, ResourceKey<? extends Registry<T>> registryKey, ResourceKey<T> resourceKey, DataComponentType<Holder<T>> dataComponentType)
    {
        super(entityType, level);
        this.refreshDimensions();
        this.registryKey = registryKey;
        this.resourceKey = resourceKey;
        this.dataComponentType = dataComponentType;
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createAttributes()
    {
        return AbstractFish.createAttributes().add(Attributes.TEMPT_RANGE, 10.0);
    }

    @Override
    public ResourceKey<? extends Registry<T>> getRegistryKey()
    {
        return this.registryKey;
    }

    @Override
    public ResourceKey<T> getDefaultKey()
    {
        return this.resourceKey;
    }

    @Override
    @Nullable
    public <T2> T2 get(DataComponentType<? extends T2> dataComponentType)
    {
        return dataComponentType == this.dataComponentType ? castComponentValue(dataComponentType, this.getVariant()) : super.get(dataComponentType);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter dataComponentGetter)
    {
        var object = dataComponentGetter.get(this.dataComponentType);

        if (object == null)
        {
            this.setRandomVariant(this.registryAccess(), this.getRandom());
        }
        else
        {
            this.applyImplicitComponentIfPresent(dataComponentGetter, this.dataComponentType);
        }
        super.applyImplicitComponents(dataComponentGetter);
    }

    @Override
    protected <T2> boolean applyImplicitComponent(DataComponentType<T2> dataComponentType, T2 object)
    {
        if (dataComponentType == this.dataComponentType)
        {
            this.setVariant(castComponentValue(this.dataComponentType, object));
            return true;
        }
        else
        {
            return super.applyImplicitComponent(dataComponentType, object);
        }
    }

    @Override
    public void tick()
    {
        super.tick();
        SchoolingFishDebug.tick(this);

        if (this.isFollower() && this.hasLeader() && !this.getLeader().isAlive())
        {
            AbstractSchoolingThievesFishAi.resetMemories(this);
        }
        if (!this.level().isClientSide() && this.tickCount % 20 == 0 && this.isLeader())
        {
            this.removeMissingFollowers();
        }
    }

    @Override
    protected void registerGoals() {}

    @Override
    public void remove(Entity.RemovalReason reason)
    {
        if (!this.level().isClientSide())
        {
            this.stopFollowing();
        }
        super.remove(reason);
    }

    @Override
    public boolean isFollower()
    {
        return this.getBrain().hasMemoryValue(FOTMemoryModuleTypes.IS_FLOCK_FOLLOWER) && this.getBrain().getMemory(FOTMemoryModuleTypes.IS_FLOCK_FOLLOWER).orElse(false);
    }

    @Override
    public void stopFollowing()
    {
        if (this.hasLeader())
        {
            this.getLeader().removeFollower(this);
            this.getBrain().eraseMemory(FOTMemoryModuleTypes.FLOCK_LEADER);
            this.getBrain().eraseMemory(FOTMemoryModuleTypes.IS_FLOCK_FOLLOWER);
        }
    }

    @Override
    public boolean canBeFollowed()
    {
        return this.isLeader() && this.getSchoolSize() < this.getMaxSchoolSize();
    }

    @Override
    public boolean hasFollowers()
    {
        return this.getBrain().hasMemoryValue(FOTMemoryModuleTypes.FLOCK_FOLLOWERS) && !this.getFlockFollowers().isEmpty() && this.getSchoolSize() > 1;
    }

    @Override
    public boolean isLeader()
    {
        return this.getBrain().hasMemoryValue(FOTMemoryModuleTypes.IS_FLOCK_LEADER) && this.getBrain().getMemory(FOTMemoryModuleTypes.IS_FLOCK_LEADER).orElse(false);
    }

    public List<AbstractFlockFish> getFlockFollowers()
    {
        return this.getBrain().getMemory(FOTMemoryModuleTypes.FLOCK_FOLLOWERS).orElse(Collections.emptyList());
    }

    @Override
    public void startFollowingThievesFish(AbstractFlockFish leader)
    {
        this.getBrain().setMemory(FOTMemoryModuleTypes.FLOCK_LEADER, leader);
        this.getBrain().setMemory(FOTMemoryModuleTypes.IS_FLOCK_FOLLOWER, true);
        leader.getBrain().setMemory(FOTMemoryModuleTypes.IS_FLOCK_LEADER, true);
        leader.addFollower(this);
    }

    @Override
    public void addThievesFishFollowers(Stream<AbstractFlockFish> followers)
    {
        // Collect to a list first because the stream filters can depend on the memories that are changed below
        followers.limit((long) this.getMaxSchoolSize() - this.getSchoolSize()).filter(fish -> fish != this).toList().forEach(fish -> fish.startFollowingThievesFish(this));
    }

    @Override
    public boolean hasFollowCooldown()
    {
        return this.getBrain().hasMemoryValue(FOTMemoryModuleTypes.FOLLOW_FLOCK_COOLDOWN_TICKS);
    }

    @Override
    public boolean isSameType(AbstractFlockFish other)
    {
        return this.getType() == other.getType();
    }

    @Override
    public boolean hasLeader()
    {
        return this.getBrain().hasMemoryValue(FOTMemoryModuleTypes.FLOCK_LEADER);
    }

    @Nullable
    @Override
    public AbstractFlockFish getLeader()
    {
        return this.getBrain().getMemory(FOTMemoryModuleTypes.FLOCK_LEADER).orElse(null);
    }

    @Override
    public void addFollower(AbstractFlockFish follower)
    {
        var followers = new ArrayList<>(this.getFlockFollowers());

        if (!followers.contains(follower))
        {
            followers.add(follower);
            this.setFlockFollowers(followers);
        }
    }

    @Override
    public void removeFollower(AbstractFlockFish follower)
    {
        var followers = new ArrayList<>(this.getFlockFollowers());

        if (followers.remove(follower))
        {
            this.setFlockFollowers(followers);
        }
    }

    private void removeMissingFollowers()
    {
        var followers = new ArrayList<>(this.getFlockFollowers());

        if (followers.removeIf(fish -> fish.isRemoved() || fish.getLeader() != this))
        {
            this.setFlockFollowers(followers);
        }
    }

    private void setFlockFollowers(List<AbstractFlockFish> followers)
    {
        this.getBrain().setMemory(FOTMemoryModuleTypes.SCHOOL_SIZE, followers.size() + 1);

        if (followers.isEmpty())
        {
            this.getBrain().eraseMemory(FOTMemoryModuleTypes.FLOCK_FOLLOWERS);
            this.getBrain().eraseMemory(FOTMemoryModuleTypes.IS_FLOCK_LEADER);
        }
        else
        {
            this.getBrain().setMemory(FOTMemoryModuleTypes.FLOCK_FOLLOWERS, followers);
        }
    }

    @Override
    public int getSchoolSize()
    {
        return this.getBrain().hasMemoryValue(FOTMemoryModuleTypes.SCHOOL_SIZE) ? this.getBrain().getMemory(FOTMemoryModuleTypes.SCHOOL_SIZE).orElse(1) : 1;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(TROPHY, false);
        builder.define(HAS_FED, false);
        builder.define(NO_FLIP, false);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput valueOutput)
    {
        super.addAdditionalSaveData(valueOutput);
        VariantUtils.writeVariant(valueOutput, this.getVariant());
        valueOutput.putBoolean(TROPHY_TAG, this.isTrophy());
        valueOutput.putBoolean(HAS_FED_TAG, this.hasFed());
        valueOutput.putBoolean(NO_FLIP_TAG, this.isNoFlip());
    }

    @Override
    public void readAdditionalSaveData(ValueInput valueInput)
    {
        super.readAdditionalSaveData(valueInput);

        VariantUtils.readVariant(valueInput, this.getRegistryKey()).ifPresent(this::setVariant);
        this.setTrophy(valueInput.getBooleanOr(TROPHY_TAG, false));
        this.setHasFed(valueInput.getBooleanOr(HAS_FED_TAG, false));
        this.setNoFlip(valueInput.getBooleanOr(NO_FLIP_TAG, false));

        AbstractSchoolingThievesFishAi.resetMemories(this);
    }

    @Override
    public void saveToBucketTag(ItemStack itemStack)
    {
        super.saveToBucketTag(itemStack);
        itemStack.copyFrom(this.dataComponentType, this);
        this.saveToBucket(itemStack);
    }

    @Override
    public void loadFromBucketTag(CompoundTag compound)
    {
        super.loadFromBucketTag(compound);
        this.loadFromBucket(compound);
    }

    @Override
    public float getWalkTargetValue(BlockPos blockPos, LevelReader level)
    {
        if (AbstractThievesFishAi.isPosNearNearestRepellent(this, blockPos))
        {
            return -1.0F;
        }
        else
        {
            return super.getWalkTargetValue(blockPos, level);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand)
    {
        var itemStack = player.getItemInHand(hand);

        if (this.isFood(itemStack) && !this.isTrophy() && !this.hasFed() && !this.isTreasured())
        {
            if (!this.level().isClientSide())
            {
                this.growUp(player, itemStack);
            }
            this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount)
    {
        var hurt = super.hurtServer(serverLevel, source, amount);

        if (this.level().isClientSide())
        {
            return false;
        }
        else
        {
            if (hurt && source.getEntity() instanceof LivingEntity)
            {
                AbstractSchoolingThievesFishAi.wasHurtBy(this);
            }
            return hurt;
        }
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor accessor, DifficultyInstance difficulty, EntitySpawnReason entitySpawnReason, @Nullable SpawnGroupData spawnGroupData)
    {
        AbstractSchoolingThievesFishAi.initMemories(this);

        if (entitySpawnReason == EntitySpawnReason.BUCKET)
        {
            return spawnGroupData;
        }
        else
        {
            spawnGroupData = super.finalizeSpawn(accessor, difficulty, entitySpawnReason, spawnGroupData);
            return this.defaultFinalizeSpawn(accessor, this, entitySpawnReason, spawnGroupData);
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key)
    {
        if (TROPHY.equals(key))
        {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    protected void customServerAiStep(ServerLevel level)
    {
        super.customServerAiStep(level);
        this.setNoFlip(!this.needsSync && this.isFishBreached(this.getBrain()));
    }

    @Override
    public boolean isTrophy()
    {
        return this.entityData.get(TROPHY);
    }

    @Override
    public void setTrophy(boolean trophy)
    {
        if (trophy)
        {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(FishOfThieves.CONFIG.general.trophyMaxHealth);
        }
        this.entityData.set(TROPHY, trophy);
    }

    @Override
    public boolean hasFed()
    {
        return this.entityData.get(HAS_FED);
    }

    @Override
    public void setHasFed(boolean hasFed)
    {
        this.entityData.set(HAS_FED, hasFed);
    }

    @Override
    public void setNoFlip(boolean noFlip)
    {
        this.entityData.set(NO_FLIP, noFlip);
    }

    @Override
    public boolean isNoFlip()
    {
        return this.entityData.get(NO_FLIP);
    }

    @Override
    public float getGlowBrightness(float ageInTicks)
    {
        if (this.isTreasured())
        {
            return this.calculateTreasuredGlow(this.level(), this.blockPosition());
        }
        return ThievesFish.super.getGlowBrightness(ageInTicks);
    }

    private void growUp(Player player, ItemStack itemStack)
    {
        if (!player.getAbilities().instabuild)
        {
            itemStack.shrink(1);
        }
        if (this.random.nextInt(10) == 0)
        {
            this.setTrophy(true);
            this.setHasFed(true);
            this.setHealth(FishOfThieves.CONFIG.general.trophyMaxHealth);
        }
    }
}