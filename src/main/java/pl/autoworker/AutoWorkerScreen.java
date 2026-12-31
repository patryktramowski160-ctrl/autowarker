package pl.autoworker;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class AutoWorkerScreen extends Screen {
    private TextFieldWidget blockIdField;

    public AutoWorkerScreen() {
        super(Text.literal("AutoWorker"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        blockIdField = new TextFieldWidget(
                this.textRenderer,
                centerX - 100,
                this.height / 2 - 45,
                200,
                20,
                Text.literal("Block ID")
        );
        blockIdField.setMaxLength(128);
        blockIdField.setText(AutoWorkerConfig.targetBlockId);
        this.addDrawableChild(blockIdField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save block"),
                button -> {
                    String value = blockIdField.getText().trim();
                    if (!value.isEmpty() && value.contains(":")) {
                        AutoWorkerConfig.targetBlockId = value;
                    }
                }
        ).dimensions(centerX - 100, this.height / 2 - 15, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(miningButtonText()),
                button -> {
                    AutoWorkerConfig.miningEnabled = !AutoWorkerConfig.miningEnabled;
                    button.setMessage(Text.literal(miningButtonText()));
                }
        ).dimensions(centerX - 100, this.height / 2 + 15, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(avoidPlayersButtonText()),
                button -> {
                    AutoWorkerConfig.avoidPlayers = !AutoWorkerConfig.avoidPlayers;
                    button.setMessage(Text.literal(avoidPlayersButtonText()));
                }
        ).dimensions(centerX - 100, this.height / 2 + 45, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Close"),
                button -> this.close()
        ).dimensions(centerX - 100, this.height / 2 + 80, 200, 20).build());
    }

    private static String miningButtonText() {
        return "Mining: " + (AutoWorkerConfig.miningEnabled ? "ON" : "OFF");
    }

    private static String avoidPlayersButtonText() {
        return "Avoid player hitboxes: " + (AutoWorkerConfig.avoidPlayers ? "ON" : "OFF");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title,
                this.width / 2, 22, 0xFFFFFF);

        String first = AutoWorkerClient.getFirstCorner() == null
                ? "First corner: not selected"
                : "First corner: " + AutoWorkerClient.getFirstCorner().toShortString();
        String second = AutoWorkerClient.getSecondCorner() == null
                ? "Second corner: not selected"
                : "Second corner: " + AutoWorkerClient.getSecondCorner().toShortString();

        context.drawCenteredTextWithShadow(this.textRenderer, first,
                this.width / 2, this.height / 2 - 75, 0xDDDDDD);
        context.drawCenteredTextWithShadow(this.textRenderer, second,
                this.width / 2, this.height / 2 - 62, 0xDDDDDD);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
