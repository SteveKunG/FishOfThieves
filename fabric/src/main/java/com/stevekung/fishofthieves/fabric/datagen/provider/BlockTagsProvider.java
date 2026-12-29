package com.stevekung.fishofthieves.fabric.datagen.provider;

import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.registry.FOTBlocks;
import com.stevekung.fishofthieves.registry.FOTTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class BlockTagsProvider extends FabricTagsProvider.BlockTagsProvider
{
    public BlockTagsProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> provider)
    {
        super(dataOutput, provider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(FOTBlocks.FISH_BONE);
        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE).forceAddTag(FOTTags.Blocks.FISH_PLAQUE)
                .forceAddTag(FOTTags.Blocks.BANANA_CLUSTER_PLANTS)
                .forceAddTag(FOTTags.Blocks.BANANA_CLUSTERS)
                .add(FOTBlocks.COCONUT_FRUIT, FOTBlocks.PINEAPPLE_CROP,
                        FOTBlocks.UNDERRIPE_PINEAPPLE_BLOCK, FOTBlocks.RIPE_PINEAPPLE_BLOCK,
                        FOTBlocks.CROWNLESS_RIPE_PINEAPPLE_BLOCK, FOTBlocks.PRISMARIZED_LOG, FOTBlocks.BUDDING_PRISMARIZED_LOG);
        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_HOE).add(FOTBlocks.MANGO_LEAVES);
        this.valueLookupBuilder(BlockTags.OVERWORLD_NATURAL_LOGS).add(FOTBlocks.COCONUT_LOG, FOTBlocks.SMALL_COCONUT_LOG,
                FOTBlocks.COCONUT_FRUIT_GROWABLE_LOG, FOTBlocks.SMALL_TOP_COCONUT_LOG,
                FOTBlocks.MEDIUM_COCONUT_LOG).forceAddTag(FOTTags.Blocks.BANANA_STEMS);
        this.valueLookupBuilder(BlockTags.LOGS_THAT_BURN).forceAddTag(FOTTags.Blocks.COCONUT_LOGS).forceAddTag(FOTTags.Blocks.SMALL_COCONUT_LOGS).forceAddTag(FOTTags.Blocks.BANANA_STEMS);
        this.valueLookupBuilder(BlockTags.LEAVES).add(FOTBlocks.COCONUT_FRONDS, FOTBlocks.BANANA_LEAVES, FOTBlocks.VERTICAL_BANANA_LEAVES, FOTBlocks.VERTICAL_COCONUT_FRONDS,
                FOTBlocks.MANGO_LEAVES);
        this.valueLookupBuilder(BlockTags.SMALL_FLOWERS).add(FOTBlocks.PINK_PLUMERIA, FOTBlocks.LIGHT_BLUE_PLUMERIA, FOTBlocks.WHITE_PLUMERIA);
        this.valueLookupBuilder(BlockTags.FLOWER_POTS).add(FOTBlocks.POTTED_PINK_PLUMERIA, FOTBlocks.POTTED_MANGO_PIT, FOTBlocks.POTTED_MANGO_SAPLING, FOTBlocks.POTTED_BANANA_SHOOTS,
                FOTBlocks.POTTED_POMEGRANATE_PLANT, FOTBlocks.POTTED_POMEGRANATE_SAPLING, FOTBlocks.POTTED_TROPICAL_RED_FERN, FOTBlocks.POTTED_TROPICAL_MONSTERA,
                FOTBlocks.POTTED_LIGHT_BLUE_PLUMERIA);
        this.valueLookupBuilder(BlockTags.PLANKS).add(FOTBlocks.COCONUT_PLANKS);
        this.valueLookupBuilder(BlockTags.WOODEN_BUTTONS).add(FOTBlocks.COCONUT_BUTTON);
        this.valueLookupBuilder(BlockTags.WOODEN_FENCES).add(FOTBlocks.COCONUT_FENCE);
        this.valueLookupBuilder(BlockTags.FENCE_GATES).add(FOTBlocks.COCONUT_FENCE_GATE);
        this.valueLookupBuilder(BlockTags.WOODEN_PRESSURE_PLATES).add(FOTBlocks.COCONUT_PRESSURE_PLATE);
        this.valueLookupBuilder(BlockTags.WOODEN_SLABS).add(FOTBlocks.COCONUT_SLAB);
        this.valueLookupBuilder(BlockTags.WOODEN_STAIRS).add(FOTBlocks.COCONUT_STAIRS);
        this.valueLookupBuilder(BlockTags.STANDING_SIGNS).add(FOTBlocks.COCONUT_SIGN);
        this.valueLookupBuilder(BlockTags.WALL_SIGNS).add(FOTBlocks.COCONUT_WALL_SIGN);
        this.valueLookupBuilder(BlockTags.CEILING_HANGING_SIGNS).add(FOTBlocks.COCONUT_HANGING_SIGN);
        this.valueLookupBuilder(BlockTags.WALL_HANGING_SIGNS).add(FOTBlocks.COCONUT_WALL_HANGING_SIGN);
        this.valueLookupBuilder(BlockTags.WOODEN_TRAPDOORS).add(FOTBlocks.COCONUT_TRAPDOOR);
        this.valueLookupBuilder(BlockTags.WOODEN_DOORS).add(FOTBlocks.COCONUT_DOOR);
        this.valueLookupBuilder(BlockTags.SAPLINGS).add(FOTBlocks.COCONUT_SAPLING, FOTBlocks.BANANA_SHOOTS, FOTBlocks.MANGO_SAPLING);
        this.valueLookupBuilder(BlockTags.ENCHANTMENT_POWER_TRANSMITTER).add(FOTBlocks.BANANA_BLOSSOM, FOTBlocks.TROPICAL_RED_FERN, FOTBlocks.TROPICAL_MONSTERA);
        this.valueLookupBuilder(BlockTags.BEE_GROWABLES).add(FOTBlocks.UNDERRIPE_BANANA_CLUSTER_PLANT, FOTBlocks.BARELY_RIPE_BANANA_CLUSTER_PLANT,
                FOTBlocks.PINEAPPLE_CROP, FOTBlocks.MANGO_FRUIT, FOTBlocks.HANGING_MANGO_FRUIT, FOTBlocks.MANGO_PIT,
                FOTBlocks.POMEGRANATE_PLANT, FOTBlocks.TALL_POMEGRANATE_PLANT, FOTBlocks.POMEGRANATE_SAPLING);
        this.valueLookupBuilder(BlockTags.FLOWERS).add(FOTBlocks.BANANA_BLOSSOM, FOTBlocks.BANANA_BLOSSOM_PLANT, FOTBlocks.PINEAPPLE_CROP, FOTBlocks.POMEGRANATE_PLANT, FOTBlocks.TALL_POMEGRANATE_PLANT);
        this.valueLookupBuilder(BlockTags.MAINTAINS_FARMLAND).add(FOTBlocks.PINEAPPLE_CROP);
        this.valueLookupBuilder(BlockTags.INSIDE_STEP_SOUND_BLOCKS).add(FOTBlocks.VERTICAL_BANANA_LEAVES, FOTBlocks.VERTICAL_COCONUT_FRONDS,
                FOTBlocks.TROPICAL_MONSTERA, FOTBlocks.TROPICAL_RED_FERN);
        this.valueLookupBuilder(BlockTags.REPLACEABLE_BY_TREES).add(FOTBlocks.COCONUT_FRUIT, FOTBlocks.MANGO_FRUIT, FOTBlocks.HANGING_MANGO_FRUIT);
        this.valueLookupBuilder(BlockTags.BEE_ATTRACTIVE).add(FOTBlocks.PINK_PLUMERIA, FOTBlocks.WHITE_PLUMERIA, FOTBlocks.LIGHT_BLUE_PLUMERIA,
                FOTBlocks.POMEGRANATE_PLANT, FOTBlocks.TALL_POMEGRANATE_PLANT, FOTBlocks.PINEAPPLE_CROP, FOTBlocks.BANANA_BLOSSOM, FOTBlocks.BANANA_BLOSSOM_PLANT);

        var replaceableList = provider.lookupOrThrow(Registries.BLOCK)
                .filterElements(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(FishOfThieves.MOD_ID) && block.defaultBlockState().canBeReplaced())
                .listElementIds().toList();

        if (!replaceableList.isEmpty())
        {
            replaceableList.forEach(this.builder(BlockTags.REPLACEABLE)::add);
        }

        this.valueLookupBuilder(FOTTags.Blocks.FIRELIGHT_DEVILFISH_WARM_BLOCKS).add(Blocks.MAGMA_BLOCK);
        this.valueLookupBuilder(FOTTags.Blocks.CORAL_WILDSPLASH_SPAWNABLE_ON).forceAddTag(BlockTags.CORALS).forceAddTag(BlockTags.CORAL_BLOCKS).forceAddTag(BlockTags.WALL_CORALS);
        this.valueLookupBuilder(FOTTags.Blocks.AMETHYST_ISLEHOPPER_SPAWNABLE_ON).forceAddTag(BlockTags.CRYSTAL_SOUND_BLOCKS);
        this.valueLookupBuilder(FOTTags.Blocks.EARTHWORMS_DROPS).forceAddTag(BlockTags.DIRT).forceAddTag(BlockTags.GRASS_BLOCKS).add(Blocks.GRASS_BLOCK);
        this.valueLookupBuilder(FOTTags.Blocks.GRUBS_DROPS).forceAddTag(BlockTags.SAND);
        this.valueLookupBuilder(FOTTags.Blocks.LEECHES_DROPS).forceAddTag(BlockTags.SAND).add(Blocks.MUD, Blocks.MUDDY_MANGROVE_ROOTS);
        this.valueLookupBuilder(FOTTags.Blocks.EARTHWORMS_DROP_BLACKLIST).add(Blocks.MOSS_BLOCK, Blocks.COARSE_DIRT, Blocks.MYCELIUM, Blocks.MUD, Blocks.MUDDY_MANGROVE_ROOTS);
        this.valueLookupBuilder(FOTTags.Blocks.WOODEN_FISH_PLAQUE).add(FOTBlocks.OAK_FISH_PLAQUE, FOTBlocks.SPRUCE_FISH_PLAQUE,
                FOTBlocks.BIRCH_FISH_PLAQUE, FOTBlocks.JUNGLE_FISH_PLAQUE, FOTBlocks.ACACIA_FISH_PLAQUE,
                FOTBlocks.DARK_OAK_FISH_PLAQUE, FOTBlocks.MANGROVE_FISH_PLAQUE, FOTBlocks.CHERRY_FISH_PLAQUE, FOTBlocks.PALE_OAK_FISH_PLAQUE,
                FOTBlocks.BAMBOO_FISH_PLAQUE, FOTBlocks.CRIMSON_FISH_PLAQUE, FOTBlocks.WARPED_FISH_PLAQUE, FOTBlocks.COCONUT_FISH_PLAQUE);
        this.valueLookupBuilder(FOTTags.Blocks.IRON_FRAME_FISH_PLAQUE).add(FOTBlocks.IRON_FRAME_OAK_FISH_PLAQUE, FOTBlocks.IRON_FRAME_SPRUCE_FISH_PLAQUE,
                FOTBlocks.IRON_FRAME_BIRCH_FISH_PLAQUE, FOTBlocks.IRON_FRAME_JUNGLE_FISH_PLAQUE, FOTBlocks.IRON_FRAME_ACACIA_FISH_PLAQUE,
                FOTBlocks.IRON_FRAME_DARK_OAK_FISH_PLAQUE, FOTBlocks.IRON_FRAME_MANGROVE_FISH_PLAQUE, FOTBlocks.IRON_FRAME_CHERRY_FISH_PLAQUE, FOTBlocks.IRON_FRAME_PALE_OAK_FISH_PLAQUE,
                FOTBlocks.IRON_FRAME_BAMBOO_FISH_PLAQUE, FOTBlocks.IRON_FRAME_CRIMSON_FISH_PLAQUE, FOTBlocks.IRON_FRAME_WARPED_FISH_PLAQUE,
                FOTBlocks.IRON_FRAME_COCONUT_FISH_PLAQUE);
        this.valueLookupBuilder(FOTTags.Blocks.COPPER_FRAME_FISH_PLAQUE).add(FOTBlocks.COPPER_FRAME_OAK_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_SPRUCE_FISH_PLAQUE,
                FOTBlocks.COPPER_FRAME_BIRCH_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_JUNGLE_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_ACACIA_FISH_PLAQUE,
                FOTBlocks.COPPER_FRAME_DARK_OAK_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_MANGROVE_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_CHERRY_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_PALE_OAK_FISH_PLAQUE,
                FOTBlocks.COPPER_FRAME_BAMBOO_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_CRIMSON_FISH_PLAQUE, FOTBlocks.COPPER_FRAME_WARPED_FISH_PLAQUE,
                FOTBlocks.COPPER_FRAME_COCONUT_FISH_PLAQUE);
        this.valueLookupBuilder(FOTTags.Blocks.GOLDEN_FRAME_FISH_PLAQUE).add(FOTBlocks.GOLDEN_FRAME_OAK_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_SPRUCE_FISH_PLAQUE,
                FOTBlocks.GOLDEN_FRAME_BIRCH_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_JUNGLE_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_ACACIA_FISH_PLAQUE,
                FOTBlocks.GOLDEN_FRAME_DARK_OAK_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_MANGROVE_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_CHERRY_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_PALE_OAK_FISH_PLAQUE,
                FOTBlocks.GOLDEN_FRAME_BAMBOO_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_CRIMSON_FISH_PLAQUE, FOTBlocks.GOLDEN_FRAME_WARPED_FISH_PLAQUE,
                FOTBlocks.GOLDEN_FRAME_COCONUT_FISH_PLAQUE);
        this.valueLookupBuilder(FOTTags.Blocks.GILDED_FRAME_FISH_PLAQUE).add(FOTBlocks.GILDED_OAK_FISH_PLAQUE, FOTBlocks.GILDED_SPRUCE_FISH_PLAQUE,
                FOTBlocks.GILDED_BIRCH_FISH_PLAQUE, FOTBlocks.GILDED_JUNGLE_FISH_PLAQUE, FOTBlocks.GILDED_ACACIA_FISH_PLAQUE, FOTBlocks.GILDED_DARK_OAK_FISH_PLAQUE,
                FOTBlocks.GILDED_MANGROVE_FISH_PLAQUE, FOTBlocks.GILDED_CHERRY_FISH_PLAQUE, FOTBlocks.GILDED_PALE_OAK_FISH_PLAQUE, FOTBlocks.GILDED_BAMBOO_FISH_PLAQUE, FOTBlocks.GILDED_CRIMSON_FISH_PLAQUE,
                FOTBlocks.GILDED_WARPED_FISH_PLAQUE, FOTBlocks.GILDED_COCONUT_FISH_PLAQUE);
        this.valueLookupBuilder(FOTTags.Blocks.FISH_REPELLENTS).add(Blocks.MAGMA_BLOCK, Blocks.BUBBLE_COLUMN);
        this.valueLookupBuilder(FOTTags.Blocks.FISH_PLAQUE).forceAddTag(FOTTags.Blocks.WOODEN_FISH_PLAQUE).forceAddTag(FOTTags.Blocks.IRON_FRAME_FISH_PLAQUE).forceAddTag(FOTTags.Blocks.COPPER_FRAME_FISH_PLAQUE).forceAddTag(FOTTags.Blocks.GOLDEN_FRAME_FISH_PLAQUE).forceAddTag(FOTTags.Blocks.GILDED_FRAME_FISH_PLAQUE);
        this.valueLookupBuilder(FOTTags.Blocks.NON_FULL_LOGS).forceAddTag(FOTTags.Blocks.SMALL_COCONUT_LOGS).forceAddTag(FOTTags.Blocks.BANANA_STEMS)
                .add(FOTBlocks.MEDIUM_COCONUT_LOG, FOTBlocks.MEDIUM_COCONUT_WOOD,
                        FOTBlocks.STRIPPED_MEDIUM_COCONUT_LOG,
                        FOTBlocks.STRIPPED_MEDIUM_COCONUT_WOOD);
        this.valueLookupBuilder(FOTTags.Blocks.COCONUT_LOGS).add(FOTBlocks.COCONUT_LOG, FOTBlocks.MEDIUM_COCONUT_LOG,
                FOTBlocks.SMALL_COCONUT_LOG, FOTBlocks.SMALL_COCONUT_WOOD,
                FOTBlocks.STRIPPED_SMALL_COCONUT_LOG, FOTBlocks.STRIPPED_SMALL_COCONUT_WOOD,
                FOTBlocks.COCONUT_WOOD, FOTBlocks.MEDIUM_COCONUT_WOOD,
                FOTBlocks.STRIPPED_COCONUT_LOG, FOTBlocks.STRIPPED_COCONUT_WOOD, FOTBlocks.STRIPPED_MEDIUM_COCONUT_LOG,
                FOTBlocks.STRIPPED_MEDIUM_COCONUT_WOOD);
        this.valueLookupBuilder(FOTTags.Blocks.SMALL_COCONUT_LOGS).add(FOTBlocks.SMALL_COCONUT_LOG, FOTBlocks.SMALL_COCONUT_WOOD,
                FOTBlocks.COCONUT_FRUIT_GROWABLE_LOG, FOTBlocks.SMALL_TOP_COCONUT_LOG,
                FOTBlocks.STRIPPED_SMALL_COCONUT_LOG, FOTBlocks.STRIPPED_SMALL_COCONUT_WOOD);
        this.valueLookupBuilder(FOTTags.Blocks.COCONUT_GROWABLE_LOG_SPAWNABLE).forceAddTag(FOTTags.Blocks.SMALL_COCONUT_LOGS).add(FOTBlocks.MEDIUM_COCONUT_LOG);
        this.valueLookupBuilder(FOTTags.Blocks.BANANA_STEMS).add(FOTBlocks.BANANA_STEM, FOTBlocks.BANANA_CLUSTER_GROWABLE_STEM);
        this.valueLookupBuilder(FOTTags.Blocks.BANANA_CLUSTER_PLANTS).add(FOTBlocks.RIPE_BANANA_CLUSTER_PLANT, FOTBlocks.BARELY_RIPE_BANANA_CLUSTER_PLANT,
                FOTBlocks.UNDERRIPE_BANANA_CLUSTER_PLANT);
        this.valueLookupBuilder(FOTTags.Blocks.BANANA_CLUSTERS).add(FOTBlocks.RIPE_BANANA_CLUSTER, FOTBlocks.BARELY_RIPE_BANANA_CLUSTER,
                FOTBlocks.UNDERRIPE_BANANA_CLUSTER);
        this.valueLookupBuilder(FOTTags.Blocks.BANANA_SHOOTS_PLACEABLE_ON).forceAddTag(BlockTags.DIRT).forceAddTag(BlockTags.GRASS_BLOCKS).forceAddTag(BlockTags.SUBSTRATE_OVERWORLD);
        this.valueLookupBuilder(FOTTags.Blocks.MANGO_FRUITS).add(FOTBlocks.MANGO_FRUIT, FOTBlocks.HANGING_MANGO_FRUIT);
        this.valueLookupBuilder(FOTTags.Blocks.SEAPOST_SLOPE_REPLACEABLES).forceAddTag(BlockTags.SUBSTRATE_OVERWORLD).forceAddTag(BlockTags.SAND).add(Blocks.GRAVEL, Blocks.CLAY, Blocks.SANDSTONE);

        this.valueLookupBuilder(FOTTags.Blocks.SERENE_SEASONS_YEAR_ROUND_CROPS)
                .add(FOTBlocks.BANANA_SHOOTS, FOTBlocks.BANANA_SHOOTS_PLANT,
                        FOTBlocks.GUARDIAN_FRUIT)
                .forceAddTag(FOTTags.Blocks.BANANA_CLUSTERS)
                .forceAddTag(FOTTags.Blocks.BANANA_CLUSTER_PLANTS);
        this.valueLookupBuilder(FOTTags.Blocks.SERENE_SEASONS_SPRING_CROPS)
                .add(FOTBlocks.PINEAPPLE_CROP, FOTBlocks.MANGO_SAPLING, FOTBlocks.MANGO_PIT, FOTBlocks.POMEGRANATE_SAPLING,
                        FOTBlocks.POMEGRANATE_PLANT, FOTBlocks.TALL_POMEGRANATE_PLANT)
                .forceAddTag(FOTTags.Blocks.MANGO_FRUITS);
        this.valueLookupBuilder(FOTTags.Blocks.SERENE_SEASONS_SUMMER_CROPS)
                .add(FOTBlocks.COCONUT_SAPLING, FOTBlocks.COCONUT_FRUIT,
                        FOTBlocks.PINEAPPLE_CROP, FOTBlocks.MANGO_SAPLING, FOTBlocks.MANGO_PIT, FOTBlocks.POMEGRANATE_SAPLING,
                        FOTBlocks.POMEGRANATE_PLANT, FOTBlocks.TALL_POMEGRANATE_PLANT)
                .forceAddTag(FOTTags.Blocks.MANGO_FRUITS);
        this.valueLookupBuilder(FOTTags.Blocks.SERENE_SEASONS_AUTUMN_CROPS)
                .add(FOTBlocks.POMEGRANATE_SAPLING, FOTBlocks.POMEGRANATE_PLANT, FOTBlocks.TALL_POMEGRANATE_PLANT);
        this.valueLookupBuilder(FOTTags.Blocks.SERENE_SEASONS_UNBREAKABLE_INFERTILE_CROPS)
                .add(FOTBlocks.BANANA_SHOOTS, FOTBlocks.BANANA_SHOOTS_PLANT, FOTBlocks.POMEGRANATE_SAPLING,
                        FOTBlocks.COCONUT_SAPLING, FOTBlocks.PINEAPPLE_CROP, FOTBlocks.MANGO_SAPLING, FOTBlocks.MANGO_PIT,
                        FOTBlocks.POMEGRANATE_PLANT, FOTBlocks.TALL_POMEGRANATE_PLANT);
        this.valueLookupBuilder(BlockTags.WOODEN_SHELVES).add(FOTBlocks.COCONUT_SHELF);
    }
}