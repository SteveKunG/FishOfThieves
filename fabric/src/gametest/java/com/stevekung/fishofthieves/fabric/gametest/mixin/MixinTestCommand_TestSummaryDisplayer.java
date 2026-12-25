package com.stevekung.fishofthieves.fabric.gametest.mixin;

import com.stevekung.fishofthieves.fabric.gametest.mixin.accessor.MultipleTestTrackerAccessor;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.MultipleTestTracker;
import net.minecraft.gametest.framework.TestCommand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla's test command adds the retry but also keeps the failed attempt, so a flaky test is counted as failed even if the retry passed.
 */
@Mixin(TestCommand.TestSummaryDisplayer.class)
class MixinTestCommand_TestSummaryDisplayer
{
    @Shadow
    @Final
    MultipleTestTracker tracker;

    @Inject(method = "testAddedForRerun", at = @At("TAIL"))
    private void fishofthieves$removeOldAttempt(GameTestInfo oldTest, GameTestInfo newTest, GameTestRunner runner, CallbackInfo info)
    {
        ((MultipleTestTrackerAccessor) this.tracker).getTests().remove(oldTest);
    }
}