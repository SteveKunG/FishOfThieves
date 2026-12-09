//package com.stevekung.fishofthieves.neoforge.mixin.client.compat.aquaculture;
//
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.Pseudo;
//import org.spongepowered.asm.mixin.Unique;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.moulberry.mixinconstraints.annotations.IfModLoaded;
//import com.stevekung.fishofthieves.client.renderer.entity.state.FishingHookRenderStateExtender;
//import com.stevekung.fishofthieves.neoforge.mixin.client.compat.aquaculture.accessor.AquaFishingHookEntityAccessor;
//import com.teammetallurgy.aquaculture.client.renderer.entity.state.AquaFishingHookRenderState;
//import com.teammetallurgy.aquaculture.entity.AquaFishingHookEntity;
//import com.teammetallurgy.aquaculture.item.AquaFishingRodItem;
//
//import net.minecraft.client.renderer.SubmitNodeCollector;
//import net.minecraft.client.renderer.entity.EntityRenderer;
//import net.minecraft.client.renderer.entity.EntityRendererProvider;
//import net.minecraft.client.renderer.item.ItemModelResolver;
//import net.minecraft.client.renderer.state.level.CameraRenderState;
//import net.minecraft.client.renderer.texture.OverlayTexture;
//import net.minecraft.world.item.ItemDisplayContext;
//
//@Mixin(targets = "com.teammetallurgy.aquaculture.client.renderer.entity.AquaFishingHookRenderer")
//@Pseudo
//@IfModLoaded(value = "aquaculture", minVersion = "2.5.6")
//public abstract class MixinAquaFishingHookRenderer extends EntityRenderer<AquaFishingHookEntity, AquaFishingHookRenderState>
//{
//    @Unique
//    private ItemModelResolver itemModelResolver; TODO
//
//    MixinAquaFishingHookRenderer()
//    {
//        super(null);
//    }
//
//    @Inject(method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V", at = @At("TAIL"))
//    private void fishofthieves$init(EntityRendererProvider.Context context, CallbackInfo info)
//    {
//        this.itemModelResolver = context.getItemModelResolver();
//    }
//
//    @Inject(method = "submit(Lcom/teammetallurgy/aquaculture/client/renderer/entity/state/AquaFishingHookRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "com/mojang/blaze3d/vertex/PoseStack.popPose()V", ordinal = 0, shift = At.Shift.AFTER))
//    private void fishofthieves$renderAttachedBait(AquaFishingHookRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo info)
//    {
//        var baitStack = ((FishingHookRenderStateExtender) renderState).fishofthieves$getBaitStack();
//
//        if (!baitStack.isEmpty())
//        {
//            poseStack.pushPose();
//            poseStack.scale(1.0F, 1.0F, 1.0F);
//            poseStack.translate(0f, -0.5f, 0f);
//            poseStack.rotate(cameraRenderState.orientation);
//            ((FishingHookRenderStateExtender) renderState).fishofthieves$getBaitStack().submit(poseStack, submitNodeCollector, renderState.lightCoords, OverlayTexture.NO_OVERLAY, renderState.outlineColor);
//            poseStack.popPose();
//        }
//    }
//
//    @Inject(method = "extractRenderState(Lcom/teammetallurgy/aquaculture/entity/AquaFishingHookEntity;Lcom/teammetallurgy/aquaculture/client/renderer/entity/state/AquaFishingHookRenderState;F)V", at = @At("TAIL"))
//    private void fishofthieves$extractRenderState(AquaFishingHookEntity fishingHook, AquaFishingHookRenderState fishingHookRenderState, float partialTicks, CallbackInfo info)
//    {
//        this.itemModelResolver.updateForNonLiving(((FishingHookRenderStateExtender) fishingHookRenderState).fishofthieves$getBaitStack(), AquaFishingRodItem.getBait(((AquaFishingHookEntityAccessor) fishingHook).getFishingRod()), ItemDisplayContext.GROUND, fishingHook);
//    }
//}