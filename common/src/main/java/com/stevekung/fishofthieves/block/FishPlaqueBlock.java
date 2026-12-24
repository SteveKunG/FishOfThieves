package com.stevekung.fishofthieves.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.blockentity.FishPlaqueBlockEntity;
import com.stevekung.fishofthieves.entity.BucketableEntityType;
import com.stevekung.fishofthieves.registry.FOTBlockEntityTypes;
import com.stevekung.fishofthieves.registry.FOTRegistries;
import com.stevekung.fishofthieves.registry.FOTSoundEvents;
import com.stevekung.fishofthieves.registry.FOTTags;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

@SuppressWarnings("deprecation")
public class FishPlaqueBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
    private final Map<Direction, VoxelShape> aabb;
    private final Type type;
    public static final MapCodec<FishPlaqueBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Type.CODEC.fieldOf("type").forGetter(FishPlaqueBlock::getType)
    ).apply(instance, FishPlaqueBlock::new));
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty ROTATION = IntegerProperty.create("rotation", 1, 8);

    public FishPlaqueBlock(BlockBehaviour.Properties properties, Type type)
    {
        super(properties);
        this.type = type;
        this.aabb = type.aabb;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(WATERLOGGED, false).setValue(ROTATION, 1));
    }

    public Type getType()
    {
        return this.type;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction)
    {
        var adjacentBlock = adjacentState.getBlock();
        var isHorizontal = direction.getAxis().isHorizontal();
        var sameFacing = adjacentBlock instanceof FishPlaqueBlock && adjacentState.getValue(FACING) == state.getValue(FACING);

        if (this.type == Type.GILDED)
        {
            return direction.getAxis().isVertical() && adjacentState.isSolid() || adjacentBlock instanceof FishPlaqueBlock fishPlaqueBlock && isHorizontal && fishPlaqueBlock.type == Type.GILDED && sameFacing;
        }
        else if (adjacentBlock instanceof FishPlaqueBlock fishPlaqueBlock)
        {
            if (this.type == Type.WOODEN)
            {
                return isHorizontal && fishPlaqueBlock.type != Type.WOODEN && sameFacing;
            }
            else if (this.type == Type.IRON || this.type == Type.GOLDEN)
            {
                return fishPlaqueBlock.type != Type.WOODEN && sameFacing;
            }
            return sameFacing;
        }
        return super.skipRendering(state, adjacentState, direction);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new FishPlaqueBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return this.aabb.get(state.getValue(FACING));
    }

    @Override
    public InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        var item = itemStack.getItem();
        var blockEntity = level.getBlockEntity(pos);

        if (!(blockEntity instanceof FishPlaqueBlockEntity fishPlaque) || itemStack.is(FOTTags.Items.FISH_PLAQUE_BUCKET_BLACKLIST))
        {
            return InteractionResult.PASS;
        }
        else
        {
            if (fishPlaque.hasPlaqueData())
            {
                var entity = FishPlaqueBlockEntity.createEntity(fishPlaque, level);
                var interactionOptional = level.registryAccess().lookupOrThrow(FOTRegistries.FISH_PLAQUE_INTERACTION).listElements().map(Holder.Reference::value).filter(interaction -> fishPlaque.getEntityKeyFromPlaqueData().equals(interaction.entityType().toString())).findFirst();

                if (itemStack.is(interactionOptional.map(interaction -> BuiltInRegistries.ITEM.getValue(interaction.item())).orElse(Items.WATER_BUCKET)) && !fishPlaque.isWaxed())
                {
                    if (entity instanceof Bucketable bucketable)
                    {
                        var itemStack2 = bucketable.getBucketItemStack();
                        bucketable.saveToBucketTag(itemStack2);
                        level.playSound(player, pos, bucketable.getPickupSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                        var itemStack3 = ItemUtils.createFilledResult(itemStack, player, itemStack2, false);
                        player.setItemInHand(hand, itemStack3);
                        fishPlaque.clearDisplayEntity();
                        blockEntity.setChanged();
                        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                        return InteractionResult.SUCCESS;
                    }
                }
                else
                {
                    if (fishPlaque.isWaxed())
                    {
                        if (item instanceof AxeItem)
                        {
                            fishPlaque.setWaxed(false);
                            blockEntity.setChanged();

                            if (player instanceof ServerPlayer serverPlayer)
                            {
                                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, itemStack);
                            }

                            level.playSound(player, pos, FOTSoundEvents.FISH_PLAQUE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                            level.levelEvent(player, 3004, pos, 0);
                            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
                            itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                            return InteractionResult.SUCCESS;
                        }
                    }
                    else
                    {
                        if (item == Items.HONEYCOMB)
                        {
                            fishPlaque.setWaxed(true);
                            blockEntity.setChanged();

                            if (player instanceof ServerPlayer serverPlayer)
                            {
                                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, itemStack);
                            }

                            if (!player.getAbilities().instabuild)
                            {
                                itemStack.shrink(1);
                            }
                            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
                            level.levelEvent(player, LevelEvent.PARTICLES_AND_SOUND_WAX_ON, pos, 0);
                            return InteractionResult.SUCCESS;
                        }
                        level.playSound(player, pos, FOTSoundEvents.FISH_PLAQUE_ROTATE, SoundSource.BLOCKS, 1.0F, 1.0F);
                        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                        level.setBlock(pos, cycleRotation(state, player.isSecondaryUseActive()), Block.UPDATE_ALL);
                        return InteractionResult.SUCCESS;
                    }
                }
            }
            else
            {
                if (item instanceof MobBucketItem bucket)
                {
                    var scopedCollector = new ProblemReporter.ScopedCollector(fishPlaque.problemPath(), FishOfThieves.LOGGER);
                    var tagValueOutput = TagValueOutput.createWithContext(scopedCollector, level.registryAccess());
                    var entityType = bucket.type;
                    var entityKey = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();
                    var interactionOptional = level.registryAccess().lookupOrThrow(FOTRegistries.FISH_PLAQUE_INTERACTION).listElements().map(Holder.Reference::value).filter(interaction -> BuiltInRegistries.ENTITY_TYPE.getKey(entityType).equals(interaction.entityType())).findFirst();
                    tagValueOutput.putString("id", entityKey);

                    if (level instanceof ServerLevel serverLevel)
                    {
                        var entityToSave = ((BucketableEntityType<?>) entityType).fishofthieves$spawnByBucket(serverLevel, itemStack, null, EntitySpawnReason.BUCKET);

                        if (entityToSave == null)
                        {
                            return InteractionResult.PASS;
                        }

                        // Load entity data from bucket then merge into the main tag
                        if (entityToSave instanceof Bucketable bucketable)
                        {
                            var customData = itemStack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
                            bucketable.loadFromBucketTag(customData.copyTag());
                        }
                        entityToSave.saveWithoutId(tagValueOutput);
                        entityToSave.snapTo(pos, 0, 0); // Move entity position to this fish plaque pos
                        entityToSave.discard(); // Remove spawned entity from the world
                        fishPlaque.setPlaqueData(tagValueOutput.buildResult()); // Must set plaque data on the server side
                    }

                    level.playSound(player, pos, bucket.emptySound, SoundSource.BLOCKS, 1.0F, 1.0F);
                    blockEntity.setChanged();
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

                    if (!player.getAbilities().instabuild)
                    {
                        player.setItemInHand(hand, new ItemStack(interactionOptional.map(interaction -> BuiltInRegistries.ITEM.getValue(interaction.item())).orElse(Items.WATER_BUCKET)));
                    }
                    if (!level.isClientSide())
                    {
                        player.awardStat(Stats.ITEM_USED.get(item));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType)
    {
        if (level.isClientSide())
        {
            return createTickerHelper(blockEntityType, FOTBlockEntityTypes.FISH_PLAQUE, FishPlaqueBlockEntity::animation);
        }
        return null;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        var blockPos = context.getClickedPos();
        var blockState = this.defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(blockPos));
        var fluidState = context.getLevel().getFluidState(blockPos);
        var levelReader = context.getLevel();
        var directions = context.getNearestLookingDirections();

        for (var direction : directions)
        {
            if (direction.getAxis().isHorizontal())
            {
                var opposite = direction.getOpposite();
                blockState = blockState.setValue(FACING, opposite);

                if (blockState.canSurvive(levelReader, blockPos))
                {
                    return blockState.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
                }
            }
        }
        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        var direction = state.getValue(FACING);
        var blockPos = pos.relative(direction.getOpposite());
        var blockState = level.getBlockState(blockPos);
        return blockState.isFaceSturdy(level, blockPos, direction);
    }

    @Override
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving)
    {
        var blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof FishPlaqueBlockEntity)
        {
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }

    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience)
    {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
        this.spawnFish(state, level, pos, level.getBlockEntity(pos));
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool)
    {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);

        if (!level.isClientSide())
        {
            this.spawnFish(state, level, pos, blockEntity);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos currentPos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource randomSource)
    {
        if (state.getValue(WATERLOGGED))
        {
            scheduledTickAccess.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, currentPos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, currentPos, direction, neighborPos, neighborState, randomSource);
    }

    @Override
    public FluidState getFluidState(BlockState state)
    {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean isPossibleToRespawnInThis(BlockState blockState)
    {
        return true;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction)
    {
        var blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof FishPlaqueBlockEntity fishPlaque && fishPlaque.hasPlaqueData())
        {
            return state.getValue(FishPlaqueBlock.ROTATION);
        }
        return 0;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec()
    {
        return CODEC;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston)
    {
        if (!level.isClientSide())
        {
            var hasSignal = level.hasNeighborSignal(pos);

            if (hasSignal != state.getValue(POWERED))
            {
                level.setBlock(pos, state.setValue(POWERED, hasSignal), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation)
    {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror)
    {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, WATERLOGGED, ROTATION, POWERED);
    }

    private void spawnFish(BlockState state, Level level, BlockPos pos, BlockEntity blockEntity)
    {
        if (blockEntity instanceof FishPlaqueBlockEntity fishPlaque && fishPlaque.hasPlaqueData())
        {
            var entity = FishPlaqueBlockEntity.createEntity(fishPlaque, level);

            if (entity == null)
            {
                return;
            }

            var direction = state.getValue(FACING);
            var random = level.getRandom().nextDouble() * 0.1 + 0.2;

            if (!state.getValue(WATERLOGGED))
            {
                entity.setAirSupply(100);
            }

            entity.setId(level.getNextEntityId());
            entity.snapTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, direction.toYRot(), 0.0f);
            entity.setDeltaMovement(level.getRandom().triangle(direction.getStepX() * random, 0.0172275), 0.4, level.getRandom().triangle(direction.getStepZ() * random, 0.0172275));
            level.addFreshEntity(entity);
        }
    }

    private static BlockState cycleRotation(BlockState state, boolean backwards)
    {
        return state.setValue(FishPlaqueBlock.ROTATION, getRelative(FishPlaqueBlock.ROTATION.getPossibleValues(), state.getValue(FishPlaqueBlock.ROTATION), backwards));
    }

    private static <T> T getRelative(Iterable<T> allowedValues, @Nullable T currentValue, boolean backwards)
    {
        return backwards ? Util.findPreviousInIterable(allowedValues, currentValue) : Util.findNextInIterable(allowedValues, currentValue);
    }

    public enum Type implements StringRepresentable
    {
        WOODEN(new EnumMap<>(Map.of(Direction.NORTH, Block.box(0.0, 4, 14.0, 16.0, 12, 16.0), Direction.SOUTH, Block.box(0.0, 4, 0.0, 16.0, 12, 2.0), Direction.EAST, Block.box(0.0, 4, 0.0, 2.0, 12, 16.0), Direction.WEST, Block.box(14.0, 4, 0.0, 16.0, 12, 16.0)))),
        IRON(new EnumMap<>(Map.of(Direction.NORTH, Block.box(0, 3, 13, 16, 13, 16), Direction.SOUTH, Block.box(0, 3, 0, 16, 13, 3), Direction.EAST, Block.box(0, 3, 0, 3, 13, 16), Direction.WEST, Block.box(13, 3, 0, 16, 13, 16)))),
        GOLDEN(new EnumMap<>(Map.of(Direction.NORTH, Block.box(0, 3, 13, 16, 13, 16), Direction.SOUTH, Block.box(0, 3, 0, 16, 13, 3), Direction.EAST, Block.box(0, 3, 0, 3, 13, 16), Direction.WEST, Block.box(13, 3, 0, 16, 13, 16)))),
        GILDED(new EnumMap<>(Map.of(Direction.NORTH, Shapes.join(Block.box(0, 3, 13, 16, 13, 16), Block.box(1, 13, 14, 15, 15, 16), BooleanOp.OR), Direction.SOUTH, Shapes.join(Block.box(0, 3, 0, 16, 13, 3), Block.box(1, 13, 0, 15, 15, 2), BooleanOp.OR), Direction.EAST, Shapes.join(Block.box(0, 3, 0, 3, 13, 16), Block.box(0, 13, 1, 2, 15, 15), BooleanOp.OR), Direction.WEST, Shapes.join(Block.box(13, 3, 0, 16, 13, 16), Block.box(14, 13, 1, 16, 15, 15), BooleanOp.OR))));

        private final Map<Direction, VoxelShape> aabb;
        public static final StringRepresentable.EnumCodec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        Type(Map<Direction, VoxelShape> aabb)
        {
            this.aabb = aabb;
        }

        @Override
        public String getSerializedName()
        {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}