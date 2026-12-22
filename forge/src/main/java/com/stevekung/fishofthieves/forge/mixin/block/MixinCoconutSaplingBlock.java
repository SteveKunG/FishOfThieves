package com.stevekung.fishofthieves.forge.mixin.block;

import com.stevekung.fishofthieves.block.CoconutSaplingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CoconutSaplingBlock.class)
public abstract class MixinCoconutSaplingBlock implements IPlantable
{
    @Override
    public PlantType getPlantType(BlockGetter level, BlockPos pos)
    {
        return PlantType.DESERT;
    }
}