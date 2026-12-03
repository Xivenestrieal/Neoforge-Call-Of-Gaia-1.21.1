package net.xivenestriealsilver.call_of_gaia.magic;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.xivenestriealsilver.call_of_gaia.magic.spells.ice.GreatIceSpearSpell;
import net.xivenestriealsilver.call_of_gaia.magic.spells.ice.IceSpearSpell;

import java.util.function.Supplier;

public class ModSpells {
    public static final ResourceKey<Registry<AbstractSpell>> SPELL_REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("call_of_gaia", "spells"));

    public static final Registry<AbstractSpell> SPELL_REGISTRY =
            new RegistryBuilder<>(SPELL_REGISTRY_KEY).sync(true).create();

    public static final DeferredRegister<AbstractSpell> SPELLS =
            DeferredRegister.create(SPELL_REGISTRY, "call_of_gaia");

    public static final Supplier<AbstractSpell> ICE_SPEAR = SPELLS.register("ice_spear", IceSpearSpell::new);
    public static final Supplier<AbstractSpell> GREAT_ICE_SPEAR = SPELLS.register("great_ice_spear", GreatIceSpearSpell::new);


    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((NewRegistryEvent event) -> event.register(SPELL_REGISTRY));
        SPELLS.register(modEventBus);
    }
}
