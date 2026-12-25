package com.stevekung.fishofthieves.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.registry.FOTBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.Fluids;

/**
 * Replaces grass blocks around water with sand, only on the same level as the water surface so higher ground stays grassy.
 *
 * <p>This can't be a surface rule, they only see the chunk being generated so the water in neighboring chunks is unknown.
 * Runs once per chunk, the origin is the chunk corner, so the biome has to be checked per column instead of using a biome filter.</p>
 *
 * <p>Plants placed by this chunk can spread into the neighboring chunks, so the sand is also placed there first to prevent them from growing on it.
 * The width is picked from the block position, so every chunk gets the same result for the same column.</p>
 *
 * <p>Grass blocks left with sand on at least 3 sides are filled too, the random width would leave single blocks behind otherwise.</p>
 *
 * @param width how far the sand reaches inland from the water, sampled per column
 */
public record TropicalIslandShoreFeature(IntProvider width) implements Feature
{
    public static final MapCodec<TropicalIslandShoreFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    IntProviders.codec(1, 8).fieldOf("width").forGetter(TropicalIslandShoreFeature::width))
            .apply(instance, TropicalIslandShoreFeature::new));

    /**
     * The farthest distance that vegetation patches spread from their chunk
     */
    private static final int MARGIN = 7;
    /**
     * One more block on each side to know the neighbors of the outermost columns. With the maximum width, this must not reach more than 16 blocks outside the chunk
     */
    private static final int GRID_OFFSET = MARGIN + 1;
    private static final int GRID_SIZE = 16 + GRID_OFFSET * 2;
    private static final Identifier RANDOM_NAME = FishOfThieves.id("tropical_island_shore");

    @Override
    public MapCodec<? extends Feature> codec()
    {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin)
    {
        var mutablePos = new BlockPos.MutableBlockPos();
        var waterY = chunkGenerator.getSeaLevel() - 1;
        var positionalRandom = level.getLevel().getChunkSource().randomState().getOrCreateRandomFactory(RANDOM_NAME);
        var grass = new boolean[GRID_SIZE][GRID_SIZE];
        var sand = new boolean[GRID_SIZE][GRID_SIZE];
        var placed = false;

        for (var x = 0; x < GRID_SIZE; x++)
        {
            for (var z = 0; z < GRID_SIZE; z++)
            {
                mutablePos.set(origin.getX() + x - GRID_OFFSET, waterY, origin.getZ() + z - GRID_OFFSET);
                var blockState = level.getBlockState(mutablePos);

                if (blockState.is(Blocks.GRASS_BLOCK) && level.getBiome(mutablePos).is(FOTBiomes.TROPICAL_ISLAND))
                {
                    grass[x][z] = true;
                    sand[x][z] = isNearWater(level, mutablePos, this.width.sample(positionalRandom.at(mutablePos)));
                }
                else
                {
                    sand[x][z] = blockState.is(Blocks.SAND) || blockState.is(Blocks.SANDSTONE);
                }
            }
        }

        fillGaps(grass, sand);

        for (var x = 1; x < GRID_SIZE - 1; x++)
        {
            for (var z = 1; z < GRID_SIZE - 1; z++)
            {
                if (grass[x][z] && sand[x][z])
                {
                    mutablePos.set(origin.getX() + x - GRID_OFFSET, waterY, origin.getZ() + z - GRID_OFFSET);
                    var unsupported = FallingBlock.isFree(level.getBlockState(mutablePos.below()));
                    level.setBlock(mutablePos, (unsupported ? Blocks.SANDSTONE : Blocks.SAND).defaultBlockState(), Block.UPDATE_CLIENTS);
                    placed = true;
                }
            }
        }
        return placed;
    }

    /**
     * Filling a block can leave the next one surrounded, so this repeats until nothing changes.
     * It also makes the result not depend on which chunk is generated first.
     */
    private static void fillGaps(boolean[][] grass, boolean[][] sand)
    {
        boolean changed;

        do
        {
            changed = false;

            for (var x = 1; x < GRID_SIZE - 1; x++)
            {
                for (var z = 1; z < GRID_SIZE - 1; z++)
                {
                    if (!grass[x][z] || sand[x][z])
                    {
                        continue;
                    }

                    var sides = (sand[x - 1][z] ? 1 : 0) + (sand[x + 1][z] ? 1 : 0) + (sand[x][z - 1] ? 1 : 0) + (sand[x][z + 1] ? 1 : 0);

                    if (sides >= 3)
                    {
                        sand[x][z] = true;
                        changed = true;
                    }
                }
            }
        }
        while (changed);
    }

    private static boolean isNearWater(WorldGenLevel level, BlockPos pos, int width)
    {
        var waterPos = new BlockPos.MutableBlockPos();

        for (var x = -width; x <= width; x++)
        {
            for (var z = -width; z <= width; z++)
            {
                if (x * x + z * z > width * width)
                {
                    continue;
                }

                waterPos.set(pos.getX() + x, pos.getY(), pos.getZ() + z);

                // Only open water, not flooded caves under the island
                if (level.getFluidState(waterPos).is(Fluids.WATER) && level.isEmptyBlock(waterPos.setY(pos.getY() + 1)))
                {
                    return true;
                }
            }
        }
        return false;
    }
}