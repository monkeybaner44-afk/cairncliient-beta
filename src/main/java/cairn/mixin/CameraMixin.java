package cairn.mixin;

import cairn.core.ModuleManager;
import cairn.modules.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Unique private float cairn$oy, cairn$op, cairn$opy, cairn$opp; @Unique private boolean cairn$swapped;

    /** Third person while freecam/freelook so your own model is visible. */
    @ModifyVariable(method = "update", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean cairn$thirdPerson(boolean tp) { return tp || Freecam.on() || FreeLook.on(); }

    /** FreeLook: briefly show the camera code a different player rotation, then put it back. */
    @Inject(method = "update", at = @At("HEAD"))
    private void cairn$pre(BlockView area, Entity e, boolean tp, boolean inv, float td, CallbackInfo ci) {
        cairn$swapped = false;
        if (FreeLook.on() && e == MinecraftClient.getInstance().player) {
            cairn$oy = e.getYaw(); cairn$op = e.getPitch(); cairn$opy = e.prevYaw; cairn$opp = e.prevPitch;
            e.setYaw(FreeLook.yaw); e.setPitch(FreeLook.pitch); e.prevYaw = FreeLook.yaw; e.prevPitch = FreeLook.pitch;
            cairn$swapped = true;
        }
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void cairn$post(BlockView area, Entity e, boolean tp, boolean inv, float td, CallbackInfo ci) {
        if (cairn$swapped) { e.setYaw(cairn$oy); e.setPitch(cairn$op); e.prevYaw = cairn$opy; e.prevPitch = cairn$opp; cairn$swapped = false; }
        if (Freecam.on()) {
            ModuleManager.get(Freecam.class).frameStep();
            setRotation(Freecam.yaw, Freecam.pitch);
            setPos(Freecam.pos.x, Freecam.pos.y, Freecam.pos.z);
        }
    }
}
