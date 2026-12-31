package pl.autoworker;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AutoWorkerScreen extends Screen {
    private EditBox blockIdField;

    public AutoWorkerScreen() {
        super(Component.literal("AutoWorker"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        blockIdField = new EditBox(this.font, centerX - 100, this.height / 2 - 48,
                200, 20, Component.literal("Block ID"));
        blockIdField.setMaxLength(128);
        blockIdField.setValue(AutoWorkerConfig.targetBlockId);
        this.addRenderableWidget(blockIdField);

        this.addRenderableWidget(Button.builder(Component.literal("Zapisz blok"),
                button -> {
                    String value = blockIdField.getValue().trim();
                    if (value.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
                        AutoWorkerConfig.targetBlockId = value;
                        AutoWorkerConfig.save();
                    }
                }).bounds(centerX - 100, this.height / 2 - 20, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal(miningButtonText()),
                button -> {
                    AutoWorkerConfig.miningEnabled = !AutoWorkerConfig.miningEnabled;
                    AutoWorkerConfig.save();
                    button.setMessage(Component.literal(miningButtonText()));
                }).bounds(centerX - 100, this.height / 2 + 8, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal(avoidPlayersButtonText()),
                button -> {
                    AutoWorkerConfig.avoidPlayers = !AutoWorkerConfig.avoidPlayers;
                    AutoWorkerConfig.save();
                    button.setMessage(Component.literal(avoidPlayersButtonText()));
                }).bounds(centerX - 100, this.height / 2 + 36, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Zamknij"),
                button -> this.onClose())
                .bounds(centerX - 100, this.height / 2 + 66, 200, 20).build());
    }

    private static String miningButtonText() {
        return "Kopanie: " + (AutoWorkerConfig.miningEnabled ? "WŁ." : "WYŁ.");
    }

    private static String avoidPlayersButtonText() {
        return "Omijaj graczy: " + (AutoWorkerConfig.avoidPlayers ? "WŁ." : "WYŁ.");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);

        graphics.drawCenteredString(this.font, this.title, this.width / 2, 22, 0xFFFFFF);
        String first = AutoWorkerClient.getFirstCorner() == null
                ? "Pierwszy róg: nie wybrano"
                : "Pierwszy róg: " + AutoWorkerClient.getFirstCorner().toShortString();
        String second = AutoWorkerClient.getSecondCorner() == null
                ? "Drugi róg: nie wybrano"
                : "Drugi róg: " + AutoWorkerClient.getSecondCorner().toShortString();

        graphics.drawCenteredString(this.font, first, this.width / 2,
                this.height / 2 - 76, 0xDDDDDD);
        graphics.drawCenteredString(this.font, second, this.width / 2,
                this.height / 2 - 64, 0xDDDDDD);
        graphics.drawCenteredString(this.font,
                "Zaznacz rogi drewnianą siekierą (lewy i prawy przycisk).",
                this.width / 2, this.height - 30, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
