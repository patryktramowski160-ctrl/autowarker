package pl.autoworker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AutoWorkerMiner {
    private static BlockPos activeTarget;
    private static BlockPos startedTarget;
    private static int scanCooldown;
    private static boolean autoEating;

    private AutoWorkerMiner() {}

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.gameMode == null) {
            stop(client);
            return;
        }

        manageFood(client, player);

        if (!AutoWorkerConfig.miningEnabled || client.screen != null
                || !AutoWorkerClient.hasSelection() || autoEating) {
            stopMining(client);
            return;
        }

        // Pause instead of automating combat when hostile mobs approach.
        if (!client.level.getEntitiesOfClass(Monster.class,
                player.getBoundingBox().inflate(6.0)).isEmpty()) {
            AutoWorkerCombat.tick(client, player);
            stopMining(client);
            return;
        }

        if (scanCooldown-- <= 0 || activeTarget == null
                || client.level.getBlockState(activeTarget).isAir()) {
            scanCooldown = 10;
            activeTarget = findNearestTarget(client, player);
        }

        if (activeTarget == null) {
            stop(client);
            return;
        }

        BlockState state = client.level.getBlockState(activeTarget);
        if (state.isAir()) {
            stop(client);
            return;
        }

        double distance = player.distanceToSqr(
                activeTarget.getX() + 0.5,
                activeTarget.getY() + 0.5,
                activeTarget.getZ() + 0.5
        );
        // This first version only mines blocks already within normal reach.
        // It does not attempt to walk/pathfind across the whole selection.
        if (distance > 25.0) {
            // Walk toward the selected block instead of abandoning targets outside reach.
            // This is direct steering, not a full A* pathfinder.
            player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
                    new Vec3(activeTarget.getX() + 0.5, activeTarget.getY() + 0.5, activeTarget.getZ() + 0.5));
            client.options.keyUp.setDown(true);
            client.options.keyJump.setDown(player.horizontalCollision && player.onGround());
            client.gameMode.stopDestroyBlock();
            startedTarget = null;
            return;
        }

        client.options.keyUp.setDown(false);
        client.options.keyJump.setDown(false);
        chooseTool(player, state);
        if (!activeTarget.equals(startedTarget)) {
            client.gameMode.stopDestroyBlock();
            client.gameMode.startDestroyBlock(activeTarget, Direction.UP);
            startedTarget = activeTarget;
        } else {
            client.gameMode.continueDestroyBlock(activeTarget, Direction.UP);
        }
    }

    private static BlockPos findNearestTarget(Minecraft client, LocalPlayer player) {
        Identifier id = Identifier.tryParse(AutoWorkerConfig.targetBlockId);
        if (id == null) return null;

        Block targetBlock = BuiltInRegistries.BLOCK.get(id).map(reference -> reference.value()).orElse(Blocks.AIR);
        if (targetBlock == Blocks.AIR) return null;

        int px = player.blockPosition().getX();
        int py = player.blockPosition().getY();
        int pz = player.blockPosition().getZ();

        int minX = Math.max(Math.min(AutoWorkerClient.getFirstCorner().getX(),
                AutoWorkerClient.getSecondCorner().getX()), px - 16);
        int maxX = Math.min(Math.max(AutoWorkerClient.getFirstCorner().getX(),
                AutoWorkerClient.getSecondCorner().getX()), px + 16);
        int minY = Math.max(Math.min(AutoWorkerClient.getFirstCorner().getY(),
                AutoWorkerClient.getSecondCorner().getY()), py - 16);
        int maxY = Math.min(Math.max(AutoWorkerClient.getFirstCorner().getY(),
                AutoWorkerClient.getSecondCorner().getY()), py + 16);
        int minZ = Math.max(Math.min(AutoWorkerClient.getFirstCorner().getZ(),
                AutoWorkerClient.getSecondCorner().getZ()), pz - 16);
        int maxZ = Math.min(Math.max(AutoWorkerClient.getFirstCorner().getZ(),
                AutoWorkerClient.getSecondCorner().getZ()), pz + 16);

        BlockPos best = null;
        double bestDistance = Double.POSITIVE_INFINITY;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (client.level.getBlockState(pos).getBlock() != targetBlock) continue;
                    if (AutoWorkerConfig.avoidPlayers && intersectsAnotherPlayer(client, player, pos)) {
                        continue;
                    }

                    double distance = player.distanceToSqr(x + 0.5, y + 0.5, z + 0.5);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private static boolean intersectsAnotherPlayer(Minecraft client, LocalPlayer player, BlockPos target) {
        double tx = target.getX() + 0.5;
        double ty = target.getY() + 0.5;
        double tz = target.getZ() + 0.5;
        AABB corridor = new AABB(
                Math.min(player.getX(), tx) - 0.4,
                Math.min(player.getY(), ty) - 0.4,
                Math.min(player.getZ(), tz) - 0.4,
                Math.max(player.getX(), tx) + 0.4,
                Math.max(player.getY(), ty) + 0.4,
                Math.max(player.getZ(), tz) + 0.4
        );
        return client.level.players().stream()
                .anyMatch(other -> other != player && other.getBoundingBox().intersects(corridor));
    }

    private static void chooseTool(LocalPlayer player, BlockState state) {
        Inventory inventory = player.getInventory();
        int bestSlot = -1;
        float bestScore = 1.0f;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;

            float speed = stack.getDestroySpeed(state);
            boolean correctTool = stack.isCorrectToolForDrops(state);
            float score = speed + (correctTool ? 1000.0f : 0.0f);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }

        if (bestSlot >= 9) {
            inventory.pickSlot(bestSlot);
        } else if (bestSlot >= 0) {
            inventory.setSelectedSlot(bestSlot);
        }
    }

    private static void manageFood(Minecraft client, LocalPlayer player) {
        if (player.getFoodData().getFoodLevel() >= 18) {
            if (autoEating) {
                client.options.keyUse.setDown(false);
                autoEating = false;
            }
            return;
        }

        if (player.isUsingItem()) {
            if (autoEating) client.options.keyUse.setDown(true);
            return;
        }

        Inventory inventory = player.getInventory();
        int foodSlot = -1;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && stack.get(DataComponents.FOOD) != null) {
                foodSlot = slot;
                break;
            }
        }

        if (foodSlot < 0) {
            if (autoEating) client.options.keyUse.setDown(false);
            autoEating = false;
            return;
        }

        if (foodSlot >= 9) {
            inventory.pickSlot(foodSlot);
        } else {
            inventory.setSelectedSlot(foodSlot);
        }

        client.options.keyUse.setDown(true);
        client.gameMode.useItem(player, net.minecraft.world.InteractionHand.MAIN_HAND);
        autoEating = true;
    }

    private static void stopMining(Minecraft client) {
        if (client.gameMode != null) {
            client.gameMode.stopDestroyBlock();
        }
        client.options.keyUp.setDown(false);
        client.options.keyJump.setDown(false);
        activeTarget = null;
        startedTarget = null;
        scanCooldown = 0;
    }

    private static void stop(Minecraft client) {
        stopMining(client);
        if (autoEating) {
            client.options.keyUse.setDown(false);
            autoEating = false;
        }
    }
}
