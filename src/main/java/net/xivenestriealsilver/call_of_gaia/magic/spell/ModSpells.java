package net.xivenestriealsilver.call_of_gaia.magic.spell;

import net.minecraft.resources.ResourceLocation;
import net.xivenestriealsilver.call_of_gaia.magic.spell.flame.FireballSpell;

import java.util.HashMap;
import java.util.Map;

public class ModSpells {
    private static final Map<ResourceLocation, Spell> SPELLS = new HashMap<>();

    public static final Spell FIREBALL = register(
        new FireballSpell(ResourceLocation.fromNamespaceAndPath("call_of_gaia", "fireball"))
    );

    public static <T extends Spell> T register(T spell) {
        SPELLS.put(spell.getId(), spell);
        return spell;
    }

    public static Spell get(ResourceLocation id) {
        return SPELLS.get(id);
    }
}
