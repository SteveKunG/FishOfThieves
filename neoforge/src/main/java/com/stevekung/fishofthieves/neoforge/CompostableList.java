package com.stevekung.fishofthieves.neoforge;

import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import net.minecraft.world.level.ItemLike;

public interface CompostableList
{
    Object2FloatMap<ItemLike> COMPOSTABLES = new Object2FloatOpenHashMap<>();
}