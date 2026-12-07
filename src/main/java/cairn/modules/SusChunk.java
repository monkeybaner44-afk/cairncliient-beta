package cairn.modules;

import cairn.core.*;
import cairn.util.Esp;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.*;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.WorldChunk;
import java.util.*;

/** Scores loaded chunks for player-made content and boxes the ones that pass. Flags persist until you change world. */
public class SusChunk extends Module {
    private static final Set<Block> TELLS = Set.of(Blocks.OBSIDIAN, Blocks.GLASS, Blocks.GLASS_PANE, Blocks.TORCH,
        Blocks.HOPPER, Blocks.CRAFTING_TABLE, Blocks.FURNACE, Blocks.WHITE_BED, Blocks.OAK_SIGN, Blocks.OAK_PLANKS,
        Blocks.COBBLESTONE, Blocks.BOOKSHELF, Blocks.OBSERVER, Blocks.PISTON, Blocks.REDSTONE_WIRE, Blocks.NETHERRACK);

    private final Setting threshold = add(Setting.num("Score needed", 8, 1, 60, 1));
    private final Setting beWeight  = add(Setting.num("Container weight", 2, 0, 10, 1));
    private final Setting minY      = add(Setting.num("Min Y", -60, -64, 320, 4));
    private final Setting maxY      = add(Setting.num("Max Y", 100, -64, 320, 4));
    private final Setting announce  = add(Setting.bool("Chat coords", true));
    private final Setting walls     = add(Setting.bool("Through walls", true));

    private final Set<Long> scanned = new HashSet<>();
    private final Map<ChunkPos, Integer> flagged = new HashMap<>();

    public SusChunk() { super("SusChunk", "Boxes chunks that look player-built.", Category.Search, 0); }

    @Override public void onWorldChange() { scanned.clear(); flagged.clear(); }
    @Override public void onDisable() { scanned.clear(); flagged.clear(); }

    @Override public void onTick() {
        int r = mc.options.getClientViewDistance().getValue();
        int cx = mc.player.getChunkPos().x, cz = mc.player.getChunkPos().z, budget = 2;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            ChunkPos cp = new ChunkPos(cx + x, cz + z);
            if (scanned.contains(cp.toLong())) continue;
            WorldChunk c = mc.world.getChunkManager().getWorldChunk(cp.x, cp.z);
            if (c == null) continue;
            scanned.add(cp.toLong());
            int score = scan(c);
            if (score >= threshold.i()) {
                flagged.put(cp, score);
                if (announce.on()) info("Sus chunk at " + cp.getStartX() + ", " + cp.getStartZ() + " (score " + score + ")");
            }
            if (--budget == 0) return;
        }
    }

    private int scan(WorldChunk c) {
        int score = c.getBlockEntities().size() * beWeight.i();
        BlockPos.Mutable p = new BlockPos.Mutable();
        int y0 = Math.max(minY.i(), c.getBottomY()), y1 = Math.min(maxY.i(), c.getTopYInclusive());
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = y0; y <= y1; y++)
            if (TELLS.contains(c.getBlockState(p.set(c.getPos().getStartX() + x, y, c.getPos().getStartZ() + z)).getBlock())) score++;
        return score;
    }

    @Override public void onRender(WorldRenderContext ctx) {
        for (ChunkPos c : flagged.keySet())
            Esp.box(ctx, new Box(c.getStartX(), minY.i(), c.getStartZ(), c.getStartX() + 16, maxY.i(), c.getStartZ() + 16), 0xFFF2A33A, walls.on());
    }
}
