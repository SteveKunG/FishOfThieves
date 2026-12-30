package com.stevekung.fishofthieves.registry;

import com.mojang.datafixers.util.Pair;
import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.block.*;
import com.stevekung.fishofthieves.feature.*;
import com.stevekung.fishofthieves.feature.foliageplacers.BananaLeavesPlacer;
import com.stevekung.fishofthieves.feature.foliageplacers.CoconutFrondsPlacer;
import com.stevekung.fishofthieves.feature.stateproviders.DirectionalRandomizedIntBooleanStateProvider;
import com.stevekung.fishofthieves.feature.stateproviders.RandomizedIntBooleanStateProvider;
import com.stevekung.fishofthieves.feature.treedecorators.BananaDecorator;
import com.stevekung.fishofthieves.feature.treedecorators.BananaShootsDecorator;
import com.stevekung.fishofthieves.feature.treedecorators.CoconutDecorator;
import com.stevekung.fishofthieves.feature.treedecorators.DirectionalAttachedToLeavesDecorator;
import com.stevekung.fishofthieves.feature.trunkplacers.BananaTrunkPlacer;
import com.stevekung.fishofthieves.feature.trunkplacers.CoconutTrunkPlacer;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.TreePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RandomizedIntStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AttachedToLeavesDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.BeehiveDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.PlaceOnGroundDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

@SuppressWarnings("deprecation")
public class FOTFeatures
{
    public static final ResourceKey<Feature> FISH_BONE = createKey("fish_bone");
    public static final ResourceKey<Feature> COCONUT_TREE = createKey("coconut_tree");
    public static final ResourceKey<Feature> OLD_COCONUT_TREE = createKey("old_coconut_tree");
    public static final ResourceKey<Feature> BANANA_TREE = createKey("banana_tree");
    public static final ResourceKey<Feature> MANGO_TREE = createKey("mango_tree");
    public static final ResourceKey<Feature> MANGO_TREE_BEES_02 = createKey("mango_tree_bees_02");
    public static final ResourceKey<Feature> MANGO_TREE_LEAF_LITTER = createKey("mango_tree_leaf_litter");
    public static final ResourceKey<Feature> MANGO_TREE_BEES_02_LEAF_LITTER = createKey("mango_tree_bees_02_leaf_litter");

    public static final ResourceKey<Feature> TROPICAL_FLOWER = createKey("tropical_flower");
    public static final ResourceKey<Feature> TREES_TROPICAL_ISLAND = createKey("trees_tropical_island");
    public static final ResourceKey<Feature> WILD_PINEAPPLE = createKey("wild_pineapple");
    public static final ResourceKey<Feature> TALL_WILD_PINEAPPLE = createKey("tall_wild_pineapple");
    public static final ResourceKey<Feature> PATCH_WILD_PINEAPPLE = createKey("patch_wild_pineapple");
    public static final ResourceKey<Feature> PATCH_TROPICAL_MELON = createKey("patch_tropical_melon");
    public static final ResourceKey<Feature> TREES_COCONUT = createKey("trees_coconut");
    public static final ResourceKey<Feature> WILD_POMEGRANATE = createKey("wild_pomegranate");
    public static final ResourceKey<Feature> TALL_WILD_POMEGRANATE = createKey("tall_wild_pomegranate");
    public static final ResourceKey<Feature> PATCH_WILD_POMEGRANATE = createKey("patch_wild_pomegranate");
    public static final ResourceKey<Feature> PATCH_TROPICAL_BUSH = createKey("patch_tropical_bush");
    public static final ResourceKey<Feature> PATCH_TROPICAL_BUSH_OPEN = createKey("patch_tropical_bush_open");
    public static final ResourceKey<Feature> TROPICAL_ISLAND_ROCK = createKey("tropical_island_rock");
    public static final ResourceKey<Feature> TROPICAL_ISLAND_SHORE = createKey("tropical_island_shore");

    public static final ResourceKey<Feature> SPARSE_JUNGLE_FRUIT_TREES = createKey("sparse_jungle_fruit_trees");
    public static final ResourceKey<Feature> SPARSE_JUNGLE_PATCH_WILD_PINEAPPLE = createKey("sparse_jungle_patch_wild_pineapple");
    public static final ResourceKey<Feature> SPARSE_JUNGLE_PATCH_WILD_POMEGRANATE = createKey("sparse_jungle_patch_wild_pomegranate");

    public static void init()
    {
        FishOfThieves.LOGGER.info("Registering Feature");
    }

    public static void bootstrap(BootstrapContext<Feature> context)
    {
        var placedFeature = context.lookup(Registries.PLACED_FEATURE);
        var blockStateProviders = context.lookup(Registries.BLOCK_STATE_PROVIDER);
        Holder<BlockStateProvider> belowTrunkProvider = blockStateProviders.getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);

        context.register(FISH_BONE, FishBoneFeature.INSTANCE);
        context.register(COCONUT_TREE, createCoconutTree(belowTrunkProvider)
                .decorators(List.of(new CoconutDecorator(0.6F, 0.45F, 2)))
                .belowTrunkProvider(BlockStateProvider.holderOf(Blocks.SAND))
                .ignoreVines()
                .build());
        context.register(OLD_COCONUT_TREE, createOldCoconutTree(belowTrunkProvider)
                .decorators(List.of(new CoconutDecorator(0.2F, 0.7F, 3)))
                .belowTrunkProvider(BlockStateProvider.holderOf(Blocks.SAND))
                .ignoreVines()
                .build());
        context.register(BANANA_TREE, createBananaTree(belowTrunkProvider)
                .decorators(List.of(
                        new BananaDecorator(0.4f, 0.2f, 0.4f, 6),
                        new BananaShootsDecorator(0.3f)))
                .belowTrunkProvider(BlockStateProvider.holderOf(Blocks.DIRT))
                .ignoreVines()
                .build());
        List<TreeDecorator> leafLitters = List.of(
                new PlaceOnGroundDecorator(96, 4, 2, Holder.direct(new WeightedStateProvider(VegetationFeatures.leafLitterPatchBuilder(1, 3)))),
                new PlaceOnGroundDecorator(150, 2, 2, Holder.direct(new WeightedStateProvider(VegetationFeatures.leafLitterPatchBuilder(1, 4)))));
        context.register(MANGO_TREE, createMangoTree(0.01F, belowTrunkProvider).build());
        context.register(MANGO_TREE_BEES_02, createMangoTree(0.2F, belowTrunkProvider).build());
        context.register(MANGO_TREE_LEAF_LITTER, createMangoTree(0.01F, leafLitters, belowTrunkProvider).build());
        context.register(MANGO_TREE_BEES_02_LEAF_LITTER, createMangoTree(0.2F, leafLitters, belowTrunkProvider).build());

        context.register(TREES_TROPICAL_ISLAND, new RandomSelectorFeature(List.of(
                new WeightedPlacedFeature(placedFeature.getOrThrow(TreePlacements.FANCY_OAK_LEAF_LITTER), 0.05F),
                new WeightedPlacedFeature(placedFeature.getOrThrow(FOTPlacements.MANGO_TREE_LEAF_LITTER_CHECKED), 0.05F),
                new WeightedPlacedFeature(placedFeature.getOrThrow(FOTPlacements.MANGO_TREE_BEES_02_LEAF_LITTER_CHECKED), 0.05F),
                new WeightedPlacedFeature(placedFeature.getOrThrow(FOTPlacements.BANANA_TREE_CHECKED), 0.1F),
                new WeightedPlacedFeature(placedFeature.getOrThrow(TreePlacements.FALLEN_JUNGLE_TREE), 0.0125F)
        ), placedFeature.getOrThrow(TreePlacements.JUNGLE_TREE_CHECKED)));
        context.register(TROPICAL_FLOWER, new SimpleBlockFeature(new WeightedStateProvider(WeightedList.<BlockState>builder()
                .add(FOTBlocks.PINK_PLUMERIA.defaultBlockState(), 12)
                .add(FOTBlocks.LIGHT_BLUE_PLUMERIA.defaultBlockState(), 10)
                .add(FOTBlocks.WHITE_PLUMERIA.defaultBlockState(), 8)
        )));
        context.register(WILD_PINEAPPLE, new SingleBlockFeature(Holder.direct(new WeightedStateProvider(WeightedList.<BlockState>builder()
                .add(FOTBlocks.PINEAPPLE_CROP.defaultBlockState().setValue(PineappleCropBlock.AGE, 0), 8)
                .add(FOTBlocks.PINEAPPLE_CROP.defaultBlockState().setValue(PineappleCropBlock.AGE, 1), 6)
                .add(FOTBlocks.PINEAPPLE_CROP.defaultBlockState().setValue(PineappleCropBlock.AGE, 2), 4)
                .add(FOTBlocks.PINEAPPLE_CROP.defaultBlockState().setValue(PineappleCropBlock.AGE, 3), 2)
        ))));
        context.register(TALL_WILD_PINEAPPLE, new SimpleAgeBlockFeature(
                new RandomizedIntStateProvider(BlockStateProvider.of(FOTBlocks.PINEAPPLE_CROP.defaultBlockState()), PineappleCropBlock.AGE, UniformInt.of(4, 5))));
        context.register(PATCH_WILD_PINEAPPLE, new RandomSelectorFeature(List.of(
                new WeightedPlacedFeature(placedFeature.getOrThrow(FOTPlacements.TALL_WILD_PINEAPPLE), 0.85F)),
                placedFeature.getOrThrow(FOTPlacements.WILD_PINEAPPLE)));
        context.register(PATCH_TROPICAL_MELON, new SimpleBlockFeature(BlockStateProvider.of(Blocks.MELON)));
        context.register(TREES_COCONUT, new SimpleRandomSelectorFeature(HolderSet.direct(
                placedFeature.getOrThrow(FOTPlacements.COCONUT_TREE_CHECKED),
                placedFeature.getOrThrow(FOTPlacements.OLD_COCONUT_TREE_CHECKED)
        )));
        context.register(WILD_POMEGRANATE, new SingleBlockFeature(Holder.direct(new WeightedStateProvider(WeightedList.<BlockState>builder()
                .add(FOTBlocks.POMEGRANATE_PLANT.defaultBlockState().setValue(PomegranatePlantBlock.AGE, 0), 8)
                .add(FOTBlocks.POMEGRANATE_PLANT.defaultBlockState().setValue(PomegranatePlantBlock.AGE, 1), 6)
                .add(FOTBlocks.POMEGRANATE_PLANT.defaultBlockState().setValue(PomegranatePlantBlock.AGE, 2), 4)
                .add(FOTBlocks.POMEGRANATE_PLANT.defaultBlockState().setValue(PomegranatePlantBlock.AGE, 3), 2)
        ))));
        context.register(TALL_WILD_POMEGRANATE, new SimpleAgeBlockFeature(
                new RandomizedIntStateProvider(BlockStateProvider.of(FOTBlocks.TALL_POMEGRANATE_PLANT.defaultBlockState()), PomegranatePlantBlock.AGE, UniformInt.of(0, 3))));
        context.register(PATCH_WILD_POMEGRANATE, new RandomSelectorFeature(List.of(
                new WeightedPlacedFeature(placedFeature.getOrThrow(FOTPlacements.TALL_WILD_POMEGRANATE), 0.5F)),
                placedFeature.getOrThrow(FOTPlacements.WILD_POMEGRANATE)));
        context.register(PATCH_TROPICAL_BUSH, new SimpleBlockFeature(
                        new WeightedStateProvider(WeightedList.<BlockState>builder()
                                .add(FOTBlocks.TROPICAL_MONSTERA.defaultBlockState(), 8)
                                .add(FOTBlocks.TROPICAL_RED_FERN.defaultBlockState(), 3)
                                .add(FOTBlocks.VERTICAL_BANANA_LEAVES.defaultBlockState(), 2))));
        context.register(PATCH_TROPICAL_BUSH_OPEN, new SimpleBlockFeature(
                        new WeightedStateProvider(WeightedList.<BlockState>builder()
                                .add(FOTBlocks.TROPICAL_MONSTERA.defaultBlockState(), 1)
                                .add(FOTBlocks.TROPICAL_RED_FERN.defaultBlockState(), 12)
                                .add(FOTBlocks.VERTICAL_BANANA_LEAVES.defaultBlockState(), 8))));
        context.register(TROPICAL_ISLAND_ROCK, new TropicalIslandBlockBlobFeature(Blocks.STONE.defaultBlockState(), BlockPredicate.matchesTag(BlockTags.FOREST_ROCK_CAN_PLACE_ON)));
        context.register(TROPICAL_ISLAND_SHORE, new TropicalIslandShoreFeature(UniformInt.of(2, 3)));

        context.register(SPARSE_JUNGLE_FRUIT_TREES, new SimpleRandomSelectorFeature(HolderSet.direct(
                placedFeature.getOrThrow(FOTPlacements.MANGO_TREE_LEAF_LITTER_CHECKED),
                placedFeature.getOrThrow(FOTPlacements.BANANA_TREE_CHECKED))));
        context.register(SPARSE_JUNGLE_PATCH_WILD_PINEAPPLE, new SimpleRandomSelectorFeature(HolderSet.direct(
                placedFeature.getOrThrow(FOTPlacements.TALL_WILD_PINEAPPLE),
                placedFeature.getOrThrow(FOTPlacements.WILD_PINEAPPLE))));
        context.register(SPARSE_JUNGLE_PATCH_WILD_POMEGRANATE, new SimpleRandomSelectorFeature(HolderSet.direct(
                placedFeature.getOrThrow(FOTPlacements.TALL_WILD_POMEGRANATE),
                placedFeature.getOrThrow(FOTPlacements.WILD_POMEGRANATE))));
    }

    private static TreeFeature.Builder createCoconutTree(Holder<BlockStateProvider> belowTrunkProvider)
    {
        return new TreeFeature.Builder(
                BlockStateProvider.of(FOTBlocks.COCONUT_LOG),
                new CoconutTrunkPlacer(8, 2, UniformInt.of(1, 2), UniformInt.of(1, 2), false, BlockStateProvider.holderOf(FOTBlocks.SMALL_COCONUT_LOG), BlockStateProvider.holderOf(FOTBlocks.MEDIUM_COCONUT_LOG), BlockStateProvider.holderOf(FOTBlocks.SMALL_TOP_COCONUT_LOG)),
                BlockStateProvider.of(FOTBlocks.COCONUT_FRONDS),
                new CoconutFrondsPlacer(2, 1, BlockStateProvider.holderOf(FOTBlocks.VERTICAL_COCONUT_FRONDS), BlockStateProvider.holderOf(FOTBlocks.COCONUT_FRONDS.defaultBlockState().setValue(CoconutFrondsBlock.PART, CoconutFrondsBlock.Part.MIDDLE)), BlockStateProvider.holderOf(FOTBlocks.COCONUT_FRONDS.defaultBlockState().setValue(CoconutFrondsBlock.PART, CoconutFrondsBlock.Part.TAIL)), Pair.of(8, 1)),
                new ThreeLayersFeatureSize(2, 2, 0, 2, 2, OptionalInt.empty()), belowTrunkProvider);
    }

    private static TreeFeature.Builder createOldCoconutTree(Holder<BlockStateProvider> belowTrunkProvider)
    {
        return new TreeFeature.Builder(
                BlockStateProvider.of(FOTBlocks.COCONUT_LOG),
                new CoconutTrunkPlacer(12, 3, UniformInt.of(8, 9), UniformInt.of(1, 2), true, BlockStateProvider.holderOf(FOTBlocks.SMALL_COCONUT_LOG), BlockStateProvider.holderOf(FOTBlocks.MEDIUM_COCONUT_LOG), BlockStateProvider.holderOf(FOTBlocks.SMALL_TOP_COCONUT_LOG)),
                BlockStateProvider.of(FOTBlocks.COCONUT_FRONDS),
                new CoconutFrondsPlacer(3, 1, BlockStateProvider.holderOf(FOTBlocks.VERTICAL_COCONUT_FRONDS), BlockStateProvider.holderOf(FOTBlocks.COCONUT_FRONDS.defaultBlockState().setValue(CoconutFrondsBlock.PART, CoconutFrondsBlock.Part.MIDDLE)), BlockStateProvider.holderOf(FOTBlocks.COCONUT_FRONDS.defaultBlockState().setValue(CoconutFrondsBlock.PART, CoconutFrondsBlock.Part.TAIL))),
                new ThreeLayersFeatureSize(2, 2, 0, 2, 2, OptionalInt.empty()), belowTrunkProvider);
    }

    private static TreeFeature.Builder createBananaTree(Holder<BlockStateProvider> belowTrunkProvider)
    {
        return new TreeFeature.Builder(
                BlockStateProvider.of(FOTBlocks.BANANA_STEM),
                new BananaTrunkPlacer(3, 6, BlockStateProvider.holderOf(FOTBlocks.BANANA_CLUSTER_GROWABLE_STEM)),
                BlockStateProvider.of(FOTBlocks.BANANA_LEAVES.defaultBlockState().setValue(BananaLeavesBlock.TYPE, BananaLeavesBlock.Type.UPPER)),
                new BananaLeavesPlacer(0.2f, BlockStateProvider.holderOf(FOTBlocks.VERTICAL_BANANA_LEAVES), BlockStateProvider.holderOf(FOTBlocks.BANANA_LEAVES.defaultBlockState().setValue(BananaLeavesBlock.PART, BananaLeavesBlock.Part.TAIL).setValue(BananaLeavesBlock.TYPE, BananaLeavesBlock.Type.UPPER))),
                new ThreeLayersFeatureSize(2, 2, 0, 2, 2, OptionalInt.empty()), belowTrunkProvider);
    }

    private static TreeFeature.Builder createMangoTree(float beehiveChance, List<TreeDecorator> additionalDecorators, Holder<BlockStateProvider> belowTrunkProvider)
    {
        var decorators = new ArrayList<>(List.of(
                new AttachedToLeavesDecorator(0.1F, 2, 0,
                        Holder.direct(new RandomizedIntBooleanStateProvider(BlockStateProvider.holderOf(FOTBlocks.HANGING_MANGO_FRUIT.defaultBlockState()),
                                AbstractMangoFruitBlock.AGE, UniformInt.of(0, 2),
                                AbstractMangoFruitBlock.FALLING, ConstantFloat.of(0.6f))), 2, List.of(Direction.DOWN)),
                new DirectionalAttachedToLeavesDecorator(0.5F, 1, 1,
                        new DirectionalRandomizedIntBooleanStateProvider(BlockStateProvider.holderOf(FOTBlocks.MANGO_FRUIT.defaultBlockState()),
                                AbstractMangoFruitBlock.AGE, UniformInt.of(0, 2),
                                MangoFruitBlock.FACING,
                                AbstractMangoFruitBlock.FALLING, ConstantFloat.of(0.6f)), 1, Direction.Plane.HORIZONTAL.stream().toList(), true),
                new BeehiveDecorator(beehiveChance)
        ));
        decorators.addAll(additionalDecorators);
        return new TreeFeature.Builder(BlockStateProvider.of(Blocks.OAK_LOG),
                new FancyTrunkPlacer(5, 11, 0),
                BlockStateProvider.of(FOTBlocks.MANGO_LEAVES),
                new FancyFoliagePlacer(ConstantInt.of(3),
                        ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)), belowTrunkProvider)
                .decorators(decorators)
                .ignoreVines();
    }

    private static TreeFeature.Builder createMangoTree(float beehiveChance, Holder<BlockStateProvider> belowTrunkProvider)
    {
        return createMangoTree(beehiveChance, List.of(), belowTrunkProvider);
    }

    private static ResourceKey<Feature> createKey(String name)
    {
        return ResourceKey.create(Registries.FEATURE, FishOfThieves.id(name));
    }
}