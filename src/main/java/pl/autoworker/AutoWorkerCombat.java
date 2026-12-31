package pl.autoworker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAnchorArgument;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.AABB;

public final class AutoWorkerCombat {
    private static int attackCooldown;

    private AutoWorkerCombat() {}

    public static void tick(Minecraft client, LocalPlayer player) {
        if (attackCooldown > 0) attackCooldown--;

        Monster target = client.level.getEntitiesOfClass(
                Monster.class,
                player.getBoundingBox().inflate(6.0),
                Entity::isAlive
        ).stream()
         .min((a, b) -> Double.compare(
                 player.distanceToSqr(a),
                 player.distanceToSqr(b)))
         .orElse(null);

        if (target == null) return;

        selectWeapon(player);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());

        if (player.distanceToSqr(target) <= 12.25 && attackCooldown == 0) {
            client.gameMode.attack(player, target);
            player.swing(InteractionHand.MAIN_HAND);
            attackCooldown = 10;
        }
    }

    private static void selectWeapon(LocalPlayer player) {
        Inventory inventory = player.getInventory();
        int selected = -1;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof SwordItem) {
                selected = slot;
                break;
            }
            if (selected < 0 && stack.getItem() instanceof AxeItem) {
                selected = slot;
            }
        }

        if (selected >= 9) {
            inventory.pickSlot(selected);
        } else if (selected >= 0) {
            inventory.setSelectedSlot(selected);
        }
    }
}
