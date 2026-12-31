package pl.autoworker;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AutoWorkerConfig {
    private static final String FILE_NAME = "autoworker.properties";

    private AutoWorkerConfig() {}

    public static String targetBlockId = "minecraft:stone";
    public static boolean miningEnabled = false;
    public static boolean avoidPlayers = false;

    public static void load() {
        Path file = configPath();
        if (!Files.isRegularFile(file)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
            String block = properties.getProperty("targetBlockId", targetBlockId).trim();
            if (block.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) targetBlockId = block;
            miningEnabled = Boolean.parseBoolean(properties.getProperty("miningEnabled", "false"));
            avoidPlayers = Boolean.parseBoolean(properties.getProperty("avoidPlayers", "false"));
        } catch (IOException ignored) {
            // Keep safe defaults if the config cannot be read.
        }
    }

    public static void save() {
        Path file = configPath();
        Properties properties = new Properties();
        properties.setProperty("targetBlockId", targetBlockId);
        properties.setProperty("miningEnabled", Boolean.toString(miningEnabled));
        properties.setProperty("avoidPlayers", Boolean.toString(avoidPlayers));
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                properties.store(output, "AutoWorker settings");
            }
        } catch (IOException ignored) {
            // Settings remain active for this session even if saving fails.
        }
    }

    private static Path configPath() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve(FILE_NAME);
    }
}
