package cairn;

import cairn.core.*;
import cairn.gui.ClickGui;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Cairn implements ClientModInitializer {
    public static final KeyBinding.Category KEYS = KeyBinding.Category.create(Identifier.of("cairn", "keys"));
    private static KeyBinding openGui;

    /** The key that opens (and closes) the menu. Defaults to Right Shift; rebind it in Controls. */
    public static int guiKey() { return KeyBindingHelper.getBoundKeyOf(openGui).getCode(); }

    @Override public void onInitializeClient() {
        ModuleManager.init();
        Config.load();   // restores keys, settings, on/off
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.cairn.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KEYS));
        // every module gets a bind slot (unbound = -1) so it can be set from the GUI at any time
        for (Module m : ModuleManager.all())
            m.bind = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.cairn." + m.id(), InputUtil.Type.KEYSYM, m.key <= 0 ? -1 : m.key, KEYS));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGui.wasPressed()) mc.setScreen(new ClickGui());
            ModuleManager.tick(mc);
        });
        ClientPlayConnectionEvents.JOIN.register((h, s, mc) -> ModuleManager.worldChange());
        WorldRenderEvents.LAST.register(ModuleManager::render);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Config.save());
    }
}
