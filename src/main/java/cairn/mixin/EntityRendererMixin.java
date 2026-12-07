package cairn.mixin;

import cairn.modules.Nametags;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void cairn$label(Entity e, double distSq, CallbackInfoReturnable<Boolean> cir) {
        if (Nametags.on() && Nametags.wants(e)) cir.setReturnValue(true);
    }
}
