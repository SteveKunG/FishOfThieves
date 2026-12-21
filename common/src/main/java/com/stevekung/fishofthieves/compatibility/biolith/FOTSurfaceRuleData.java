package com.stevekung.fishofthieves.compatibility.biolith;

import com.stevekung.fishofthieves.registry.FOTBiomes;
import com.stevekung.fishofthieves.registry.FOTNoises;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.material.VanillaMaterialConditions;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;

public class FOTSurfaceRuleData
{
    private static final MaterialRule SAND = makeStateRule(Blocks.SAND);
    private static final MaterialRule SANDSTONE = makeStateRule(Blocks.SANDSTONE);

    public static MaterialRule overworld(RegistryAccess registryAccess)
    {
        var materialCondition = registryAccess.lookupOrThrow(Registries.MATERIAL_CONDITION);
        var biomes = registryAccess.lookupOrThrow(Registries.BIOME);
        return MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.abovePreliminarySurface(), makeRules(materialCondition, biomes)));
    }

    private static MaterialRule makeRules(HolderGetter<MaterialCondition> materialCondition, HolderGetter<Biome> biomes)
    {
        var waterAboveCheck = MaterialRules.waterBlockCheck(1, 0);
        var notUnderwater = MaterialRules.waterBlockCheck(0, 0);
        var sixBelowWater = MaterialRules.waterStartCheck(-6, -1);
        var sandWithSandstone = MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.getCondition(materialCondition, VanillaMaterialConditions.ON_CEILING), SANDSTONE), SAND);

        var surfaceBelow64 = MaterialRules.not(
                MaterialRules.yStartCheck(
                        VerticalAnchor.absolute(64), 0));

        return MaterialRules.sequence(

                MaterialRules.ifTrue(
                        sixBelowWater,
                        MaterialRules.sequence(
                                MaterialRules.ifTrue(
                                        MaterialRules.getCondition(materialCondition, VanillaMaterialConditions.UNDER_FLOOR),
                                        MaterialRules.sequence(
                                                MaterialRules.ifTrue(MaterialRules.isBiome(biomes, FOTBiomes.TROPICAL_ISLAND),
                                                        MaterialRules.sequence(
                                                                MaterialRules.ifTrue(surfaceBelow64,
                                                                        MaterialRules.ifTrue(MaterialRules.not(waterAboveCheck), sandWithSandstone))
                                                        )
                                                )
                                        ))
                        )
                ),

                MaterialRules.ifTrue(
                        MaterialRules.getCondition(materialCondition, VanillaMaterialConditions.ON_FLOOR),
                        MaterialRules.sequence(
                                MaterialRules.ifTrue(MaterialRules.isBiome(biomes, FOTBiomes.TROPICAL_ISLAND),
                                        MaterialRules.ifTrue(notUnderwater, MaterialRules.sequence(
                                                MaterialRules.ifTrue(
                                                        MaterialRules.noiseCondition2d(FOTNoises.SAND_PATCHES, -0.6, -0.45), SAND),

                                                MaterialRules.ifTrue(
                                                        MaterialRules.noiseCondition2d(FOTNoises.SAND_PATCHES, 0.1, 0.2), SAND)
                                        )))
                        )
                )

        );
    }

    private static MaterialRule makeStateRule(Block block)
    {
        return MaterialRules.state(block.defaultBlockState());
    }
}