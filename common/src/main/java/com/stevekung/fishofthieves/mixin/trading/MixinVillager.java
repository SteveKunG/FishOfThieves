package com.stevekung.fishofthieves.mixin.trading;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.entity.shoal.Shoal;
import com.stevekung.fishofthieves.item.trade.RestockableVillager;
import com.stevekung.fishofthieves.item.trade.TreasuredFishMapForEmeralds;
import com.stevekung.fishofthieves.item.trade.TreasuredFishMapRestock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class MixinVillager extends AbstractVillager implements RestockableVillager
{
    MixinVillager()
    {
        super(null, null);
    }

    @Inject(method = "setVillagerData", at = @At(value = "FIELD", target = "net/minecraft/world/entity/npc/Villager.offers:Lnet/minecraft/world/item/trading/MerchantOffers;", opcode = Opcodes.PUTFIELD))
    private void fishofthieves$clearRestockableData(VillagerData villagerData, CallbackInfo info)
    {
        this.fishofthieves$getRestockableDataSet().clear();
    }

    @WrapOperation(method = { "restock", "catchUpDemand" }, at = @At(value = "INVOKE", target = "net/minecraft/world/item/trading/MerchantOffer.resetUses()V"))
    private void fishofthieves$treasuredFishMapRestock(MerchantOffer merchantOffer, Operation<Void> operation)
    {
        var index = this.getOffers().indexOf(merchantOffer);
        var optional = this.fishofthieves$getRestockableDataSet().stream().filter(restockableData -> restockableData.index() == index).findFirst();

        if (optional.isPresent() && merchantOffer.isOutOfStock())
        {
            var pair = TreasuredFishMapForEmeralds.getTreasuredFishMap((ServerLevel) this.level(), this, Shoal.FILLED_MAP_TREASURED_FISH, optional.get().tier());
            var posString = this.blockPosition().toShortString();

            if (pair != null)
            {
                var restock = (TreasuredFishMapRestock) merchantOffer;
                restock.fishofthieves$setResult(pair.getFirst());
                restock.fishofthieves$setBaseCostA(new ItemCost(Items.EMERALD, pair.getSecond()));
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