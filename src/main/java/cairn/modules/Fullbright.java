package cairn.modules;

import cairn.core.*;
import net.minecraft.entity.effect.*;

/** Client-side night vision: caves, nether and end become fully lit. */
public class Fullbright extends Module {
    public Fullbright() { super("Fullbright", "Full brightness everywhere.", Category.Render, 0); }

    @Override public void onTick() {
        if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION))
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1 << 22, 0, false, false, false));
    }
    @Override public void onDisable() { if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION); }
}
