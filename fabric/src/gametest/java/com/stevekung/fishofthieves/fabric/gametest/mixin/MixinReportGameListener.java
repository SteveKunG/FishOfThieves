package com.stevekung.fishofthieves.fabric.gametest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.stevekung.fishofthieves.fabric.gametest.core.RetriedGameTest;
import com.stevekung.fishofthieves.fabric.gametest.core.RetryStarter;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.gametest.framework.ReportGameListener")
class MixinReportGameListener implements RetryStarter
{
    @Shadow
    @Final
    GameTestInfo originalTestInfo;

    @WrapOperation(method = "rerunTest", at = @At(value = "INVOKE", target = "net/minecraft/gametest/framework/GameTestInfo.addListener(Lnet/minecraft/gametest/framework/GameTestListener;)V"))
    private void fishofthieves$linkRetry(GameTestInfo retry, GameTestListener listener, Operation<Void> operation)
    {
        operation.call(retry, listener);
        ((RetriedGameTest) this.originalTestInfo).fishofthieves$setLatestAttempt(retry);
    }
}