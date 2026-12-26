package com.stevekung.fishofthieves.item;

import com.stevekung.fishofthieves.entity.shoal.Shoal;
import com.stevekung.fishofthieves.registry.FOTItems;
import com.stevekung.fishofthieves.registry.FOTMapDecorationTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Converts treasured fish maps saved as {@code minecraft:filled_map} by earlier 26.3 releases.
 * The data fixer cannot reach them because their data version is already newer than the fix.
 */
public class LegacyTreasuredFishMap
{
    @SuppressWarnings("deprecation")
    public static boolean is(ItemStack itemStack)
    {
        if (!itemStack.is(Items.FILLED_MAP))
        {
            return false;
        }

        var mapDecorations = itemStack.get(DataComponents.MAP_DECORATIONS);
        return mapDecorations != null && mapDecorations.decorations().values().stream().anyMatch(entry -> entry.type().is(FOTMapDecorationTypes.TREASURED_FISH));
    }

    public static ItemStack convert(ItemStack itemStack)
    {
        var converted = itemStack.transmuteCopy(FOTItems.TREASURED_FISH_MAP);
        var itemName = converted.get(DataComponents.ITEM_NAME);

        if (itemName != null && itemName.getContents() instanceof TranslatableContents contents && contents.getKey().equals(Shoal.FILLED_MAP_TREASURED_FISH))
        {
            // Restore the default item name, removing the component would leave the item without a name
            converted.set(DataComponents.ITEM_NAME, converted.getPrototype().get(DataComponents.ITEM_NAME));
        }
        return converted;
    }
}