package cairn.mixin;

import cairn.modules.Freecam;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
    /** Freecam: WASD moves the camera, not the player. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void cairn$zero(CallbackInfo ci) {
        if (Freecam.on()) { this.playerInput = PlayerInput.DEFAULT; this.movementVector = Vec2f.ZERO; }
    }
}
