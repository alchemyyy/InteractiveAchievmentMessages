package none.alchemy.interactiveachievmentmessages.config;

import none.alchemy.interactiveachievmentmessages.InteractiveAchievmentMessages;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class InteractiveAchievmentConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String DESCRIPTION = "When enabled, advancements that would normally only show a toast are also shown in the player's local chat so the message can be clicked.";
    private static final Path CONFIG_PATH = Path.of("config", InteractiveAchievmentMessages.MOD_ID + ".json");

    private static boolean loaded;
    private static boolean showAllInLocalChat = true;

    private InteractiveAchievmentConfig() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }

        try {
            if (!Files.exists(CONFIG_PATH)) {
                saveDefaults();
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                showAllInLocalChat = readBoolean(root, "showAllInLocalChat", true);
            }
            loaded = true;
        } catch (RuntimeException | IOException exception) {
            InteractiveAchievmentMessages.LOGGER.warn("Could not load {}, rewriting defaults", CONFIG_PATH, exception);
            showAllInLocalChat = true;
            try {
                saveDefaults();
            } catch (IOException saveException) {
                InteractiveAchievmentMessages.LOGGER.warn("Could not write default config {}", CONFIG_PATH, saveException);
            }
            loaded = true;
        }
    }

    public static boolean showAllInLocalChat() {
        load();
        return showAllInLocalChat;
    }

    private static boolean readBoolean(JsonObject root, String key, boolean fallback) {
        JsonElement element = root.get(key);
        if (element == null || element.isJsonNull()) {
            return fallback;
        }
        if (element.isJsonPrimitive()) {
            return element.getAsBoolean();
        }
        if (element.isJsonObject()) {
            JsonElement nested = element.getAsJsonObject().get(key);
            return nested == null || nested.isJsonNull() ? fallback : nested.getAsBoolean();
        }
        return fallback;
    }

    private static void saveDefaults() throws IOException {
        Files.createDirectories(CONFIG_PATH.getParent());
        JsonObject root = new JsonObject();
        JsonObject showAll = new JsonObject();
        showAll.addProperty("desc:", DESCRIPTION + " default: true");
        showAll.addProperty("showAllInLocalChat", true);
        root.add("showAllInLocalChat", showAll);
        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        }
    }
}
