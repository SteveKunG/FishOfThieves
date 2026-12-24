package com.stevekung.fishofthieves.fabric.gametest.mixin.accessor;

import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.MultipleTestTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Collection;

@Mixin(MultipleTestTracker.class)
public interface MultipleTestTrackerAccessor
{
    @Accessor
    Collection<GameTestInfo> getTests();
}