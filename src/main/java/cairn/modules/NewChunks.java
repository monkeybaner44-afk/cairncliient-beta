package cairn.modules;

import cairn.core.*;
import cairn.util.Esp;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.*;
import java.util.*;

/**
 * Fluid-flow heuristic: terrain that has never been ticked still has all its liquid sitting still,
 * while chunks that have been loaded before show flowing (non-source) liquid.
 * A chunk with liquid and zero flowing liquid is marked NEW. Chunks with no liquid can't be judged.
 */
public class NewChunks extends Module {
    private final Setting range = add(Setting.num("Draw range (chunks)", 16, 2, 64, 2));
    private final Setting walls = add(Setting.bool("Through walls", true));

    private final Set<Long> scanned = new HashSet<>();
    private final Set<ChunkPos> fresh = new HashSet<>();

    public NewChunks() { super("NewChunks", "Marks freshly generated chunks (liquid heuristic).", Category.Search, 0); }
    @Override public void onWorldChange() { scanned.clear(); fresh.clear(); }
    @Override public void onDisable() { scanned.clear(); fresh.clear(); }

    @Override public void onTick() {
        int r = mc.options.getClientViewDistance().getValue();
        int cx = mc.player.getChunkPos().x, cz = mc.player.getChunkPos().z, budget = 4;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            ChunkPos cp = new ChunkPos(cx + x, cz + z);
            if (scanned.contains(cp.toLong())) continue;
            WorldChunk c = mc.world.getChunkManager().getWorldChunk(cp.x, cp.z);
            if (c == null) continue;
            scanned.add(cp.toLong());
            if (isFresh(c)) fresh.add(cp);
            if (--budget == 0) return;
        }
    }

    private boolean isFresh(WorldChunk c) {
        int fluids = 0;
        for (ChunkSection s : c.getSectionArray()) {
            if (s == null || s.isEmpty() || !s.hasAny(st -> !st.getFluidState().isEmpty())) continue;
            for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                FluidState fs = s.getBlockState(x, y, z).getFluidState();
                if (fs.isEmpty()) continue;
                fluids++;
                if (!fs.isStill()) return false;
            }
        }
        return fluids > 0;
    }

    @Override public void onRender(WorldRenderContext ctx) {
        if (mc.player == null) return;
        double y = mc.player.getY(); int cx = mc.player.getChunkPos().x, cz = mc.player.getChunkPos().z, r = range.i();
        for (ChunkPos c : fresh) {
            if (Math.abs(c.x - cx) > r || Math.abs(c.z - cz) > r) continue;
            Esp.box(ctx, new Box(c.getStartX(), y, c.getStartZ(), c.getStartX() + 16, y + 0.05, c.getStartZ() + 16), 0xFFE05A5A, walls.on());
        }
    }
}
