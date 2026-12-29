package com.stevekung.fishofthieves.mixin.level.levelgen;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.stevekung.fishofthieves.registry.FOTTerrainAdjustments;
import com.stevekung.fishofthieves.structure.SeapostBeardifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;
import java.util.function.Predicate;

@Mixin(Beardifier.class)
class MixinBeardifier
{
    @Shadow
    @Final
    List<Beardifier.Rigid> pieces;

    @Shadow
    @Final
    List<JigsawJunction> junctions;

    @Shadow
    @Final
    @Nullable
    BoundingBox affectedBox;

    @Unique
    @Nullable
    private SeapostBeardifier seapostBeardifier;

    /**
     * Vanilla throws an exception on unknown terrain adjustment, seaposts must be handled by {@link SeapostBeardifier} only.
     */
    @ModifyArg(
            method = "forStructuresInChunk",
            at = @At(
                    value = "INVOKE",
                    target = "net/minecraft/world/level/StructureManager.startsForStructure(IILjava/util/function/Predicate;)Ljava/util/List;"),
            index = 2
    )
    private static Predicate<Structure> fishofthieves$excludeSeapost(Predicate<Structure> predicate)
    {
        return predicate.and(structure -> structure.terrainAdaptation() != FOTTerrainAdjustments.SEAPOST);
    }

    @ModifyReturnValue(method = "forStructuresInChunk", at = @At("RETURN"))
    private static Beardifier fishofthieves$addSeapostBeardifier(Beardifier original, StructureManager structureManager, ChunkPos chunkPos)
    {
        var seapostBeardifier = SeapostBeardifier.create(structureManager, chunkPos);

        if (seapostBeardifier == null)
        {
            return original;
        }

        // Nothing outside the affected box is sampled, make room for the seapost. The original could be the empty one that is shared between all chunks, don't change it
        var originalBeardifier = (MixinBeardifier) (Object) original;
        var seapostBox = seapostBeardifier.getAffectedBox();
        var affectedBox = originalBeardifier.affectedBox == null ? seapostBox : BoundingBox.encapsulating(originalBeardifier.affectedBox, seapostBox);
        var beardifier = new Beardifier(originalBeardifier.pieces, originalBeardifier.junctions, affectedBox);
        ((MixinBeardifier) (Object) beardifier).seapostBeardifier = seapostBeardifier;
        return beardifier;
    }

    @ModifyReturnValue(method = "sampleValueUnchecked", at = @At("RETURN"))
    private float fishofthieves$computeSeapost(float original, int blockX, int blockY, int blockZ)
    {
        return this.seapostBeardifier == null ? original : original + (float) this.seapostBeardifier.compute(blockX, blockY, blockZ);
    }
}