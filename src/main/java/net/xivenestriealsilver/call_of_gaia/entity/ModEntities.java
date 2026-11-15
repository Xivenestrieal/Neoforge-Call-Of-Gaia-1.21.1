package net.xivenestriealsilver.call_of_gaia.entity;

import net.xivenestriealsilver.call_of_gaia.CallOfGaia;
import net.xivenestriealsilver.call_of_gaia.entity.custom.GeckoEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.xivenestriealsilver.call_of_gaia.entity.custom.IceSpearProjectileEntity;
import net.xivenestriealsilver.call_of_gaia.entity.custom.zaara.ZaaraEntity;
import net.xivenestriealsilver.call_of_gaia.entity.projectile.FireBallProjectileEntity;

import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, CallOfGaia.MOD_ID);

    public static final Supplier<EntityType<GeckoEntity>> GECKO =
            ENTITY_TYPES.register("gecko", () -> EntityType.Builder.of(GeckoEntity::new, MobCategory.MONSTER)
                    .sized(0.75f, 0.35f).build("gecko"));

    public static final Supplier<EntityType<ZaaraEntity>> ZAARA =
            ENTITY_TYPES.register("zaara", () -> EntityType.Builder.of(ZaaraEntity::new, MobCategory.MONSTER)
                    .sized(1f, 2.5f).build("zaara"));

    public static final Supplier<EntityType<IceSpearProjectileEntity>> ICE_SPEAR =
            ENTITY_TYPES.register("ice_spear", () -> EntityType.Builder.<IceSpearProjectileEntity>of(IceSpearProjectileEntity::new, MobCategory.MISC)
                    .sized(1.0f, 2.3f).build("ice_spear"));

    public static final Supplier<EntityType<FireBallProjectileEntity>> FIRE_BALL =
            ENTITY_TYPES.register("fire_ball", () -> EntityType.Builder.<FireBallProjectileEntity>of(FireBallProjectileEntity::new, MobCategory.MISC)
                    .sized(1.0f, 2.3f).clientTrackingRange(4)
                    .updateInterval(10).build("fire_ball"));



    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}