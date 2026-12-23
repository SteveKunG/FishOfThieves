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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(GameTestInfo.class)
class MixinGameTestInfo implements RetriedGameTest
{
    @Shadow
    @Final
    Collection<GameTestListener> listeners;

    @Unique
    private GameTestInfo fishofthieves$latestAttempt;

    @Override
    public GameTestInfo fishofthieves$getLatestAttempt()
    {
        return this.fishofthieves$latestAttempt == null ? GameTestInfo.class.cast(this) : this.fishofthieves$latestAttempt;
    }

    /**
     * Vanilla only adds {@link RetryStarter} to retries, so the batch runner and test commands never know when a retry is finished.
     */
    @Override
    public void fishofthieves$setLatestAttempt(GameTestInfo latestAttempt)
    {
        this.fishofthieves$latestAttempt = latestAttempt;
        new ArrayList<>(this.listeners).stream().filter(listener -> !(listener instanceof RetryStarter)).forEach(latestAttempt::addListener);
    }

    /**
     * {@link RetryStarter} starts the retry, so it must run before other listeners check if all tests are done.
     */
    @WrapOperation(method = "addListener", at = @At(value = "INVOKE", target = "java/util/Collection.add(Ljava/lang/Object;)Z", remap = false))
    private boolean fishofthieves$runRetryStarterFirst(Collection<GameTestListener> collection, Object listener, Operation<Boolean> operation)
    {
        if (listener instanceof RetryStarter && collection instanceof List<GameTestListener> list)
        {
            list.add(0, (GameTestListener) listener);
            return true;
        }
        return operation.call(collection, listener);
    }
}