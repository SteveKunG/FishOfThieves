package com.stevekung.fishofthieves.block;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum BananaHangingType implements StringRepresentable
{
    SMALL_CLUSTER,
    CLUSTER,
    STEM;

    @Override
    public String getSerializedName()
    {
        return this.name().toLowerCase(Locale.ROOT);
    }
}