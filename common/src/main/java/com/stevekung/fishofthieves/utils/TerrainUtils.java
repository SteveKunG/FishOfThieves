package com.stevekung.fishofthieves.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;
import java.util.function.Predicate;

public final class TerrainUtils
{
    private static final OverworldBiomeBuilder OVERWORLD_BUILDER = new OverworldBiomeBuilder();

    public static Continentalness getContinentalness(ServerLevel level, BlockPos blockPos)
    {
        var continentalness = Climate.unquantizeCoord(TerrainUtils.getTargetPoint(level, blockPos).continentalness());
        return Continentalness.byName(TerrainUtils.OVERWORLD_BUILDER.getDebugStringForContinentalness(continentalness));
    }

    public static PeakTypes getPeakTypes(ServerLevel level, BlockPos blockPos)
    {
        var weirdness = Climate.unquantizeCoord(TerrainUtils.getTargetPoint(level, blockPos).weirdness());
        var peakTypes = NoiseRouterData.peaksAndValleys(weirdness);
        return PeakTypes.byName(OverworldBiomeBuilder.getDebugStringForPeaksAndValleys(peakTypes));
    }

    public static boolean isInFeature(ServerLevel level, BlockPos blockPos, TagKey<Structure> tagKey)
    {
        return level.structureManager().getStructureWithPieceAt(blockPos, tagKey).isValid();
    }

    public static Optional<BlockPos> lookForBlock(ServerLevel level, BlockPos blockPos, int range, Predicate<BlockPos> posFilter)
    {
        return level.findBlocksInBoxByManhattanDistance(blockPos, range, range).filterPos(posFilter).findFirst();
    }

    public static boolean lookForBlocksWithSize(BlockPos blockPos, int range, int maxSize, Predicate<BlockPos> posFilter)
    {
        var size = 0;

        for (var blockPos2 : BlockPos.withinBoxByManhattanDistance(blockPos, range, range, range))
        {
            if (!posFilter.test(blockPos2))
            {
                continue;
            }
            if (++size >= maxSize)
            {
                return true;
            }
        }
        return false;
    }

    private static Climate.TargetPoint getTargetPoint(ServerLevel level, BlockPos blockPos)
    {
        var chunkX = QuartPos.fromBlock(blockPos.getX());
        var chunkY = QuartPos.fromBlock(blockPos.getY());
        var chunkZ = QuartPos.fromBlock(blockPos.getZ());
        var chunkSource = level.getChunkSource();
        var samplerContext = SamplerContext.builder().enableCaches().build();
        var randomState = chunkSource.randomState();
        var sampler = randomState.createClimateSampler(samplerContext);
        return sampler.sample(chunkX, chunkY, chunkZ);
    }
}