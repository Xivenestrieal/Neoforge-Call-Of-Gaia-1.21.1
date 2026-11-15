package net.xivenestriealsilver.call_of_gaia.magic.spell;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public abstract class Spell {
    private final ResourceLocation id;
    private final int baseChargeTicks;
    private final int baseCooldownTicks;

    public Spell(ResourceLocation id, int baseChargeTicks, int baseCooldownTicks) {
        this.id = id;
        this.baseChargeTicks = baseChargeTicks;
        this.baseCooldownTicks = baseCooldownTicks;
    }

    public ResourceLocation getId() {
        return id;
    }

    public int getBaseChargeTicks() {
        return baseChargeTicks;
    }

    public int getBaseCooldownTicks() {
        return baseCooldownTicks;
    }

    public abstract void cast(ServerPlayer player, float chargeRatio, SpellModifiers modifiers);
}
