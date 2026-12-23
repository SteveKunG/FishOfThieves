package com.stevekung.fishofthieves.fabric.gametest.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.stevekung.fishofthieves.fabric.gametest.core.RetriedGameTest;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.MultipleTestTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

/**
 * Vanilla only looks at the first attempt of each test, so a flaky test is counted as failed even if a retry passed.
 */
@Mixin(MultipleTestTracker.class)
class MixinMultipleTestTracker
{
    @ModifyExpressionValue(method = { "getFailedRequiredCount", "getFailedOptionalCount", "getDoneCount", "getFailedRequired", "getFailedOptional", "getProgressBar" }, at = @At(value = "FIELD", target = "net/minecraft/gametest/framework/MultipleTestTracker.tests:Ljava/util/Collection;"), require = 6)
    private Collection<GameTestInfo> fishofthieves$useLatestAttempts(Collection<GameTestInfo> tests)
    {
        return tests.stream().map(test -> ((RetriedGameTest) test).fishofthieves$getLatestAttempt()).toList();
    }
}