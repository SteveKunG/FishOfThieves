package com.stevekung.fishofthieves.structure;

import com.stevekung.fishofthieves.registry.FOTTags;
import com.stevekung.fishofthieves.registry.FOTTerrainAdjustments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Terrain adaptation for {@link FOTTerrainAdjustments#SEAPOST}.<br>
 * Raises the sea floor into a slope around the base platform, and clears the terrain around the seapost above it.
 */
public class SeapostBeardifier
{
    // How far the slope can reach from the base platform
    public static final int SLOPE_RADIUS = 18;
    private static final int CLEAR_RADIUS = 12;
    // The base platform has rounded corners
    private static final int CORNER_RADIUS = 9;
    // Height of the slope at the edge of the base platform, measured from its bottom layer
    private static final double SLOPE_HEIGHT = 5.0;
    private static final double MAX_SLOPE_HEIGHT = 9.0;
    // How much lower the slope aims for at its far end, so it always goes under the sea floor instead of ending with a step
    private static final double SLOPE_DROP = 11.0;
    // Terrain below this depth starts to fade out, so it doesn't fill caves deep under the sea floor
    private static final int FULL_DEPTH = 16;
    private static final int MAX_DEPTH = 24;
    // Average distance that the slope is covered with stone, and how deep it goes
    private static final double STONE_DISTANCE = 8.0;
    private static final int STONE_DEPTH = 6;
    // How much of the stone is mixed with blocks from the surrounding sea floor at STONE_DISTANCE, it fades out towards the base platform
    private static final double TERRAIN_BLEND = 0.8;
    // Neighbor chunks are the furthest that can be read while placing features
    private static final int SAMPLE_RADIUS = 16;
    // Sampled at world position, every seapost has a different slope
    private static final SimplexNoise NOISE = new SimplexNoise(new XoroshiroRandomSource(26384127L), true);

    private final List<BoundingBox> bases;
    private final List<BoundingBox> seaposts;

    private SeapostBeardifier(List<BoundingBox> bases, List<BoundingBox> seaposts)
    {
        this.bases = bases;
        this.seaposts = seaposts;
    }

    @Nullable
    public static SeapostBeardifier create(StructureManager structureManager, ChunkPos chunkPos)
    {
        var bases = new ArrayList<BoundingBox>();
        var seaposts = new ArrayList<BoundingBox>();

        for (var structureStart : structureManager.startsForStructure(chunkPos.x(), chunkPos.z(), structure -> structure.terrainAdaptation() == FOTTerrainAdjustments.SEAPOST))
        {
            for (var piece : structureStart.getPieces())
            {
                if (piece instanceof SeapostPieces.SeapostPiece seapostPiece && piece.isCloseToChunk(chunkPos, SLOPE_RADIUS))
                {
                    (seapostPiece.isBase() ? bases : seaposts).add(piece.getBoundingBox());
                }
            }
        }
        return bases.isEmpty() && seaposts.isEmpty() ? null : new SeapostBeardifier(bases, seaposts);
    }

    /**
     * Everything outside of this box is not affected by the seapost.
     */
    public BoundingBox getAffectedBox()
    {
        var boxes = new ArrayList<BoundingBox>();

        for (var box : this.bases)
        {
            boxes.add(box.inflatedBy(SLOPE_RADIUS, MAX_DEPTH, SLOPE_RADIUS));
        }
        for (var box : this.seaposts)
        {
            boxes.add(box.inflatedBy(CLEAR_RADIUS));
        }
        return BoundingBox.encapsulatingBoxes(boxes).orElseThrow();
    }

    public double compute(int x, int y, int z)
    {
        var density = 0.0;

        for (var box : this.bases)
        {
            density += getSlope(box, x, y, z);
        }
        for (var box : this.seaposts)
        {
            density += getClear(box, x, y, z);
        }
        return density;
    }

    /**
     * Replaces the loose blocks on top of the slope with stone, mixed with more and more blocks from the surrounding sea floor further away from the base platform.
     */
    public static void placeStone(WorldGenLevel level, BoundingBox base, BoundingBox chunkBox, RandomSource random)
    {
        var mutablePos = new BlockPos.MutableBlockPos();

        for (var x = Math.max(base.minX() - SLOPE_RADIUS, chunkBox.minX()); x <= Math.min(base.maxX() + SLOPE_RADIUS, chunkBox.maxX()); x++)
        {
            for (var z = Math.max(base.minZ() - SLOPE_RADIUS, chunkBox.minZ()); z <= Math.min(base.maxZ() + SLOPE_RADIUS, chunkBox.maxZ()); z++)
            {
                var distance = getSlopeDistance(base, x, z) + random.nextDouble() * 3.0;

                if (distance > STONE_DISTANCE)
                {
                    continue;
                }

                var blockState = shouldBlend(x, z, distance, random) ? sampleSeaFloor(level, base, x, z, random) : Blocks.STONE.defaultBlockState();
                moveToSurface(level, base, mutablePos.set(x, base.maxY(), z));

                for (var i = 0; i < STONE_DEPTH && isLoose(level.getBlockState(mutablePos)); i++)
                {
                    level.setBlock(mutablePos, blockState, Block.UPDATE_CLIENTS);
                    mutablePos.move(Direction.DOWN);
                }
            }
        }
    }

    /**
     * Uses noise instead of only random, so the blocks form patches.
     */
    private static boolean shouldBlend(int x, int z, double distance, RandomSource random)
    {
        var patch = NOISE.get(x / 5.0 + 64.0, z / 5.0 + 64.0) * 0.5 + 0.5;
        return patch * 0.8 + random.nextDouble() * 0.2 < Mth.clampedMap(distance, 0.0, STONE_DISTANCE, 0.0, TERRAIN_BLEND);
    }

    /**
     * Walks away from the base platform and gets the first block of the sea floor that isn't covered with stone, or stone if there is none.
     */
    private static BlockState sampleSeaFloor(WorldGenLevel level, BoundingBox base, int x, int z, RandomSource random)
    {
        var directionX = (double) x - Math.clamp(x, base.minX() + CORNER_RADIUS, base.maxX() - CORNER_RADIUS);
        var directionZ = (double) z - Math.clamp(z, base.minZ() + CORNER_RADIUS, base.maxZ() - CORNER_RADIUS);
        var length = Math.max(1.0, Math.sqrt(directionX * directionX + directionZ * directionZ));
        var mutablePos = new BlockPos.MutableBlockPos();

        // Starts at a random step, so the edges between different blocks are not straight lines
        for (var i = 1 + random.nextInt(3); i <= SAMPLE_RADIUS; i++)
        {
            var sampleX = x + Mth.floor(directionX / length * i + 0.5);
            var sampleZ = z + Mth.floor(directionZ / length * i + 0.5);

            // Stone is placed up to this distance, neighbor chunks could already have it
            if (getSlopeDistance(base, sampleX, sampleZ) <= STONE_DISTANCE)
            {
                continue;
            }

            moveToSurface(level, base, mutablePos.set(sampleX, base.maxY(), sampleZ));
            var blockState = level.getBlockState(mutablePos);

            // Skip suspicious blocks, and dry land such as grass on an island
            if (isLoose(blockState) && !blockState.hasBlockEntity() && level.getFluidState(mutablePos.move(Direction.UP)).is(Fluids.WATER))
            {
                return blockState;
            }
        }
        return Blocks.STONE.defaultBlockState();
    }

    private static void moveToSurface(WorldGenLevel level, BoundingBox base, BlockPos.MutableBlockPos mutablePos)
    {
        while (mutablePos.getY() > base.minY() - MAX_DEPTH && !level.getBlockState(mutablePos).is(BlockTags.BLOCKS_MOTION))
        {
            mutablePos.move(Direction.DOWN);
        }
    }

    private static boolean isLoose(BlockState blockState)
    {
        return blockState.is(FOTTags.Blocks.SEAPOST_SLOPE_REPLACEABLES);
    }

    private static double getSlope(BoundingBox box, int x, int y, int z)
    {
        var height = y - box.minY();

        if (height > MAX_SLOPE_HEIGHT || height <= -MAX_DEPTH)
        {
            return 0.0;
        }

        var distance = getSlopeDistance(box, x, z);

        if (distance >= SLOPE_RADIUS)
        {
            return 0.0;
        }

        var progress = Math.max(0.0, distance / SLOPE_RADIUS);
        var slopeHeight = distance < 0.0 ? Math.min(SLOPE_HEIGHT - distance, MAX_SLOPE_HEIGHT) : SLOPE_HEIGHT - SLOPE_DROP * progress;
        return Math.clamp((slopeHeight - height) / 3.0, 0.0, 1.0) * (1.0 - progress) * Mth.clampedMap(-height, FULL_DEPTH, MAX_DEPTH, 1.0, 0.0);
    }

    /**
     * Distance from the edge of the base platform with some noise, negative value is inside.
     */
    private static double getSlopeDistance(BoundingBox box, int x, int z)
    {
        var distance = getHorizontalDistance(box, x, z, CORNER_RADIUS) - CORNER_RADIUS;

        if (distance >= SLOPE_RADIUS)
        {
            return distance;
        }

        // The noise fades out at the far end, otherwise the slope could be cut off there
        var fade = Mth.clampedMap(distance, SLOPE_RADIUS * 0.5, SLOPE_RADIUS, 1.0, 0.0);
        return distance + (NOISE.get(x / 16.0, z / 16.0) * 3.5 + NOISE.get(x / 6.0, z / 6.0) * 1.5) * fade;
    }

    private static double getClear(BoundingBox box, int x, int y, int z)
    {
        var height = y - box.minY() + 0.5;

        if (height < 0.0 || height >= CLEAR_RADIUS)
        {
            return 0.0;
        }

        var distance = getHorizontalDistance(box, x, z, 0);

        if (distance >= CLEAR_RADIUS)
        {
            return 0.0;
        }

        // Same falloff as the upper half of vanilla beard
        var lengthSquared = distance * distance + height * height;
        return -height / Math.sqrt(lengthSquared * 2.0) * Math.exp(-lengthSquared / 16.0) * 0.8;
    }

    private static double getHorizontalDistance(BoundingBox box, int x, int z, int inset)
    {
        var distanceX = Math.max(0, Math.max(box.minX() + inset - x, x - box.maxX() + inset));
        var distanceZ = Math.max(0, Math.max(box.minZ() + inset - z, z - box.maxZ() + inset));
        return Math.sqrt(distanceX * distanceX + distanceZ * distanceZ);
    }
}