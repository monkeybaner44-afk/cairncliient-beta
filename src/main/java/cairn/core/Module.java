package cairn.core;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import java.util.*;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    public final String name, desc; public final Category category; public final int defaultKey;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled; public KeyBinding bind;
    /** GLFW key code, 0 = unbound. Changed from the GUI (middle-click a module) and saved to config. */
    public int key;

    protected Module(String name, String desc, Category c, int defaultKey) {
        this.name = name; this.desc = desc; this.category = c; this.defaultKey = defaultKey; this.key = defaultKey;
    }
    protected Setting add(Setting s) { settings.add(s); return s; }
    public String id() { return name.toLowerCase().replace(" ", ""); }
    public void toggle() { enabled = !enabled; if (enabled) onEnable(); else onDisable(); }
    public void info(String msg) { if (mc.player != null) mc.player.sendMessage(net.minecraft.text.Text.literal("§6[Cairn]§r " + msg), false); }

    public void setKey(int k) {
        key = k;
        if (bind != null) {
            bind.setBoundKey(k <= 0 ? InputUtil.UNKNOWN_KEY : InputUtil.Type.KEYSYM.createFromCode(k));
            KeyBinding.updateKeysByCode();
        }
    }
    public String keyName() { return key <= 0 ? "" : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString(); }

    /** Camera modules return false: they must not come back on by themselves after a restart. */
    public boolean persistEnabled() { return true; }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public void onRender(WorldRenderContext ctx) {}
    public void onWorldChange() {}
    public void onDisableOnWorld() {}
}
