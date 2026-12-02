package net.xivenestriealsilver.call_of_gaia.attachment;

public enum DefensiveStance {
    PHYSICAL,
    MAGIC;

    public DefensiveStance next() {
        DefensiveStance[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
