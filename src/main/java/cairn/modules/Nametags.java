package cairn.modules;

import cairn.core.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/** Forces name labels on (see EntityRendererMixin): any distance, even while the target sneaks. */
public class Nametags extends Module {
    private final Setting playersOnly = add(Setting.bool("Players only", true));
    public Nametags() { super("Nametags", "Always show player names.", Category.Render, 0); }

    public static boolean on() { Nametags n = ModuleManager.get(Nametags.class); return n != null && n.enabled; }
    public static boolean wants(Entity e) {
        Nametags n = ModuleManager.get(Nametags.class);
        return e != net.minecraft.client.MinecraftClient.getInstance().player && (!n.playersOnly.on() || e instanceof PlayerEntity);
    }
}
