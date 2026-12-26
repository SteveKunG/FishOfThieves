package com.stevekung.fishofthieves.mixin.datafix;

import com.stevekung.fishofthieves.entity.shoal.Shoal;
import net.minecraft.util.datafix.fixes.ExplorerMapItemFix;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(ExplorerMapItemFix.class)
class MixinExplorerMapItemFix
{
    @Unique
    private static final String TREASURED_FISH_DECORATION = "fishofthieves:treasured_fish";

    @Shadow
    @Final
    @Mutable
    static Map<String, String> DECORATION_TYPE_TO_ITEM_ID;

    @Shadow
    @Final
    @Mutable
    static Map<String, String> DECORATION_TYPE_TO_LEGACY_NAME_KEY;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void fishofthieves$addTreasuredFishMap(CallbackInfo info)
    {
        DECORATION_TYPE_TO_ITEM_ID = new HashMap<>(DECORATION_TYPE_TO_ITEM_ID);
        DECORATION_TYPE_TO_ITEM_ID.put(TREASURED_FISH_DECORATION, "fishofthieves:treasured_fish_map");

        DECORATION_TYPE_TO_LEGACY_NAME_KEY = new HashMap<>(DECORATION_TYPE_TO_LEGACY_NAME_KEY);
        DECORATION_TYPE_TO_LEGACY_NAME_KEY.put(TREASURED_FISH_DECORATION, Shoal.FILLED_MAP_TREASURED_FISH);
    }
}