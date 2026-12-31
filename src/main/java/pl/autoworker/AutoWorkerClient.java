package pl.autoworker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AutoWorkerClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;
    private static BlockPos firstCorner;
    private static BlockPos secondCorner;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(
                Identifier.of("autoworker", "general")
        );
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoworker.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new AutoWorkerScreen());
            }
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (!world.isClient()
                    || player != MinecraftClient.getInstance().player
                    || !player.getStackInHand(hand).isOf(Items.WOODEN_AXE)) {
                return ActionResult.PASS;
            }
            firstCorner = pos.toImmutable();
            return ActionResult.FAIL;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClient()
                    || player != MinecraftClient.getInstance().player
                    || !player.getStackInHand(hand).isOf(Items.WOODEN_AXE)) {
                return ActionResult.PASS;
            }
            secondCorner = hitResult.getBlockPos().toImmutable();
            return ActionResult.FAIL;
        });
    }

    public static BlockPos getFirstCorner() {
        return firstCorner;
    }

    public static BlockPos getSecondCorner() {
        return secondCorner;
    }
}
