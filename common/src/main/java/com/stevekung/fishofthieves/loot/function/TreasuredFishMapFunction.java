package com.stevekung.fishofthieves.loot.function;

import java.util.Optional;
import java.util.Set;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.entity.shoal.Shoal;
import com.stevekung.fishofthieves.registry.FOTDataComponentTypes;
import com.stevekung.fishofthieves.registry.FOTItems;
import com.stevekung.fishofthieves.registry.FOTMapDecorationTypes;
import com.stevekung.fishofthieves.registry.FOTPoiTypes;
import com.stevekung.fishofthieves.shoal.ShoalSpawner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class TreasuredFishMapFunction extends LootItemConditionalFunction.ContextUser
{
    public static final MapCodec<TreasuredFishMapFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance)
            .and(
                    instance.group(
                            Codec.BYTE.optionalFieldOf("zoom", (byte) 2).forGetter(function -> function.zoom),
                            Codec.INT.fieldOf("minimum_search_radius").forGetter(function -> function.minimumSearchRadius),
                            Codec.INT.fieldOf("maximum_search_radius").forGetter(function -> function.maximumSearchRadius),
                            Codec.INT.fieldOf("max_attempt").forGetter(function -> function.maxAttempt),
                            Codec.FLOAT.optionalFieldOf("high_tier_chance", 0f).forGetter(function -> function.highTierChance),
                            Codec.intRange(1, 2).optionalFieldOf("tier").forGetter(function -> function.tier)))
            .apply(instance, TreasuredFishMapFunction::new));
    private final byte zoom;
    private final int minimumSearchRadius;
    private final int maximumSearchRadius;
    private final int maxAttempt;
    private final float highTierChance;
    private final Optional<Integer> tier;

    TreasuredFishMapFunction(Optional<Holder<LootItemCondition>> condition, byte zoom, int minimumSearchRadius, int maximumSearchRadius, int maxAttempt, float highTierChance, Optional<Integer> tier)
    {
        super(condition);
        this.zoom = zoom;
        this.minimumSearchRadius = minimumSearchRadius;
        this.maximumSearchRadius = maximumSearchRadius;
        this.maxAttempt = maxAttempt;
        this.highTierChance = highTierChance;
        this.tier = tier;
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction.ContextUser> codec()
    {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> getRequiredParams()
    {
        return ImmutableSet.of(LootContextParams.ORIGIN);
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context)
    {
        if (stack.is(Items.MAP))
        {
            var origin = context.getOptional(LootContextParams.ORIGIN);

            if (origin == null)
            {
                return stack;
            }

            var originPos = BlockPos.containing(origin);
            var randomSource = context.getRandom();
            var serverLevel = context.getLevel();
            var farthest = ShoalSpawner.findFarthest(holder -> holder.is(FOTPoiTypes.NATURAL_SHOAL), originPos, this.minimumSearchRadius, this.maximumSearchRadius, serverLevel.getPoiManager());
            int tier = this.tier.orElseGet(() -> getRandomTier(randomSource, this.highTierChance));

            if (farthest.isPresent())
            {
                var blockPos = farthest.get();
                var cost = ShoalSpawner.calculateEmeraldCost(tier, Math.sqrt(blockPos.distSqr(originPos)));
                FishOfThieves.LOGGER.debug("Found the farthest shoal at: {} (cost: {})", blockPos, cost);
                return createTreasuredFishMap(serverLevel, blockPos, this.zoom, tier, cost);
            }
            else
            {
                var attemptPos = ShoalSpawner.attemptSpawnShoal(serverLevel, originPos, this.maxAttempt);

                if (attemptPos != null)
                {
                    var cost = ShoalSpawner.calculateEmeraldCost(tier, Math.sqrt(attemptPos.distSqr(originPos)));
                    FishOfThieves.LOGGER.debug("Shoal spawn from map by fisherman at: {} (cost: {})", attemptPos, cost);
                    return createTreasuredFishMap(serverLevel, attemptPos, this.zoom, tier, cost);
                }
                else
                {
                    var nearest = serverLevel.getPoiManager().findClosest(holder -> holder.is(FOTPoiTypes.NATURAL_SHOAL), originPos, this.maximumSearchRadius, PoiManager.Occupancy.ANY);

                    if (nearest.isPresent())
                    {
                        var blockPos = nearest.get();
                        var cost = ShoalSpawner.calculateEmeraldCost(tier, Math.sqrt(blockPos.distSqr(originPos)));
                        FishOfThieves.LOGGER.debug("Found nearest shoal at: {} (cost: {})", blockPos, cost);
                        return createTreasuredFishMap(serverLevel, blockPos, this.zoom, tier, cost);
                    }
                }
            }
        }
        return stack;
    }

    private static ItemStack createTreasuredFishMap(ServerLevel serverLevel, BlockPos shoalPos, byte zoom, int tier, int cost)
    {
        var itemStack = new ItemStack(FOTItems.TREASURED_FISH_MAP);
        MapItem.applyNewSavedData(serverLevel, itemStack, shoalPos.getX(), shoalPos.getZ(), zoom, true, true);
        MapItem.renderBiomePreviewMap(serverLevel, itemStack);
        MapItemSavedData.addTargetDecoration(itemStack, shoalPos, "+", FOTMapDecorationTypes.TREASURED_FISH);
        Shoal.setTreasuredShoal(serverLevel, shoalPos, tier);
        itemStack.set(FOTDataComponentTypes.TREASURED_FISH_MAP_COST, cost);
        return itemStack;
    }

    public static int getRandomTier(RandomSource random, float highTierChance)
    {
        return random.nextFloat() < highTierChance ? 2 : 1;
    }

    public static TreasuredFishMapFunction.Builder makeTreasuredFishMap()
    {
        return new TreasuredFishMapFunction.Builder();
    }

    public static class Builder extends LootItemConditionalFunction.Builder<TreasuredFishMapFunction.Builder>
    {
        private byte zoom = 2;
        private int minimumSearchRadius;
        private int maximumSearchRadius;
        private int maxAttempt;
        private float highTierChance;
        private Optional<Integer> tier = Optional.empty();

        @Override
        protected TreasuredFishMapFunction.Builder getThis()
        {
            return this;
        }

        public TreasuredFishMapFunction.Builder setZoom(byte zoom)
        {
            this.zoom = zoom;
            return this;
        }

        public TreasuredFishMapFunction.Builder setMinimumSearchRadius(int minimumSearchRadius)
        {
            this.minimumSearchRadius = minimumSearchRadius;
            return this;
        }

        public TreasuredFishMapFunction.Builder setMaximumSearchRadius(int maximumSearchRadius)
        {
            this.maximumSearchRadius = maximumSearchRadius;
            return this;
        }

        public TreasuredFishMapFunction.Builder setMaxAttempt(int maxAttempt)
        {
            this.maxAttempt = maxAttempt;
            return this;
        }

        public TreasuredFishMapFunction.Builder setHighTierChance(float highTierChance)
        {
            this.highTierChance = highTierChance;
            return this;
        }

        public TreasuredFishMapFunction.Builder setTier(int tier)
        {
            this.tier = Optional.of(tier);
            return this;
        }

        @Override
        public LootItemFunction build()
        {
            return new TreasuredFishMapFunction(this.getCondition(), this.zoom, this.minimumSearchRadius, this.maximumSearchRadius, this.maxAttempt, this.highTierChance, this.tier);
        }
    }
}