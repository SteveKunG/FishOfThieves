package com.stevekung.fishofthieves.neoforge.mixin.client.compat.aquaculture.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;

import net.minecraft.world.item.ItemStack;

@Mixin(targets = "com.teammetallurgy.aquaculture.entity.AquaFishingBobberEntity", remap = false)
@Pseudo
@IfModLoaded(value = "aquaculture", minVersion = "2.5.6")
public interface AquaFishingBobberEntityAccessor
{
    @Accessor("fishingRod")
    ItemStack getFishingRod();
}