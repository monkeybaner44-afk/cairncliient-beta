package cairn.modules;

import cairn.core.*;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

/** Look around your character without turning it (handy for watching your back while elytra/boat travelling). */
public class FreeLook extends Module {
    public static float yaw, pitch;
    public FreeLook() { super("FreeLook", "Orbit the camera around you without turning.", Category.Camera, GLFW.GLFW_KEY_F8); }
    public static boolean on() { FreeLook f = ModuleManager.get(FreeLook.class); return f != null && f.enabled; }

    @Override public void onEnable() {
        if (mc.player == null) { enabled = false; return; }
        yaw = mc.player.getYaw(); pitch = mc.player.getPitch();
        if (Freecam.on()) ModuleManager.get(Freecam.class).toggle();
    }
    @Override public void onDisableOnWorld() { enabled = false; }
    @Override public boolean persistEnabled() { return false; }

    public static void rotate(double dx, double dy) {
        yaw += (float) dx * 0.15f; pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }
}
