package cairn.modules;

import cairn.core.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;

/** Appends your position to cairn-trail.csv so you can rebuild a route later. */
public class TrailLog extends Module {
    private final Setting seconds = add(Setting.num("Every (sec)", 10, 1, 120, 1));
    private int timer;
    public TrailLog() { super("TrailLog", "Saves your position to cairn-trail.csv.", Category.Utility, 0); }

    @Override public void onTick() {
        if (++timer < seconds.i() * 20) return;
        timer = 0;
        String row = "%s,%s,%d,%d,%d%n".formatted(Instant.now(), mc.world.getRegistryKey().getValue(),
            mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
        try { Files.writeString(Path.of("cairn-trail.csv"), row, StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
        catch (IOException e) { info("Can't write cairn-trail.csv: " + e.getMessage()); toggle(); }
    }
}
