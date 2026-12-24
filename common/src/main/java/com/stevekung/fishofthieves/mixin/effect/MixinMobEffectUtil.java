package com.stevekung.fishofthieves.mixin.effect;

import com.stevekung.fishofthieves.registry.FOTMobEffects;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectUtil.class)
public class MixinMobEffectUtil
{
    @Inject(method = "lambda$addEffectToPlayersAround$0(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;DLnet/minecraft/core/Holder;Lnet/minecraft/world/effect/MobEffectInstance;ILnet/minecraft/server/level/ServerPlayer;)Z",
            cancellable = true,
            at = @At("HEAD"))
    private static void fishofthieves$preventMiningFatigueFromElderGuardian(Entity source, Vec3 vec3, double radius, Holder<MobEffect> mobEffect, MobEffectInstance mobEffectInstance, int duration, ServerPlayer serverPlayer, CallbackInfoReturnable<Boolean> info)
    {
        if (source instanceof ElderGuardian && serverPlayer.hasEffect(FOTMobEffects.GUARDIAN_STIFLE))
        {
            info.setReturnValue(false);
        }
    }
}