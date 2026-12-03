package net.xivenestriealsilver.call_of_gaia.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.xivenestriealsilver.call_of_gaia.CallOfGaia;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingData;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingType;
import net.xivenestriealsilver.call_of_gaia.attachment.ModAttachments;
import net.xivenestriealsilver.call_of_gaia.magic.AbstractSpell;
import net.xivenestriealsilver.call_of_gaia.magic.ModSpells;

import java.util.Optional;

@EventBusSubscriber(modid = CallOfGaia.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        CastingData data = player.getData(ModAttachments.CASTING_DATA);

        if (data.activeSpell().isEmpty()) {
            return;
        }

        // 1. Movement slowdown while chanting (runs on both sides so movement feels smooth)
        CastingType type = data.currentCastingType();
        if (type == CastingType.FULL_INCANTATION || type == CastingType.TWOFOLD_INCANTATION) {
            player.setDeltaMovement(player.getDeltaMovement().multiply(0.65, 1.0, 0.65));
        } else if (type == CastingType.QUICK_INCANTATION) {
            player.setDeltaMovement(player.getDeltaMovement().multiply(0.85, 1.0, 0.85));
        }

        // 2. Server-side countdown & spell execution
        if (player.level().isClientSide()) {
            return;
        }

        ResourceLocation spellId = data.activeSpell().get();
        AbstractSpell spell = ModSpells.SPELL_REGISTRY.get(spellId);

        if (spell == null) {
            // Failsafe: clear invalid spell ID
            player.setData(ModAttachments.CASTING_DATA, new CastingData(
                    type, data.spellDefaults(), Optional.empty(), 0
            ));
            return;
        }

        int remaining = data.castingTimeRemaining();

        if (remaining > 1) {
            // Count down by 1 tick
            player.setData(ModAttachments.CASTING_DATA, new CastingData(
                    type, data.spellDefaults(), data.activeSpell(), remaining - 1
            ));
        } else {
            // Timer finished! Fire the spell and clear activeSpell
            spell.castSpell(player.level(), player, null, type);

            player.setData(ModAttachments.CASTING_DATA, new CastingData(
                    type, data.spellDefaults(), Optional.empty(), 0
            ));
        }
    }

    // Ensures dying mid-cast doesn't resume the spell after respawning, while keeping spellDefaults intact
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            CastingData oldData = event.getOriginal().getData(ModAttachments.CASTING_DATA);
            event.getEntity().setData(ModAttachments.CASTING_DATA, new CastingData(
                    oldData.currentCastingType(),
                    oldData.spellDefaults(),
                    Optional.empty(),
                    0
            ));
        }
    }
}
