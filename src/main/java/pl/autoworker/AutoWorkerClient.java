package pl.autoworker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class AutoWorkerClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;
    private static BlockPos firstCorner;
    private static BlockPos secondCorner;
    private static boolean wasLeftDown;
    private static boolean wasRightDown;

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

            if (client.player != null && client.level != null && client.screen == null) {
                long window = client.getWindow().getWindow();
                boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT)
                        == GLFW.GLFW_PRESS;
                boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT)
                        == GLFW.GLFW_PRESS;
                boolean hasAxe = client.player.getMainHandItem().is(Items.WOODEN_AXE);

                if (hasAxe && client.hitResult instanceof BlockHitResult hit
                        && hit.getType() == HitResult.Type.BLOCK) {
                    BlockPos pos = hit.getBlockPos().immutable();
                    if (leftDown && !wasLeftDown) firstCorner = pos;
                    if (rightDown && !wasRightDown) secondCorner = pos;
                }
                wasLeftDown = leftDown;
                wasRightDown = rightDown;
            } else {
                wasLeftDown = false;
                wasRightDown = false;
            }
            AutoWorkerMiner.tick(client);
        });
    }

    public static BlockPos getFirstCorner() { return firstCorner; }
    public static BlockPos getSecondCorner() { return secondCorner; }
    public static boolean hasSelection() { return firstCorner != null && secondCorner != null; }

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
