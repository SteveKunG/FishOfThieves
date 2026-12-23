package com.stevekung.fishofthieves.block;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

@SuppressWarnings("deprecation")
public enum BananaHangingType implements StringRepresentable
{
    SMALL_CLUSTER,
    CLUSTER,
    STEM;

    public static final StringRepresentable.EnumCodec<BananaHangingType> CODEC = StringRepresentable.fromEnum(BananaHangingType::values);

    @Override
    public String getSerializedName()
    {
        return this.name().toLowerCase(Locale.ROOT);
    }
}