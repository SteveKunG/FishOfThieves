package com.stevekung.fishofthieves.forge;

import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.entity.shoal.Shoal;
import com.stevekung.fishofthieves.forge.mixin.MobBucketItemAccessor;
import com.stevekung.fishofthieves.registry.FOTGrassColorModifier;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;

public class FOTPlatformImpl
{
    public static boolean isModLoaded(String modId)
    {
        return ModList.get().isLoaded(modId);
    }

    public static boolean isDevelopment()
    {
        return !FMLEnvironment.production;
    }

    public static void addComposting(Item item, float value)
    {
        ComposterBlock.COMPOSTABLES.put(item, value);
    }

    public static void addFlammableBlock(Block block, int encouragement, int flammability)
    {
        var fireBlock = (FireBlock) Blocks.FIRE;
        fireBlock.setFlammable(block, encouragement, flammability);
    }

    public static EntityType<?> getMobInBucketItem(MobBucketItem bucket)
    {
        return ((MobBucketItemAccessor) bucket).invokeGetFishType();
    }

    public static SoundEvent getEmptySoundInBucketItem(MobBucketItem bucket)
    {
        return ((MobBucketItemAccessor) bucket).invokeGetEmptySound();
    }

    public static BiomeSpecialEffects.GrassColorModifier getTropicalIslandGrassColor()
    {
        return BiomeSpecialEffects.GrassColorModifier.create("FISHOFTHIEVES_TROPICAL_ISLAND", "fishofthieves_tropical_island", (x, z, grassColor) -> FOTGrassColorModifier.getGrassColor(x, z));
    }

    public static CreativeModeTab.Builder getCreativeTabBuilder()
    {
        return CreativeModeTab.builder();
    }

    public static void registerCriteriaTriggers(CriterionTrigger<?> trigger)
    {
        CriteriaTriggers.register(trigger);
    }

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BlockEntityType.BlockEntitySupplier<? extends T> factory, Block... validBlocks)
    {
        return BlockEntityType.Builder.<T>of(factory, validBlocks).build(null);
    }

    public static <T extends Entity> EntityType<T> createEntityType(EntityType.EntityFactory<T> entityFactory, EntityDimensions dimensions)
    {
        return EntityType.Builder.of(entityFactory, MobCategory.WATER_AMBIENT).sized(dimensions.width, dimensions.height).clientTrackingRange(4).build("");
    }

    public static <T extends Entity> EntityType<T> createEntityType(EntityType.EntityFactory<T> entityFactory, MobCategory mobCategory, EntityDimensions dimensions, int clientTrackingRange)
    {
        return EntityType.Builder.of(entityFactory, mobCategory).sized(dimensions.width, dimensions.height).clientTrackingRange(clientTrackingRange).build("");
    }

    public static <T extends BlockEntity> void registerBlockEntity(String key, BlockEntityType<T> type)
    {
        FishOfThievesForge.BLOCK_ENTITY_TYPE.register(key, () -> type);
    }

    public static <T extends Entity> void registerEntityType(String key, EntityType<T> type)
    {
        FishOfThievesForge.ENTITY.register(key, () -> type);
    }

    public static void registerBlock(String key, Block block)
    {
        FishOfThievesForge.BLOCK.register(key, () -> block);
    }

    public static void registerBlockWithItem(String key, Block block)
    {
        registerBlock(key, block);
        registerItem(key, new BlockItem(block, new Item.Properties()));
    }

    public static void registerItem(String key, Item item)
    {
        FishOfThievesForge.ITEM.register(key, () -> item);
    }

    public static void registerSoundEvent(SoundEvent soundEvent)
    {
        FishOfThievesForge.SOUND_EVENTS.register(soundEvent.getLocation().getPath(), () -> soundEvent);
    }

    public static void registerFeature(String key, Feature<?> feature)
    {
        FishOfThievesForge.FEATURES.register(key, () -> feature);
    }

    public static <U extends Sensor<?>> void registerSensorType(String key, SensorType<U> sensorType)
    {
        FishOfThievesForge.SENSOR_TYPES.register(key, () -> sensorType);
    }

    public static void registerMemoryModuleType(String key, MemoryModuleType<?> type)
    {
        FishOfThievesForge.MEMORY_MODULE_TYPES.register(key, () -> type);
    }

    public static <P extends TreeDecorator> void registerTreeDecoratorType(String key, TreeDecoratorType<P> type)
    {
        FishOfThievesForge.TREE_DECORATOR_TYPES.register(key, () -> type);
    }

    public static <P extends FoliagePlacer> void registerFoliagePlacerType(String key, FoliagePlacerType<P> type)
    {
        FishOfThievesForge.FOLIAGE_PLACER_TYPES.register(key, () -> type);
    }

    public static <P extends BlockStateProvider> void registerBlockStateProviderType(String key, BlockStateProviderType<P> type)
    {
        FishOfThievesForge.BLOCK_STATE_PROVIDER_TYPES.register(key, () -> type);
    }

    public static void registerMobEffect(int id, String key, MobEffect mobEffect)
    {
        FishOfThievesForge.MOB_EFFECTS.register(key, () -> mobEffect);
    }

    public static <T extends GameRules.Value<T>> GameRules.Key<T> registerGameRule(String name, GameRules.Category category, GameRules.Type<T> type)
    {
        return GameRules.register(FishOfThieves.MOD_RESOURCES + name, category, type);
    }

    public static GameRules.Type<GameRules.BooleanValue> getGameRuleBoolean(boolean defaultValue)
    {
        return GameRules.BooleanValue.create(defaultValue);
    }

    public static void sendFishingHookBait(FishingHook fishingHook)
    {
        if (fishingHook.level() instanceof ServerLevel serverLevel)
        {
            for (var serverPlayer : serverLevel.getPlayers(serverPlayer -> serverPlayer.isAlive() && serverPlayer.distanceTo(fishingHook) < 1024f))
            {
                if (FishOfThievesForge.INSTANCE.isRemotePresent(serverPlayer.connection.connection))
                {
                    FishOfThievesForge.sendToClient(new ReceiveFishingHookBaitPacket(fishingHook.getId(), fishingHook.fishofthieves$getBaitStack()), serverPlayer);
                }
            }
        }
    }

    public static void syncClientShoalFish(Shoal shoal, boolean forcedUpdate)
    {
        if (shoal.level() instanceof ServerLevel serverLevel)
        {
            for (var serverPlayer : serverLevel.getPlayers(serverPlayer -> serverPlayer.isAlive() && serverPlayer.distanceTo(shoal) < 1024f))
            {
                if (FishOfThievesForge.INSTANCE.isRemotePresent(serverPlayer.connection.connection))
                {
                    FishOfThievesForge.sendToClient(new SyncClientShoalPacket(shoal.getId(), shoal.getShoalFish(), forcedUpdate), serverPlayer);
                }
            }
        }
    }

    public static void sendShoalFish(Shoal shoal, ServerPlayer player)
    {
        FishOfThievesForge.sendToClient(new SyncClientShoalPacket(shoal.getId(), shoal.getShoalFish(), false), player);
    }

    public static void requestServerShoalFish(Shoal shoal)
    {
        var connection = Minecraft.getInstance().getConnection();

        if (connection != null && FishOfThievesForge.INSTANCE.isRemotePresent(connection.getConnection()))
        {
            FishOfThievesForge.sendToServer(new RequestServerShoalPacket(shoal.getId()));
        }
    }
}