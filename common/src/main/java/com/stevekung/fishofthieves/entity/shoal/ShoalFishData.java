package com.stevekung.fishofthieves.entity.shoal;

import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

public record ShoalFishData(String id, UUID uuid, CompoundTag data)
{
    public static final String ID_TAG = "id";
    public static final String DATA_TAG = "data";
    public static final String UUID_TAG = "uuid";
    public static final int MAX_SHOAL_FISH = 16;
}