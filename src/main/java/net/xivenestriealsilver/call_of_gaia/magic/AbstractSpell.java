package net.xivenestriealsilver.call_of_gaia.magic;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingType;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractSpell {
    protected final int baseCastTime;
    protected final int baseManaCost;
    protected final int baseCooldown;
    protected final int baseDamage;

    public AbstractSpell(int baseCastTime, int baseManaCost, int baseCooldown, int baseDamage) {
        this.baseCastTime = baseCastTime;
        this.baseManaCost = baseManaCost;
        this.baseCooldown = baseCooldown;
        this.baseDamage = baseDamage;
    }

    public abstract void castSpell(Level level, LivingEntity caster, @Nullable LivingEntity target, CastingType castingType);

    public int getModifiedCastTime(CastingType castingType) {
        return Math.round(this.baseCastTime * castingType.getCastTimeMultiplier());
    }

    public int getModifiedManaCost(CastingType castingType) {
        return Math.round(this.baseManaCost * castingType.getManaCostMultiplier());
    }

    public int getModifiedCooldown(CastingType castingType) {
        return Math.round(this.baseCooldown * castingType.getCooldownMultiplier());
    }

    public float getModifiedDamage(CastingType castingType) {
        return this.baseDamage * castingType.getDamageMultiplier();
    }

    public int getBaseCastTime() {
        return baseCastTime;
    }

    public int getBaseManaCost() {
        return baseManaCost;
    }

    public int getBaseCooldown() {
        return baseCooldown;
    }

    public int getBaseDamage() {
        return baseDamage;
    }

}
