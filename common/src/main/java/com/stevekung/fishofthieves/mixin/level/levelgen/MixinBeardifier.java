package com.stevekung.fishofthieves.mixin.level.levelgen;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.stevekung.fishofthieves.registry.FOTTerrainAdjustments;
import com.stevekung.fishofthieves.structure.SeapostBeardifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;
import java.util.function.Predicate;

@Mixin(Beardifier.class)
class MixinBeardifier
{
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
                    target = "net/minecraft/world/level/StructureManager.startsForStructure(Lnet/minecraft/world/level/ChunkPos;Ljava/util/function/Predicate;)Ljava/util/List;"),
            index = 1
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

        // The empty one is shared between all chunks and never computes anything without a box
        var beardifier = original == Beardifier.EMPTY ? new Beardifier(List.of(), List.of(), new BoundingBox(chunkPos.getWorldPosition())) : original;
        ((MixinBeardifier) (Object) beardifier).seapostBeardifier = seapostBeardifier;
        return beardifier;
    }

    @ModifyReturnValue(method = "compute", at = @At("RETURN"))
    private double fishofthieves$computeSeapost(double original, DensityFunction.FunctionContext context)
    {
        return this.seapostBeardifier == null ? original : original + this.seapostBeardifier.compute(context.blockX(), context.blockY(), context.blockZ());
    }
}