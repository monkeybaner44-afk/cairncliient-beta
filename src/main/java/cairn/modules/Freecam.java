package cairn.modules;

import cairn.core.*;
import net.minecraft.util.math.*;
import org.lwjgl.glfw.GLFW;

/** Detached camera. Your body stays put and ignores input while this is on. */
public class Freecam extends Module {
    public static Vec3d pos = Vec3d.ZERO; public static float yaw, pitch;
    private final Setting speed = add(Setting.num("Speed", 1.0, 0.1, 5, 0.1));
    private long last;

    public Freecam() { super("Freecam", "Fly a camera away from your body.", Category.Camera, GLFW.GLFW_KEY_F7); }
    public static boolean on() { Freecam f = ModuleManager.get(Freecam.class); return f != null && f.enabled; }

    @Override public void onEnable() {
        if (mc.player == null) { enabled = false; return; }
        pos = mc.player.getEyePos(); yaw = mc.player.getYaw(); pitch = mc.player.getPitch(); last = System.nanoTime();
        if (FreeLook.on()) ModuleManager.get(FreeLook.class).toggle();
    }
    @Override public void onDisableOnWorld() { enabled = false; }
    @Override public boolean persistEnabled() { return false; }

    public static void rotate(double dx, double dy) {
        yaw += (float) dx * 0.15f; pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    /** Called once per rendered frame from the camera mixin, so movement is smooth rather than 20 tps. */
    public void frameStep() {
        long now = System.nanoTime(); double dt = Math.min(0.1, (now - last) / 1e9); last = now;
        double f = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        double s = (mc.options.rightKey.isPressed() ? 1 : 0) - (mc.options.leftKey.isPressed() ? 1 : 0);
        double u = (mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0);
        double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
        Vec3d fwd = new Vec3d(-Math.sin(yr) * Math.cos(pr), -Math.sin(pr), Math.cos(yr) * Math.cos(pr));
        Vec3d right = new Vec3d(-Math.cos(yr), 0, -Math.sin(yr));
        Vec3d move = fwd.multiply(f).add(right.multiply(-s)).add(0, u, 0);
        if (move.lengthSquared() > 0) pos = pos.add(move.normalize().multiply(speed.v * 20 * dt));
    }
}
