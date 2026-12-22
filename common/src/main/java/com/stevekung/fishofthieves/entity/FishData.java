package com.stevekung.fishofthieves.entity;

import com.stevekung.fishofthieves.spawn.SpawnConditionContext;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.function.Predicate;

public interface FishData
{
    Predicate<SpawnConditionContext> getCondition();

    ResourceLocation getTexture();

    Optional<ResourceLocation> getGlowTexture();

    Optional<Boolean> isTreasured();
}