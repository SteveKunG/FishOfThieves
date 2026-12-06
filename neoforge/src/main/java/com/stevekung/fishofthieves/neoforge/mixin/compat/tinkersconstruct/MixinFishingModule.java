//package com.stevekung.fishofthieves.neoforge.mixin.compat.tinkersconstruct;
//
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.Pseudo;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//
//import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//import com.llamalad7.mixinextras.sugar.Local;
//import com.moulberry.mixinconstraints.annotations.IfModLoaded;
//import com.stevekung.fishofthieves.FishOfThieves;
//import com.stevekung.fishofthieves.entity.FishingHookBait;
//
//import net.minecraft.world.InteractionHand;
//import net.minecraft.world.InteractionResult;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.player.Player;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.level.Level;
//
//import slimeknights.tconstruct.library.modifiers.ModifierEntry;
//import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
//import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
//import slimeknights.tconstruct.tools.entity.CombatFishingHook;
//import slimeknights.tconstruct.tools.modules.interaction.FishingModule;
//
//@Mixin(FishingModule.class)
//@Pseudo
//@IfModLoaded(value = "tconstruct", minVersion = "3.11.2.166") TODO
//public class MixinFishingModule
//{
//    @Inject(method = "onToolUse(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lslimeknights/tconstruct/library/modifiers/ModifierEntry;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lslimeknights/tconstruct/library/modifiers/hook/interaction/InteractionSource;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "net/minecraft/world/entity/projectile/FishingHook.retrieve(Lnet/minecraft/world/item/ItemStack;)I"))
//    private void fishofthieves$addBaitOnRetrieve(IToolStackView tool, ModifierEntry modifier, Player player, InteractionHand hand, InteractionSource source, CallbackInfoReturnable<InteractionResult> info, @Local ItemStack itemStack)
//    {
//        var baitStack = player.fishing.fishofthieves$getBaitStack();
//
//        if (!baitStack.isEmpty() && !player.getAbilities().instabuild && player.fishing.nibble == 0)
//        {
//            if (itemStack.isEmpty())
//            {
//                player.setItemInHand(hand, baitStack);
//            }
//            else if (!player.addItem(baitStack))
//            {
//                player.drop(baitStack, false);
//            }
//        }
//    }
//
//    @WrapOperation(method = "onToolUse(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lslimeknights/tconstruct/library/modifiers/ModifierEntry;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lslimeknights/tconstruct/library/modifiers/hook/interaction/InteractionSource;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "net/minecraft/world/level/Level.addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
//    private boolean fishofthieves$setBaitOnCast(Level level, Entity entity, Operation<Boolean> operation, @Local(argsOnly = true) Player player)
//    {
//        if (FishOfThieves.CONFIG.general.enableWormsAttachedHook)
//        {
//            var baitStack = FishingHookBait.getBait(player);
//
//            if (entity instanceof CombatFishingHook fishingHook && !baitStack.isEmpty())
//            {
//                fishingHook.fishofthieves$setBaitStack(baitStack.copyWithCount(1));
//
//                if (!player.getAbilities().instabuild)
//                {
//                    baitStack.shrink(1);
//
//                    if (baitStack.isEmpty())
//                    {
//                        player.getInventory().removeItem(baitStack);
//                    }
//                }
//                else
//                {
//                    fishingHook.fishofthieves$setIsCreative();
//                }
//            }
//        }
//        return operation.call(level, entity);
//    }
//}