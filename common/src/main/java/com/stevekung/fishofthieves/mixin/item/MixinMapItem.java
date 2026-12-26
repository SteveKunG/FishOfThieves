package com.stevekung.fishofthieves.mixin.item;

import com.stevekung.fishofthieves.item.LegacyTreasuredFishMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapItem.class)
class MixinMapItem
{
    @Inject(method = "inventoryTick", cancellable = true, at = @At("HEAD"))
    private void fishofthieves$convertLegacyTreasuredFishMap(ItemStack itemStack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot, CallbackInfo info)
    {
        if (owner instanceof Player player && LegacyTreasuredFishMap.is(itemStack))
        {
            var inventory = player.getInventory();

            for (var index = 0; index < inventory.getContainerSize(); index++)
            {
                if (inventory.getItem(index) == itemStack)
                {
                    inventory.setItem(index, LegacyTreasuredFishMap.convert(itemStack));
                    info.cancel();
                    return;
                }
            }
        }
    }
}