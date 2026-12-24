package com.stevekung.fishofthieves.item;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GuardianFruitItem extends Item
{
    public GuardianFruitItem(Item.Properties properties)
    {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity livingEntity)
    {
        if (!level.isClientSide())
        {
            livingEntity.removeEffect(MobEffects.MINING_FATIGUE);
        }

        return super.finishUsingItem(itemStack, level, livingEntity);
    }
}