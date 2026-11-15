package net.xivenestriealsilver.call_of_gaia.attachement;

import net.xivenestriealsilver.call_of_gaia.magic.spell.CastingType;
import net.xivenestriealsilver.call_of_gaia.magic.spell.Spell;
import net.xivenestriealsilver.call_of_gaia.magic.spell.SpellModifiers;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.INBTSerializable;
import java.util.HashMap;
import java.util.Map;

public class PlayerSpellData implements INBTSerializable<CompoundTag> {
    public boolean NoIncantation = false;
    public boolean ShortenedIncantation = false;
    public boolean FullIncantation = false;
    public boolean DoubleCast = false;

    private Spell activeCastingSpell = null;
    private int chargeTicks = 0;
    private final Map<ResourceLocation, Integer> cooldowns = new HashMap<>();
    private SpellModifiers modifiers = SpellModifiers.DEFAULT;

    public void startCharging(Spell spell) {
        if (!canCastSpell(spell)) return;
        this.activeCastingSpell = spell;
        this.chargeTicks = 0;
    }

    public void tickCharge() {
        if (this.activeCastingSpell != null) {
            if(ShortenedIncantation) {
                this.chargeTicks+=2;
            } else if(DoubleCast) {
                this.chargeTicks = (int) (this.chargeTicks + 0.7);
            } else {
                this.chargeTicks++;
            }
        }
    }

    public Spell stopAndGetCastingSpell() {
        Spell spell = this.activeCastingSpell;
        this.activeCastingSpell = null;
        return spell;
    }

    public int getChargeTicks() {
        if (chargeTicks > 100) {
            chargeTicks = 100;
        }
        return chargeTicks;
    }

    public Spell getActiveCastingSpell() {
        return activeCastingSpell;
    }

    public void setCooldown(Spell spell, int ticks) {
        cooldowns.put(spell.getId(), ticks);
    }

    public boolean isOnCooldown(Spell spell) {
        return cooldowns.getOrDefault(spell.getId(), 0) > 0;
    }

    public void tickCooldowns() {
        cooldowns.replaceAll((id, ticks) -> Math.max(0, ticks - 1));
    }

    public SpellModifiers getModifiers() {
        return modifiers;
    }

    public CastingType getIncantationType() {
        if (NoIncantation) {
            return CastingType.NONE;
        } else if (ShortenedIncantation) {
            return CastingType.SHORTENED;
        } else if (FullIncantation) {
            return CastingType.FULL;
        } else if (DoubleCast) {
            return CastingType.DOUBLE_CAST;
        } else if (CastingType.MAGIC_CIRCLE){
            return CastingType.MAGIC_CIRCLE;
        }
        else {
            return CastingType.NONE; // Default case
        }
    }

    public void setModifiers(SpellModifiers modifiers) {
        this.modifiers = modifiers;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("DamageMult", modifiers.damageMult());
        tag.putFloat("RangeMult", modifiers.rangeMult());
        tag.putFloat("ChargeSpeedMult", modifiers.chargeSpeedMult());
        tag.putFloat("CooldownMult", modifiers.cooldownMult());
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("DamageMult")) {
            this.modifiers = new SpellModifiers(
                tag.getFloat("DamageMult"),
                tag.getFloat("RangeMult"),
                tag.getFloat("ChargeSpeedMult"),
                tag.getFloat("CooldownMult")
            );
        }
    }
}
