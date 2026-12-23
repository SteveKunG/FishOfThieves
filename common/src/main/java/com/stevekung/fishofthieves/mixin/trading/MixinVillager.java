package com.stevekung.fishofthieves.mixin.trading;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.entity.shoal.Shoal;
import com.stevekung.fishofthieves.item.trade.TreasuredFishMapForEmeralds;
import com.stevekung.fishofthieves.item.trade.TreasuredFishMapRestock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Villager.class)
public abstract class MixinVillager extends AbstractVillager
{
    MixinVillager()
    {
        super(null, null);
    }

    @WrapOperation(method = { "restock", "catchUpDemand" }, at = @At(value = "INVOKE", target = "net/minecraft/world/item/trading/MerchantOffer.resetUses()V"))
    private void fishofthieves$treasuredFishMapRestock(MerchantOffer merchantOffer, Operation<Void> operation)
    {
        var treasuredFishOffer = (TreasuredFishMapRestock) merchantOffer;
        var isTreasuredFishMap = treasuredFishOffer.fishofthieves$isTreasuredFishMap();

        if (isTreasuredFishMap && merchantOffer.isOutOfStock())
        {
            var pair = TreasuredFishMapForEmeralds.getTreasuredFishMap((ServerLevel) this.level(), this, Shoal.FILLED_MAP_TREASURED_FISH, treasuredFishOffer.fishofthieves$getTier());
            var posString = this.blockPosition().toShortString();

            if (pair != null)
            {
                treasuredFishOffer.fishofthieves$setResult(pair.getFirst());
                merchantOffer.getBaseCostA().setCount(pair.getSecond());
                FishOfThieves.LOGGER.debug("Villager {} has restocked at {}", this, posString);
            }
            else
            {
                // Do not reset uses until new treasured fish location is available
                FishOfThieves.LOGGER.debug("Villager {} at {} cannot restock due to no suitable locations for shoal", this, posString);
                return;
            }
        }
        operation.call(merchantOffer);
    }
}