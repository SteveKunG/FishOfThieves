package com.stevekung.fishofthieves.neoforge;

import com.stevekung.fishofthieves.FOTPlatform;
import com.stevekung.fishofthieves.entity.shoal.Shoal;
import com.stevekung.fishofthieves.network.RequestServerShoalFishPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RequestServerShoalFishPacketNeoForge
{
    public static void handle(RequestServerShoalFishPacket packet, IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            if (context.player() instanceof ServerPlayer player && player.level().getEntity(packet.entityId()) instanceof Shoal shoal)
            {
                FOTPlatform.sendShoalFish(shoal, player);
            }
        });
    }
}