package pl.autoworker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.lwjgl.glfw.GLFW;

public class AutoWorkerClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;
    private static BlockPos firstCorner;
    private static BlockPos secondCorner;

    @Override
    public void onInitializeClient() {
        AutoWorkerConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("autoworker", "general")
        );
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autoworker.open",
                com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.setScreen(new AutoWorkerScreen());
            }
            AutoWorkerMiner.tick(client);
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            Minecraft client = Minecraft.getInstance();
            if (world.isClientSide()
                    && player == client.player
                    && player.getItemInHand(hand).is(Items.WOODEN_AXE)) {
                firstCorner = new BlockPos(pos.getX(), pos.getY(), pos.getZ());
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            Minecraft client = Minecraft.getInstance();
            if (world.isClientSide()
                    && player == client.player
                    && player.getItemInHand(hand).is(Items.WOODEN_AXE)) {
                BlockPos pos = hitResult.getBlockPos();
                secondCorner = new BlockPos(pos.getX(), pos.getY(), pos.getZ());
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }

    public static BlockPos getFirstCorner() {
        return firstCorner;
    }

    public static BlockPos getSecondCorner() {
        return secondCorner;
    }

    public static boolean hasSelection() {
        return firstCorner != null && secondCorner != null;
    }

    public static boolean isInsideSelection(BlockPos pos) {
        if (!hasSelection()) return false;
        return pos.getX() >= Math.min(firstCorner.getX(), secondCorner.getX())
                && pos.getX() <= Math.max(firstCorner.getX(), secondCorner.getX())
                && pos.getY() >= Math.min(firstCorner.getY(), secondCorner.getY())
                && pos.getY() <= Math.max(firstCorner.getY(), secondCorner.getY())
                && pos.getZ() >= Math.min(firstCorner.getZ(), secondCorner.getZ())
                && pos.getZ() <= Math.max(firstCorner.getZ(), secondCorner.getZ());
    }
}
