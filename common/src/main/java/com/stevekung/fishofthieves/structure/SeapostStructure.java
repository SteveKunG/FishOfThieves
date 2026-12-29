package com.stevekung.fishofthieves.structure;

import com.mojang.serialization.MapCodec;
import com.stevekung.fishofthieves.registry.FOTStructures;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

public class SeapostStructure extends Structure
{
    public static final MapCodec<SeapostStructure> CODEC = simpleCodec(SeapostStructure::new);

    public SeapostStructure(Structure.StructureSettings structureSettings)
    {
        super(structureSettings);
    }

    @Override
    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context)
    {
        return onTopOfChunkCenter(context, Heightmap.Types.OCEAN_FLOOR_WG, builder -> this.generatePieces(builder, context));
    }

    @Override
    public BoundingBox adjustBoundingBox(BoundingBox boundingBox)
    {
        // Chunks outside the bounding box don't know about the seapost, make room for the whole slope
        return boundingBox.inflatedBy(SeapostBeardifier.SLOPE_RADIUS);
    }

    @Override
    public void afterPlace(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource random, BoundingBox boundingBox, ChunkPos chunkPos, PiecesContainer pieces)
    {
        for (var piece : pieces.pieces())
        {
            if (piece instanceof SeapostPieces.SeapostPiece seapostPiece && seapostPiece.isBase())
            {
                SeapostBeardifier.placeStone(level, piece.getBoundingBox(), boundingBox, random);
            }
        }
    }

    private void generatePieces(StructurePiecesBuilder builder, Structure.GenerationContext context)
    {
        var rotation = Rotation.getRandom(context.random());
        var blockPos = context.chunkPos().getMiddleBlockPosition(context.chunkGenerator().getSeaLevel() - 4);
        SeapostPieces.addPieces(context.structureTemplateManager(), blockPos, rotation, builder);
    }

    @Override
    public StructureType<?> type()
    {
        return FOTStructures.Type.SEAPOST;
    }
}