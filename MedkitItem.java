package net.arcanesurvival;

import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class MedkitItem extends Item {
    public MedkitItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.getHealth() >= user.getMaxHealth()) {
            return ActionResult.FAIL;
        }
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        user.heal(10.0f);
        user.removeStatusEffect(StatusEffects.POISON);
        user.removeStatusEffect(StatusEffects.WITHER);
        user.removeStatusEffect(StatusEffects.NAUSEA);
        user.removeStatusEffect(StatusEffects.SLOWNESS);
        user.getItemCooldownManager().set(stack, 40);
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }
}
