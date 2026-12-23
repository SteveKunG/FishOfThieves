package com.stevekung.fishofthieves.mixin.animal;

import com.google.common.collect.ObjectArrays;
import com.stevekung.fishofthieves.registry.FOTEarlyItems;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Ocelot.class)
public class MixinOcelot
{
    @Shadow
    @Final
    @Mutable
    static Ingredient TEMPT_INGREDIENT;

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
            TEMPT_INGREDIENT = Ingredient.of(ObjectArrays.concat(TEMPT_INGREDIENT.getItems(), FOTEarlyItems.Cat.CAT_FOODS, ItemStack.class));
            MODIFIED = true;
        }
    }
}