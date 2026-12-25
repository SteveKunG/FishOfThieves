package com.stevekung.fishofthieves.mixin.trading;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.item.trade.RestockableVillager;
import com.stevekung.fishofthieves.item.trade.TreasuredFishMapRestock;
import com.stevekung.fishofthieves.registry.FOTDataComponentTypes;
import com.stevekung.fishofthieves.shoal.ShoalSpawner;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

@Mixin(Villager.class)
public abstract class MixinVillager extends AbstractVillager implements RestockableVillager
{
    MixinVillager()
    {
        super(null, null);
    }

    /**
     * Offers are removed when the profession changes, so the saved map positions must be removed as well
     */
    @Inject(method = "setVillagerData", at = @At(value = "FIELD", target = "net/minecraft/world/entity/npc/villager/Villager.offers:Lnet/minecraft/world/item/trading/MerchantOffers;", opcode = Opcodes.PUTFIELD))
    private void fishofthieves$clearRestockableData(VillagerData villagerData, CallbackInfo info)
    {
        this.fishofthieves$getRestockableDataSet().clear();
    }

    @WrapOperation(method = { "restock", "catchUpDemand" }, at = @At(value = "INVOKE", target = "net/minecraft/world/item/trading/MerchantOffer.resetUses()V"))
    private void fishofthieves$treasuredFishMapRestock(MerchantOffer merchantOffer, Operation<Void> operation)
    {
        var index = this.getOffers().indexOf(merchantOffer);
        var optional = this.fishofthieves$getRestockableDataSet().stream().filter(restockableData -> restockableData.index() == index).findFirst();

        if (optional.isPresent() && merchantOffer.isOutOfStock() && this.level() instanceof ServerLevel serverLevel)
        {
            var villagerData = Villager.class.cast(this).getVillagerData();
            var trades = villagerData.profession().value().getTrades(villagerData.level());
            var posString = this.blockPosition().toShortString();

            if (trades != null)
            {
                var tradeSet = this.registryAccess().lookupOrThrow(Registries.TRADE_SET).getValue(trades);
                var treasuredFishMapTrade = this.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE).getValue(optional.get().trade());

                if (tradeSet == null || treasuredFishMapTrade == null)
                {
                    FishOfThieves.LOGGER.debug("Missing expected trade set {} or trade {}", trades, optional.get().trade());
                }
                else
                {
                    var lootContext = new LootContext.Builder(new LootParams.Builder(serverLevel)
                            .withParameter(LootContextParams.ORIGIN, this.position())
                            .withParameter(LootContextParams.THIS_ENTITY, this)
                            .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                            .create(LootContextParamSets.VILLAGER_TRADE)).create(tradeSet.randomSequence());
                    var treasuredFishMapOffer = treasuredFishMapTrade.getOffer(lootContext);

                    if (treasuredFishMapOffer == null)
                    {
                        // Do not reset uses until new treasured fish location is available
                        FishOfThieves.LOGGER.debug("Villager {} at {} cannot restock due to no suitable locations for shoal", this, posString);
                        return;
                    }

                    var restock = (TreasuredFishMapRestock) merchantOffer;
                    var result = treasuredFishMapOffer.getResult();
                    restock.fishofthieves$setResult(result);
                    restock.fishofthieves$setBaseCostA(new ItemCost(Items.EMERALD, result.getOrDefault(FOTDataComponentTypes.TREASURED_FISH_MAP_COST, ShoalSpawner.TIER_1_MIN_EMERALD_COST)));
                    FishOfThieves.LOGGER.debug("Villager {} has restocked at {}", this, posString);
                }
            }
        }
        operation.call(merchantOffer);
    }
}