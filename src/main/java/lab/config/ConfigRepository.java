package lab.config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigRepository {
    private static final Path CONFIG_PATH = Path.of("game.cfg");

    public void save(GameConfig config) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CONFIG_PATH.toFile()))) {
            writer.write("levelFile=" + config.getLevelFile());
            writer.newLine();
            writer.write("ratSpeed=" + config.getRatSpeed());
            writer.newLine();
            writer.write("catSpeed=" + config.getCatSpeed());
            writer.newLine();
            writer.write("lives=" + config.getLives());
            writer.newLine();
        }
    }

    // Načítanie herného nastavenia
    public GameConfig loadOrDefault() {
        GameConfig config = new GameConfig();
        if (!Files.exists(CONFIG_PATH)) {
            return config;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(CONFIG_PATH.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length != 2) {
                    continue;
                }
                String key = parts[0].trim();
                String value = parts[1].trim();
                switch (key) {
                    case "levelFile" -> config.setLevelFile(value);
                    case "ratSpeed" -> config.setRatSpeed(Double.parseDouble(value));
                    case "catSpeed" -> config.setCatSpeed(Double.parseDouble(value));
                    case "lives" -> config.setLives(Integer.parseInt(value));
                    default -> {
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Config fallback to defaults: " + e.getMessage());
        }
        return config;
    }
}
