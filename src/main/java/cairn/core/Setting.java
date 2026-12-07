package cairn.core;

/** One class for toggles and numbers (toggle = 0/1) so the GUI stays tiny. */
public final class Setting {
    public final String name; public final boolean bool; public final double min, max, step; public double v;
    private Setting(String n, boolean b, double v, double min, double max, double step) {
        this.name = n; this.bool = b; this.v = v; this.min = min; this.max = max; this.step = step;
    }
    public static Setting bool(String n, boolean d) { return new Setting(n, true, d ? 1 : 0, 0, 1, 1); }
    public static Setting num(String n, double d, double min, double max, double step) { return new Setting(n, false, d, min, max, step); }
    public boolean on() { return v != 0; }
    public int i() { return (int) v; }
    public void bump(int dir) {
        if (bool) { v = on() ? 0 : 1; return; }
        v = Math.max(min, Math.min(max, Math.round((v + dir * step) / step) * step));
    }
    public String shown() { return bool ? (on() ? "on" : "off") : (step >= 1 ? String.valueOf(i()) : String.format("%.1f", v)); }
}
