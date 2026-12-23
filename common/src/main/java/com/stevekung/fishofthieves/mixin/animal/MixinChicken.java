package com.stevekung.fishofthieves.mixin.animal;

import com.google.common.collect.ObjectArrays;
import com.stevekung.fishofthieves.registry.FOTEarlyItems;
import com.stevekung.fishofthieves.registry.FOTTags;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Chicken.class)
public class MixinChicken
{
    @Shadow
    @Final
    @Mutable
    static Ingredient FOOD_ITEMS;

    @Unique
    private static boolean MODIFIED;

    @Inject(method = "registerGoals", at = @At("HEAD"))
    private void fishofthieves$addFoodsBeforeGoals(CallbackInfo info)
    {
        addFoods();
    }

    @Inject(method = "<init>*", at = @At("TAIL"))
    private void fishofthieves$addFoods(CallbackInfo info)
    {
        addFoods();
    }

    @Unique
    private static void addFoods()
    {
        // Modifying tempt items when creating the first entity instance
        // This fixes compatibility with other mods. Entity food item tag doesn't exist in this version yet, so I had no choice...
        if (!MODIFIED)
        {
            FOOD_ITEMS = Ingredient.of(ObjectArrays.concat(FOOD_ITEMS.getItems(), ObjectArrays.concat(Ingredient.of(FOTTags.Items.WORMS).getItems(), FOTEarlyItems.Chicken.CHICKEN_FOODS, ItemStack.class), ItemStack.class));
            MODIFIED = true;
        }
    }
}