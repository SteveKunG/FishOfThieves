package com.stevekung.fishofthieves.fabric.gametest.mixin;

import com.stevekung.fishofthieves.fabric.gametest.core.RetryTracker;
import com.stevekung.fishofthieves.fabric.gametest.mixin.accessor.MultipleTestTrackerAccessor;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.MultipleTestTracker;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla only looks at the first attempt of each test, so a flaky test is counted as failed and the server stops before it's retried.
 */
@Mixin(GameTestServer.class)
class MixinGameTestServer
{
    @Shadow
    @Nullable
    MultipleTestTracker testTracker;

    @Inject(method = "startTests", at = @At(value = "INVOKE", target = "net/minecraft/gametest/framework/GameTestRunner.start()V"))
    private void fishofthieves$trackRetries(ServerLevel level, CallbackInfo info)
    {
        var tests = ((MultipleTestTrackerAccessor) this.testTracker).getTests();
        var retryTracker = new RetryTracker(tests);
        tests.forEach(test -> test.addListener(retryTracker));
    }
}