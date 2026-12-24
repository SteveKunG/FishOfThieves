package com.stevekung.fishofthieves.mixin.datafix;

import com.mojang.datafixers.DSL;
import com.stevekung.fishofthieves.registry.FOTTypeReferences;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(DataFixTypes.class)
public enum MixinDataFixTypes
{
    FISHOFTHIEVES_SAVED_BAIT_PRESERVE(FOTTypeReferences.SAVED_BAIT_PRESERVE);

    @Shadow
    MixinDataFixTypes(DSL.TypeReference type) {}
}