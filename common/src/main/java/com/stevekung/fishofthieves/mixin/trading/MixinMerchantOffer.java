package com.stevekung.fishofthieves.mixin.trading;

import com.stevekung.fishofthieves.item.trade.TreasuredFishMapRestock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MerchantOffer.class)
public class MixinMerchantOffer implements TreasuredFishMapRestock
{
    @Shadow
    @Final
    @Mutable
    ItemStack result;

    @Shadow
    @Final
    @Mutable
    ItemCost baseCostA;

    @Override
    public void fishofthieves$setResult(ItemStack result)
    {
        this.result = result;
    }

    @Override
    public void fishofthieves$setBaseCostA(ItemCost baseCostA)
    {
        this.baseCostA = baseCostA;
    }
}