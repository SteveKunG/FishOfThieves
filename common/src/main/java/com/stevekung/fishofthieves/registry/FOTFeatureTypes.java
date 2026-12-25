package com.stevekung.fishofthieves.registry;

import com.mojang.serialization.MapCodec;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.feature.FishBoneFeature;
import com.stevekung.fishofthieves.feature.SimpleAgeBlockFeature;
import com.stevekung.fishofthieves.feature.SingleBlockFeature;
import com.stevekung.fishofthieves.feature.TropicalIslandBlockBlobFeature;
import com.stevekung.fishofthieves.feature.TropicalIslandShoreFeature;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;

public class FOTFeatureTypes
{
    public static final MapCodec<FishBoneFeature> FISH_BONE = register("fish_bone", FishBoneFeature.CODEC);
    public static final MapCodec<SimpleAgeBlockFeature> SIMPLE_AGE_BLOCK = register("simple_age_block", SimpleAgeBlockFeature.CODEC);
    public static final MapCodec<SingleBlockFeature> SINGLE_BLOCK = register("single_block", SingleBlockFeature.CODEC);
    public static final MapCodec<TropicalIslandBlockBlobFeature> TROPICAL_ISLAND_BLOCK_BLOB = register("tropical_island_block_blob", TropicalIslandBlockBlobFeature.CODEC);
    public static final MapCodec<TropicalIslandShoreFeature> TROPICAL_ISLAND_SHORE = register("tropical_island_shore", TropicalIslandShoreFeature.CODEC);

    public static void init()
    {
        FishOfThieves.LOGGER.info("Registering Feature Types");
    }

    private static <T extends Feature> MapCodec<T> register(String key, MapCodec<T> codec)
    {
        return Registry.register(BuiltInRegistries.FEATURE_TYPE, FishOfThieves.id(key), codec);
    }
}