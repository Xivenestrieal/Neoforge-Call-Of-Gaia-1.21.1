package net.xivenestriealsilver.call_of_gaia.attachment;

import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "call_of_gaia");

    public static final Supplier<AttachmentType<DefensiveStance>> STANCE = ATTACHMENT_TYPES.register(
            "defensive_stance",
            () -> AttachmentType.builder(() -> DefensiveStance.PHYSICAL)
                    .serialize(Codec.STRING.xmap(DefensiveStance::valueOf, DefensiveStance::name))
                    .copyOnDeath()
                    .build()
    );
}
