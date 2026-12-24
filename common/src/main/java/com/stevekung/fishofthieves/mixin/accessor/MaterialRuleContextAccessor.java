package com.stevekung.fishofthieves.mixin.accessor;

import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MaterialRuleContext.class)
public interface MaterialRuleContextAccessor
{
    @Accessor
    int getBlockX();

    @Accessor
    int getBlockY();

    @Accessor
    int getBlockZ();
}