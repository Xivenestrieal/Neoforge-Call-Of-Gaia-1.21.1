package net.xivenestriealsilver.call_of_gaia.attachment;

public enum CastingType {
    NO_INCANTATION(0.0f, 1.5f, 1.2f, 0.8f), // Instant Cast, no chant
    QUICK_INCANTATION(0.75f, 1.2f, 1.1f, 1.0f),// Chant faster
    FULL_INCANTATION(1.0f, 1.0f, 1.0f, 1.0f), // Default, chant full incantation
    TWOFOLD_INCANTATION(1.5f, 1.5f, 1.5f, 1.0f), // Chant two spells at once, letting you cast both

    // Draw a magic circle instead of chanting
    MAGIC_CIRCLE_ASSISTED(5.0f, 1.0f, 1.0f, 1.0f), // Assisted drawing, helper lines
    MAGIC_CIRCLE_UNASSISTED(6.0f, 1.0f, 1.0f, 1.0f),

    //Overtaking last for outermostlayer
    OVERTAKING_INCANTATION(0.7f, 2.5f, 1.5f, 1.3f), // Chant to take over a spell of another caster
    ; // Unassisted drawing, no helper lines

    private final float castTimeMultiplier;
    private final float manaCostMultiplier;
    private final float cooldownMultiplier;
    private final float damageMultiplier;

    CastingType(float castTimeMultiplier, float manaCostMultiplier, float cooldownMultiplier, float damageMultiplier) {
        this.castTimeMultiplier = castTimeMultiplier;
        this.manaCostMultiplier = manaCostMultiplier;
        this.cooldownMultiplier = cooldownMultiplier;
        this.damageMultiplier = damageMultiplier;
    }


    public float getCastTimeMultiplier() {
        return castTimeMultiplier;
    }

    public float getManaCostMultiplier() {
        return manaCostMultiplier;
    }

    public float getCooldownMultiplier() {
        return cooldownMultiplier;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public CastingType next() {
        CastingType[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
