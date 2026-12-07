package cairn.gui;

import cairn.core.*;
import cairn.Cairn;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.*;

/** Draggable category panels. Left-click a module to toggle, right-click to open its settings.
 *  Settings: left-click = toggle / increase, right-click = decrease. */
public class ClickGui extends Screen {
    // Palette: deep teal, bone, amber, sea-glass
    static final int BG = 0xF00E1F24, PANEL = 0xFF16303A, HOVER = 0xFF1F4350, AMBER = 0xFFF2A33A, BONE = 0xFFE9E2D0, TEAL = 0xFF78D2BE, DIM = 0xFF7F989E, STONE = 0xFFCFC6AE;
    static final int W = 124, HEAD = 22, ROW = 16, SROW = 13;
    private static final Map<Category, int[]> POS = new EnumMap<>(Category.class);
    private static final Set<Module> OPEN = new HashSet<>();
    private Category dragging;
    private Module listening;   // module waiting for a key press

    private record Row(int x, int y, int w, int h, Category cat, Module mod, Setting set) {
        boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    public ClickGui() { super(Text.literal("Cairn")); }
    @Override public boolean shouldPause() { return false; }

    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        for (Category c : Category.values()) {
            int[] p = POS.computeIfAbsent(c, k -> new int[]{16 + POS.size() * (W + 10), 48});
            int y = p[1]; out.add(new Row(p[0], y, W, HEAD, c, null, null)); y += HEAD;
            for (Module m : ModuleManager.all()) {
                if (m.category != c) continue;
                out.add(new Row(p[0], y, W, ROW, c, m, null)); y += ROW;
                if (OPEN.contains(m)) for (Setting s : m.settings) { out.add(new Row(p[0], y, W, SROW, c, m, s)); y += SROW; }
            }
        }
        return out;
    }

    @Override public void render(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x88060E11);
        logo(g, 14, 8, 1);
        g.drawText(textRenderer, "Cairn", 44, 12, BONE, true);
        g.drawText(textRenderer, "Click: toggle  ·  Right-click: settings  ·  Middle-click: bind key", 44, 24, DIM, false);
        Module hovered = null;
        for (Row r : rows()) {
            if (r.mod == null) {
                g.fill(r.x, r.y, r.x + r.w, r.y + r.h, BG);
                g.fill(r.x, r.y + r.h - 2, r.x + r.w, r.y + r.h, AMBER);
                g.drawText(textRenderer, r.cat.name(), r.x + 8, r.y + 7, BONE, false);
            } else if (r.set == null) {
                boolean on = r.mod.enabled;
                g.fill(r.x, r.y, r.x + r.w, r.y + r.h, r.hit(mx, my) ? HOVER : PANEL);
                if (on) g.fill(r.x, r.y, r.x + 2, r.y + r.h, TEAL);
                g.drawText(textRenderer, r.mod.name, r.x + 8, r.y + 4, on ? TEAL : BONE, false);
                if (!r.mod.settings.isEmpty()) g.drawText(textRenderer, OPEN.contains(r.mod) ? "-" : "+", r.x + r.w - 10, r.y + 4, DIM, false);
                String bt = r.mod == listening ? "press key" : (r.mod.key > 0 ? "[" + r.mod.keyName() + "]" : "");
                if (!bt.isEmpty()) g.drawText(textRenderer, bt, r.x + r.w - 16 - textRenderer.getWidth(bt), r.y + 4, r.mod == listening ? AMBER : DIM, false);
                if (r.hit(mx, my)) hovered = r.mod;
            } else {
                g.fill(r.x, r.y, r.x + r.w, r.y + r.h, 0xFF10262E);
                g.drawText(textRenderer, r.set.name, r.x + 12, r.y + 3, STONE, false);
                String v = r.set.shown();
                g.drawText(textRenderer, v, r.x + r.w - 6 - textRenderer.getWidth(v), r.y + 3, r.set.bool && r.set.on() ? TEAL : AMBER, false);
            }
        }
        if (hovered != null) g.drawTooltip(textRenderer, Text.literal(hovered.desc), mx, my);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y(); int b = click.button();
        listening = null;
        for (Row r : rows()) {
            if (!r.hit(mx, my)) continue;
            if (r.mod == null) { if (b == 0) dragging = r.cat; return true; }
            if (r.set != null) { r.set.bump(b == 1 ? -1 : 1); return true; }
            if (b == 2) { listening = r.mod; return true; }
            if (b == 0) r.mod.toggle();
            else if (b == 1 && !r.mod.settings.isEmpty()) { if (!OPEN.remove(r.mod)) OPEN.add(r.mod); }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }
    @Override public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging != null) { int[] p = POS.get(dragging); p[0] += (int) dx; p[1] += (int) dy; return true; }
        return super.mouseDragged(click, dx, dy);
    }
    @Override public boolean keyPressed(KeyInput input) {
        int k = input.key();
        if (listening != null) {
            if (k == GLFW.GLFW_KEY_BACKSPACE || k == GLFW.GLFW_KEY_DELETE) listening.setKey(0);
            else if (k != GLFW.GLFW_KEY_ESCAPE) listening.setKey(k);
            listening = null; return true;       // Esc just cancels
        }
        if (k == Cairn.guiKey()) { close(); return true; }   // same key that opened it (Right Shift)
        return super.keyPressed(input);
    }
    @Override public void removed() { Config.save(); super.removed(); }
    @Override public boolean mouseReleased(Click click) { dragging = null; return super.mouseReleased(click); }

    /** The cairn mark, drawn from rectangles so it needs no texture. */
    public static void logo(DrawContext g, int x, int y, int s) {
        g.fill(x + 2 * s, y + 20 * s, x + 24 * s, y + 25 * s, STONE);
        g.fill(x + 5 * s, y + 15 * s, x + 21 * s, y + 20 * s, BONE);
        g.fill(x + 8 * s, y + 10 * s, x + 18 * s, y + 15 * s, STONE);
        g.fill(x + 11 * s, y + 4 * s, x + 15 * s, y + 10 * s, AMBER);
    }
}
