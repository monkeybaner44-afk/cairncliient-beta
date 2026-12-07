package cairn.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import java.util.OptionalDouble;

/**
 * All world-space drawing lives here. If Minecraft's render API shifts, this is the only file to fix.
 * "Through walls" = the vanilla line pipeline with the depth test switched off.
 * If the pipeline block below won't compile on your exact build, delete it and make layer() return RenderLayer.getLines().
 */
public final class Esp {
    // ---- through-walls layer (depth test disabled) ----
    private static final RenderPipeline PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withLocation(Identifier.of("cairn", "pipeline/esp_lines"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .build());
    private static final RenderLayer WALLS = RenderLayer.of("cairn_esp_walls", 1536, false, false, PIPELINE,
        RenderLayer.MultiPhaseParameters.builder().lineWidth(new RenderPhase.LineWidth(OptionalDouble.empty())).build(false));
    // ---------------------------------------------------

    private static RenderLayer layer(boolean walls) { return walls ? WALLS : RenderLayer.getLines(); }

    public static void box(WorldRenderContext ctx, Box b, int argb, boolean throughWalls) {
        MatrixStack m = ctx.matrices();
        VertexConsumerProvider vcp = ctx.consumers();
        if (m == null || vcp == null) return;
        Vec3d cam = ctx.gameRenderer().getCamera().getPos();   // may be getCameraPos() on 1.21.11
        RenderLayer l = layer(throughWalls);
        m.push();
        m.translate(-cam.x, -cam.y, -cam.z);
        VertexRendering.drawBox(m, vcp.getBuffer(l), b,
            (argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
        m.pop();
        if (vcp instanceof VertexConsumerProvider.Immediate im) im.draw(l);   // flush now; LAST fires after the normal flush
    }
}
