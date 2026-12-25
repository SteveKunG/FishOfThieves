package com.stevekung.fishofthieves.shoal;

import com.stevekung.fishofthieves.FOTPlatform;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.registry.FOTBlocks;
import com.stevekung.fishofthieves.registry.FOTEntities;
import com.stevekung.fishofthieves.registry.FOTTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ShoalSpawner
{
    @Nullable
    public static BlockPos spawn(ServerLevel level, int x, int z)
    {
        return spawn(level, x, z, blockPos -> true);
    }

    @Nullable
    private static BlockPos spawn(ServerLevel level, int x, int z, Predicate<BlockPos> posPredicate)
    {
        var blockPos = level.getBlockRandomPos(x, level.getSeaLevel(), z, 0);
        return posPredicate.test(blockPos) ? spawnShoalAtSuitablePos(level, blockPos) : null;
    }

    /**
     * Maps are aligned to a fixed grid, and vanilla removes any decoration further than 63 map pixels from the map center.
     * A shoal located on the outermost pixels of its map will never have an icon.
     *
     * @see net.minecraft.world.level.saveddata.maps.MapItemSavedData#createFresh
     * @see net.minecraft.world.level.saveddata.maps.MapItemSavedData#addDecoration
     */
    public static boolean isVisibleOnMap(BlockPos blockPos, byte zoom)
    {
        return isVisibleOnMapAxis(blockPos.getX(), zoom) && isVisibleOnMapAxis(blockPos.getZ(), zoom);
    }

    private static boolean isVisibleOnMapAxis(int coordinate, byte zoom)
    {
        var blocksPerPixel = 1 << zoom;
        var distanceFromCenter = Math.floorMod(coordinate + 64, 128 * blocksPerPixel) - 64 * blocksPerPixel;
        return Math.abs(distanceFromCenter) <= 63 * blocksPerPixel;
    }

    public static Optional<BlockPos> findFarthest(Predicate<Holder<PoiType>> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int minimumDistance, int maximumDistance, PoiManager poiManager)
    {
        return getInRange(typePredicate, pos, minimumDistance, maximumDistance, poiManager).map(PoiRecord::getPos).filter(posPredicate).max(Comparator.comparingDouble(blockPos2 -> blockPos2.distSqr(pos)));
    }

    private static Stream<PoiRecord> getInRange(Predicate<Holder<PoiType>> typePredicate, BlockPos center, int minimumDistance, int maximumDistance, PoiManager poiManager)
    {
        var minSum = minimumDistance * minimumDistance;
        var maxSum = maximumDistance * maximumDistance;
        return getInSquare(typePredicate, center, maximumDistance, poiManager).filter(poiRecord ->
        {
            var blockPos = poiRecord.getPos();

            if (FOTPlatform.isDevelopment())
            {
                FishOfThieves.LOGGER.debug("minSum {} <= {}: {}", blockPos.distSqr(center), minSum, blockPos.distSqr(center) >= minSum);
                FishOfThieves.LOGGER.debug("maxSum {} <= {}: {}", blockPos.distSqr(center), maxSum, blockPos.distSqr(center) <= maxSum);
            }
            return blockPos.distSqr(center) >= minSum && blockPos.distSqr(center) <= maxSum;
        });
    }

    private static Stream<PoiRecord> getInSquare(Predicate<Holder<PoiType>> typePredicate, BlockPos center, int maximumDistance, PoiManager poiManager)
    {
        var chunkRadius = Math.floorDiv(maximumDistance, 16) + 1;
        return ChunkPos.rangeClosed(new ChunkPos(center), chunkRadius).flatMap(chunkPos -> poiManager.getInChunk(typePredicate, chunkPos, PoiManager.Occupancy.ANY)).filter(poiRecord ->
        {
            var pos = poiRecord.getPos();
            var dx = Math.abs(pos.getX() - center.getX());
            var dz = Math.abs(pos.getZ() - center.getZ());

            if (FOTPlatform.isDevelopment())
            {
                FishOfThieves.LOGGER.debug("dx: {}", dx);
                FishOfThieves.LOGGER.debug("dz: {}", dz);
                FishOfThieves.LOGGER.debug("maximumDistance: {}", maximumDistance);
                FishOfThieves.LOGGER.debug("logic maximumDistance: {}", dx <= maximumDistance && dz <= maximumDistance);
            }
            return dx <= maximumDistance && dz <= maximumDistance;
        });
    }

    public static BlockPos attemptSpawnShoal(ServerLevel serverLevel, Predicate<BlockPos> posPredicate, BlockPos blockPos, int maxAttempt)
    {
        if (maxAttempt > 0)
        {
            BlockPos shoalPos = null;
            var currentChunkPos = new ChunkPos(blockPos);

            for (var chunkPos : ChunkPos.rangeClosed(currentChunkPos, 8).toList())
            {
                shoalPos = ShoalSpawner.spawn(serverLevel, chunkPos.getMinBlockX(), chunkPos.getMinBlockZ(), posPredicate);

                if (shoalPos != null)
                {
                    break;
                }
            }

            if (shoalPos == null)
            {
                FishOfThieves.LOGGER.debug("Shoal spawning attempt: {}", maxAttempt);
                return attemptSpawnShoal(serverLevel, posPredicate, blockPos, maxAttempt - 1);
            }
            else
            {
                FishOfThieves.LOGGER.debug("Attempted to spawn shoal at: {}", shoalPos.below());
                return shoalPos.below();
            }
        }
        FishOfThieves.LOGGER.debug("Cannot spawn shoal any further at: {}", blockPos);
        return null;
    }

    @Nullable
    private static BlockPos spawnShoalAtSuitablePos(ServerLevel level, BlockPos pos)
    {
        var blockPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        var biome = level.getBiome(blockPos);
        var isException = biome.is(FOTTags.Biomes.SHOAL_CANNOT_SPAWN);

        if (isException || !biome.is(FOTTags.Biomes.SPAWNS_SHOAL) || findNearestExistingShoal(level, blockPos).isPresent())
        {
            return null;
        }

        var belowState = level.getBlockState(blockPos.below());

        if (belowState.is(Blocks.ICE))
        {
            blockPos = blockPos.below();
        }

        if ((isOpenWater(level, blockPos) || belowState.is(Blocks.ICE)) && ShoalChance.canSpawnAt(level, blockPos))
        {
            level.setBlock(blockPos.below(), FOTBlocks.SHOAL.defaultBlockState(), Block.UPDATE_ALL);

            var shoal = FOTEntities.SHOAL.create(level);
            shoal.moveTo(blockPos.getX() + 0.5d, blockPos.getY() - 0.75d, blockPos.getZ() + 0.5d, 0, 0);
            shoal.createNaturalSpawn(true);
            level.addFreshEntity(shoal);

            FishOfThieves.LOGGER.debug("Spawn shoal at region {}, {}, {}, {}", biome.unwrapKey().orElseThrow().location(), blockPos.getX(), blockPos.getY(), blockPos.getZ());

            //noinspection ConstantValue
            if (FishOfThieves.CONFIG.debug.spawnBeaconAtShoal && FOTPlatform.isDevelopment())
            {
                spawnBeacon(level, blockPos);
            }
            return blockPos;
        }
        return null;
    }

    private static Optional<BlockPos> findNearestExistingShoal(ServerLevel level, BlockPos pos)
    {
        var optional = level.getPoiManager().findClosest(holder -> holder.is(FOTTags.PoiTypes.SHOAL), blockPos -> level.getBlockState(blockPos.above(1)).is(Blocks.ICE) || blockPos.getY() == level.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) - 1, pos, FishOfThieves.CONFIG.shoal.spreadDistance, PoiManager.Occupancy.ANY);
        return optional.map(blockPos -> blockPos.above(1));
    }

    private static boolean isOpenWater(ServerLevel level, BlockPos pos)
    {
        for (var blockPos : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 0, 2)))
        {
            var blockState = level.getBlockState(blockPos);
            var relativeY = blockPos.getY() - pos.getY();

            // Water layers
            if (relativeY <= -1)
            {
                var fluidState = blockState.getFluidState();

                if (!fluidState.is(FluidTags.WATER) || !fluidState.isSource() || !blockState.getCollisionShape(level, blockPos).isEmpty())
                {
                    return false;
                }
            }
            // Air layer
            else
            {
                if (!level.canSeeSky(blockPos) || !blockState.isAir())
                {
                    return false;
                }
            }
        }
        return true;
    }

    private static void spawnBeacon(ServerLevel level, BlockPos blockPos)
    {
        for (var blockPos1 : BlockPos.betweenClosed(blockPos.offset(-1, -5, -1), blockPos.offset(1, -5, 1)))
        {
            level.setBlock(blockPos1, Blocks.IRON_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        }
        level.setBlock(blockPos.below(4), Blocks.BEACON.defaultBlockState(), Block.UPDATE_ALL);
    }
}