package cairn.core;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.nio.file.*;

/** Saves module on/off, keybinds and every setting to <minecraft>/config/cairn.json. */
public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cairn.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            JsonObject o = new JsonObject(), s = new JsonObject();
            o.addProperty("enabled", m.enabled && m.persistEnabled());
            o.addProperty("key", m.key);
            for (Setting st : m.settings) s.addProperty(st.name, st.v);
            o.add("settings", s);
            root.add(m.id(), o);
        }
        try { Files.writeString(FILE, GSON.toJson(root)); } catch (Exception e) { System.err.println("[Cairn] save failed: " + e); }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                if (!root.has(m.id())) continue;
                JsonObject o = root.getAsJsonObject(m.id());
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("settings")) {
                    JsonObject s = o.getAsJsonObject("settings");
                    for (Setting st : m.settings)
                        if (s.has(st.name)) st.v = Math.max(st.min, Math.min(st.max, s.get(st.name).getAsDouble()));
                }
                if (m.persistEnabled() && o.has("enabled") && o.get("enabled").getAsBoolean()) { m.enabled = true; m.onEnable(); }
            }
        } catch (Exception e) { System.err.println("[Cairn] load failed: " + e); }
    }
}
