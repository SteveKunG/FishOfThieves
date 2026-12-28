package com.stevekung.fishofthieves.mixin.level.levelgen;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.stevekung.fishofthieves.registry.FOTTerrainAdjustments;
import com.stevekung.fishofthieves.structure.SeapostBeardifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "forStructuresInChunk", at = @At("RETURN"))
    private static void fishofthieves$addSeapostBeardifier(StructureManager structureManager, ChunkPos chunkPos, CallbackInfoReturnable<Beardifier> info)
    {
        ((MixinBeardifier) (Object) info.getReturnValue()).seapostBeardifier = SeapostBeardifier.create(structureManager, chunkPos);
    }

    @ModifyReturnValue(method = "compute", at = @At("RETURN"))
    private double fishofthieves$computeSeapost(double original, DensityFunction.FunctionContext context)
    {
        return this.seapostBeardifier == null ? original : original + this.seapostBeardifier.compute(context.blockX(), context.blockY(), context.blockZ());
    }
}