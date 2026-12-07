package cairn.mixin;

import cairn.modules.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    /** Mouse movement goes to the camera instead of your character. */
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void cairn$look(double dx, double dy, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) return;
        if (Freecam.on()) { Freecam.rotate(dx, dy); ci.cancel(); }
        else if (FreeLook.on()) { FreeLook.rotate(dx, dy); ci.cancel(); }
    }
}
