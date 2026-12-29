package com.stevekung.fishofthieves.structure;

import com.stevekung.fishofthieves.FishOfThieves;
import com.stevekung.fishofthieves.registry.FOTBlocks;
import com.stevekung.fishofthieves.registry.FOTLootTables;
import com.stevekung.fishofthieves.registry.FOTStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;
import java.util.Map;

public class SeapostPieces
{
    private static final Identifier SEAPOST = FishOfThieves.id("seapost");
    private static final Identifier SEAPOST_BASE = FishOfThieves.id("seapost_base");
    // Center of the seapost template
    private static final BlockPos SEAPOST_PIVOT = new BlockPos(9, 0, 16);
    // Position of the seapost template inside the base platform template, it sits right on top of the platform
    private static final BlockPos BASE_OFFSET = new BlockPos(5, 11, 9);
    // Both pieces must rotate around the same block, otherwise they will be misaligned
    private static final Map<Identifier, BlockPos> PIVOTS = Map.of(SEAPOST, SEAPOST_PIVOT, SEAPOST_BASE, SEAPOST_PIVOT.offset(BASE_OFFSET));
    private static final List<Block> POTTED_BLOCKS = List.of(Blocks.POTTED_POPPY, Blocks.POTTED_DANDELION, Blocks.POTTED_AZURE_BLUET, Blocks.POTTED_DEAD_BUSH,
            Blocks.POTTED_MANGROVE_PROPAGULE, Blocks.POTTED_AZALEA, Blocks.POTTED_FLOWERING_AZALEA, FOTBlocks.POTTED_PINK_PLUMERIA, FOTBlocks.POTTED_WHITE_PLUMERIA, FOTBlocks.POTTED_LIGHT_BLUE_PLUMERIA);

    public static void addPieces(StructureTemplateManager structureTemplateManager, BlockPos pos, Rotation rotation, StructurePiecesBuilder pieces)
    {
        pieces.addPiece(new SeapostPiece(structureTemplateManager, SEAPOST, pos, rotation));
        pieces.addPiece(new SeapostPiece(structureTemplateManager, SEAPOST_BASE, pos, rotation));
    }

    public static class SeapostPiece extends TemplateStructurePiece
    {
        public SeapostPiece(StructureTemplateManager structureTemplateManager, Identifier resourceLocation, BlockPos blockPos, Rotation rotation)
        {
            super(FOTStructures.PieceType.SEAPOST_PIECE, 0, structureTemplateManager, resourceLocation, resourceLocation.toString(), makeSettings(rotation, resourceLocation), blockPos.subtract(PIVOTS.get(resourceLocation)));
        }

        @SuppressWarnings("deprecation")
        public SeapostPiece(StructureTemplateManager structureTemplateManager, CompoundTag compoundTag)
        {
            super(FOTStructures.PieceType.SEAPOST_PIECE, compoundTag, structureTemplateManager, resourceLocation -> makeSettings(compoundTag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow(), resourceLocation));
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag)
        {
            super.addAdditionalSaveData(context, tag);
            tag.putString("Rot", this.placeSettings.getRotation().name());
        }

        public boolean isBase()
        {
            return this.templateName.equals(SEAPOST_BASE.toString());
        }

        private static StructurePlaceSettings makeSettings(Rotation rotation, Identifier location)
        {
            return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).setRotationPivot(PIVOTS.get(location)).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }

        private ResourceKey<LootTable> getRandomLootTables(RandomSource random)
        {
            if (random.nextFloat() < 0.35f)
            {
                return FOTLootTables.Chests.SEAPOST_BARREL_COMBAT;
            }
            else if (random.nextFloat() < 0.2f)
            {
                return FOTLootTables.Chests.SEAPOST_BARREL_FIREWORK;
            }
            else
            {
                return FOTLootTables.Chests.SEAPOST_BARREL_SUPPLY;
            }
        }

        @Override
        protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box)
        {
            var villagerTypeLookup = level.holderLookup(Registries.VILLAGER_TYPE);
            var villagerProfessionLookup = level.holderLookup(Registries.VILLAGER_PROFESSION);

            switch (name)
            {
                case "seapost_barrel" ->
                {
                    var blockEntity = level.getBlockEntity(pos.below());

                    if (blockEntity instanceof RandomizableContainer randomizableContainer)
                    {
                        randomizableContainer.setLootTable(this.getRandomLootTables(random), random.nextLong());
                    }
                }
                case "seapost_barrel_with_flower_pot" ->
                {
                    var blockEntity = level.getBlockEntity(pos.below());

                    if (blockEntity instanceof RandomizableContainer randomizableContainer)
                    {
                        randomizableContainer.setLootTable(this.getRandomLootTables(random), random.nextLong());
                    }
                    level.setBlock(pos, Util.getRandom(POTTED_BLOCKS, random).defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                case "seapost_leather_worker" ->
                {
                    var villager = EntityTypes.VILLAGER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                    villager.setVillagerData(new VillagerData(villagerTypeLookup.getOrThrow(VillagerType.PLAINS), villagerProfessionLookup.getOrThrow(VillagerProfession.LEATHERWORKER), 1));
                    villager.setPersistenceRequired();
                    villager.snapTo(pos, 0.0F, 0.0F);
                    villager.finalizeSpawn(level, level.getCurrentDifficultyAt(villager.blockPosition()), EntitySpawnReason.STRUCTURE, null);
                    level.addFreshEntityWithPassengers(villager);
                    level.setBlock(pos, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, this.placeSettings.getRotation().rotate(Direction.NORTH)).setValue(TrapDoorBlock.HALF, Half.TOP).setValue(TrapDoorBlock.OPEN, true), Block.UPDATE_CLIENTS);
                }
                case "seapost_fisherman" ->
                {
                    var villager = EntityTypes.VILLAGER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                    villager.setVillagerData(new VillagerData(villagerTypeLookup.getOrThrow(VillagerType.PLAINS), villagerProfessionLookup.getOrThrow(VillagerProfession.FISHERMAN), 1));
                    villager.setPersistenceRequired();
                    villager.snapTo(pos, 0.0F, 0.0F);
                    villager.finalizeSpawn(level, level.getCurrentDifficultyAt(villager.blockPosition()), EntitySpawnReason.STRUCTURE, null);
                    level.addFreshEntityWithPassengers(villager);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                case "random_fish_bone" ->
                        level.setBlock(pos, FOTBlocks.FISH_BONE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)), Block.UPDATE_CLIENTS);
            }
        }
    }
}