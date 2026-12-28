package com.stevekung.fishofthieves.mixin.level.levelgen;

import com.mojang.serialization.Codec;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.registry.FOTTerrainAdjustments;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = TerrainAdjustment.class, priority = 10000)
class MixinTerrainAdjustment
{
    @Shadow
    @Mutable
    @Final
    @SuppressWarnings("CanBeFinal")
    static TerrainAdjustment[] $VALUES;

    @Shadow
    @Mutable
    @Final
    @SuppressWarnings("CanBeFinal")
    static Codec<TerrainAdjustment> CODEC;

    @SuppressWarnings({ "unused", "SameParameterValue" })
    @Invoker("<init>")
    static TerrainAdjustment fishofthieves$create(String name, int ordinal, String id)
    {
        throw new IllegalStateException("Unreachable");
    }

    static
    {
        var entry = fishofthieves$create("FISHOFTHIEVES_SEAPOST", $VALUES.length, "fishofthieves_seapost");
        $VALUES = ArrayUtils.add($VALUES, entry);
        // The original codec already took a copy of the values, create it again to include the new one
        CODEC = StringRepresentable.fromEnum(TerrainAdjustment::values);

        FishOfThieves.LOGGER.info("Added new enum to {}: {}", TerrainAdjustment.class, FOTTerrainAdjustments.SEAPOST);
    }
}