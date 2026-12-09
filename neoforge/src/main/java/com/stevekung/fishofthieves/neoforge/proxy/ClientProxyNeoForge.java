package com.stevekung.fishofthieves.neoforge.proxy;

import com.stevekung.fishofthieves.FishOfThievesClient;
import com.stevekung.fishofthieves.client.model.HeadphoneModel;
import com.stevekung.fishofthieves.client.registry.FOTSelectItemModelProperties;
import com.stevekung.fishofthieves.client.renderer.entity.layers.HeadphoneLayer;
import com.stevekung.fishofthieves.config.FishOfThievesConfig;
import com.stevekung.fishofthieves.registry.FOTBiomes;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ClientProxyNeoForge
{
    public void init()
    {
        var eventBus = ModLoadingContext.get().getActiveContainer().getEventBus();
        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> (_, screen) -> FishOfThievesConfig.build().generateScreen(screen));
        eventBus.register(this);
        eventBus.addListener(this::registerLayerDefinitions);
        eventBus.addListener(this::registerLayers);
        eventBus.addListener(this::registerBlockColors);
        NeoForge.EVENT_BUS.addListener(this::onFogChange);
    }

    @SubscribeEvent
    public void onRegister(RegisterEvent event)
    {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, _ -> FishOfThievesClient.registerBlockEntityRenderers());
        event.register(ClientRegistries.ENTITY_RENDERER, _ -> FishOfThievesClient.initEntityRenderers());
        event.register(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, _ -> FOTSelectItemModelProperties.init());
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event)
    {
        FishOfThievesClient.getModelLayers().forEach(entry -> event.registerLayerDefinition(entry.layerLocation(), entry.supplier()));
    }

    private void registerLayers(EntityRenderersEvent.AddLayers event)
    {
        FishOfThievesClient.getHeadphone().forEach(entry -> addHeadphoneLayer(event, entry.entityType(), entry.scaleable()));
    }

    private void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event)
    {
        FishOfThievesClient.getBlockColors().forEach(entry -> event.register(entry.blockColors(), entry.blocks()));
    }

    private void onFogChange(ViewportEvent.RenderFog event)
    {
        if (event.getType() == FogType.WATER && event.getCamera().entity() instanceof LocalPlayer localPlayer)
        {
            var holder = localPlayer.level().getBiome(localPlayer.blockPosition());

            if (holder.is(FOTBiomes.TROPICAL_ISLAND))
            {
                event.setFarPlaneDistance(192.0F);
            }
        }
    }

    private static <E extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<S>> void addHeadphoneLayer(EntityRenderersEvent.AddLayers event, EntityType<E> entityType, HeadphoneModel.Scaleable<S> scaleable)
    {
        LivingEntityRenderer<E, S, M> renderer = event.getRenderer(entityType);

        if (renderer != null)
        {
            renderer.addLayer(new HeadphoneLayer<>(renderer, event.getEntityModels(), scaleable));
        }
    }
}