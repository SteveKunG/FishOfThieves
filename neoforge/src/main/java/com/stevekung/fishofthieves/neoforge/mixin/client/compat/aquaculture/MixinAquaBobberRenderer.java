package com.stevekung.fishofthieves.neoforge.mixin.client.compat.aquaculture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.stevekung.fishofthieves.neoforge.mixin.client.compat.aquaculture.accessor.AquaFishingBobberEntityAccessor;
import com.stevekung.fishofthieves.registry.FOTTags;
import com.teammetallurgy.aquaculture.entity.AquaFishingBobberEntity;
import com.teammetallurgy.aquaculture.item.AquaFishingRodItem;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

@Mixin(targets = "com.teammetallurgy.aquaculture.client.renderer.entity.AquaBobberRenderer")
@Pseudo
@IfModLoaded(value = "aquaculture", minVersion = "2.5.6")
public abstract class MixinAquaBobberRenderer extends EntityRenderer<AquaFishingBobberEntity>
{
    @Unique
    private ItemRenderer itemRenderer;

    MixinAquaBobberRenderer()
    {
        super(null);
    }

    @Inject(method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V", at = @At("TAIL"))
    private void fishofthieves$init(EntityRendererProvider.Context context, CallbackInfo info)
    {
        this.itemRenderer = context.getItemRenderer();
    }

    @Inject(method = "render(Lcom/teammetallurgy/aquaculture/entity/AquaFishingBobberEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "com/mojang/blaze3d/vertex/PoseStack.popPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void fishofthieves$renderAttachedBait(AquaFishingBobberEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo info)
    {
        var rodHandler = AquaFishingRodItem.getHandler(((AquaFishingBobberEntityAccessor) entity).getFishingRod());
        var bait = rodHandler.getStackInSlot(1);

        if (!bait.isEmpty() && bait.is(FOTTags.Items.WORMS))
        {
            poseStack.pushPose();
            poseStack.scale(1.0F, 1.0F, 1.0F);
            poseStack.translate(0f, -0.5f, 0f);
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            this.itemRenderer.renderStatic(bait, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
            poseStack.popPose();
        }
    }
}