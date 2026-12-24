package com.stevekung.fishofthieves.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * @param width how far the sand reaches inland from the water, sampled per column
 */
public record TropicalIslandShoreConfiguration(IntProvider width) implements FeatureConfiguration
{
    public static final Codec<TropicalIslandShoreConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    IntProviders.codec(1, 8).fieldOf("width").forGetter(TropicalIslandShoreConfiguration::width))
            .apply(instance, TropicalIslandShoreConfiguration::new));
}