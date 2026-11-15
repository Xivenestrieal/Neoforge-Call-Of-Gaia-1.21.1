package net.xivenestriealsilver.call_of_gaia.magic.spell;

public record SpellModifiers(
    float damageMult,
    float rangeMult,
    float chargeSpeedMult,
    float cooldownMult
) {
    public static final SpellModifiers DEFAULT = new SpellModifiers(1.0F, 1.0F, 1.0F, 1.0F);
}
