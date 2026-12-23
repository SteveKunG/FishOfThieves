package com.stevekung.fishofthieves.item.trade;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;

public interface TreasuredFishMapRestock
{
    String RESTOCKABLE_DATA_TAG = "RestockableData";

    default void fishofthieves$setResult(ItemStack result)
    {
        throw new AssertionError("Implemented via mixin");
    }

    default void fishofthieves$setBaseCostA(ItemCost baseCostA)
    {
        throw new AssertionError("Implemented via mixin");
    }
}