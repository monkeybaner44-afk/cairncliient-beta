package cairn.modules;

import cairn.core.*;
import cairn.util.Esp;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.entity.*;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.WorldChunk;
import java.util.*;

/** Storage ESP that stays quiet for lone chests and lights up dense stashes / dupe-storage walls. */
public class StashScan extends Module {
    private final Setting minContainers = add(Setting.num("Min per chunk", 8, 1, 100, 1));
    private final Setting shulkerWeight = add(Setting.num("Shulker weight", 2, 1, 10, 1));
    private final Setting interval      = add(Setting.num("Scan every (ticks)", 10, 2, 100, 2));
    private final Setting walls         = add(Setting.bool("Through walls", true));

    private final List<BlockPos> shown = new ArrayList<>();
    private int timer;

    public StashScan() { super("StashScan", "Storage ESP that only shows dense stashes.", Category.Search, 0); }
    @Override public void onWorldChange() { shown.clear(); }
    @Override public void onDisable() { shown.clear(); }

    @Override public void onTick() {
        if (++timer < interval.i()) return;
        timer = 0;
        shown.clear();
        int r = mc.options.getClientViewDistance().getValue();
        int cx = mc.player.getChunkPos().x, cz = mc.player.getChunkPos().z;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            WorldChunk c = mc.world.getChunkManager().getWorldChunk(cx + x, cz + z);
            if (c == null) continue;
            int count = 0; List<BlockPos> here = new ArrayList<>();
            for (BlockEntity be : c.getBlockEntities().values()) {
                if (be instanceof ShulkerBoxBlockEntity) { count += shulkerWeight.i(); here.add(be.getPos()); }
                else if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof EnderChestBlockEntity
                      || be instanceof HopperBlockEntity || be instanceof DispenserBlockEntity) { count++; here.add(be.getPos()); }
            }
            if (count >= minContainers.i()) shown.addAll(here);
        }
    }

    @Override public void onRender(WorldRenderContext ctx) { for (BlockPos p : shown) Esp.box(ctx, new Box(p), 0xFF78D2BE, walls.on()); }
}
