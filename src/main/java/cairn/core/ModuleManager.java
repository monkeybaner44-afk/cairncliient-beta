package cairn.core;

import cairn.modules.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import java.util.*;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    public static void init() { add(new SusChunk()); add(new StashScan()); add(new NewChunks()); add(new Fullbright()); add(new Nametags());
        add(new Freecam()); add(new FreeLook()); add(new TrailLog()); }
    private static void add(Module m) { MODULES.add(m); }
    public static List<Module> all() { return MODULES; }
    @SuppressWarnings("unchecked") public static <T extends Module> T get(Class<T> c) { for (Module m : MODULES) if (m.getClass() == c) return (T) m; return null; }

    public static void tick(MinecraftClient mc) {
        for (Module m : MODULES) if (m.bind != null) while (m.bind.wasPressed()) if (mc.player != null) m.toggle();
        if (mc.player == null || mc.world == null) return;
        for (Module m : MODULES) if (m.enabled) m.onTick();
    }
    public static void render(WorldRenderContext ctx) { for (Module m : MODULES) if (m.enabled) m.onRender(ctx); }
    public static void worldChange() { for (Module m : MODULES) { if (m.enabled) m.onDisableOnWorld(); m.onWorldChange(); } }
}
