package net.xivenestriealsilver.call_of_gaia.magic.spell.flame;

import net.xivenestriealsilver.call_of_gaia.entity.projectile.FireBallProjectileEntity;
import net.xivenestriealsilver.call_of_gaia.entity.ModEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.xivenestriealsilver.call_of_gaia.magic.spell.Spell;
import net.xivenestriealsilver.call_of_gaia.magic.spell.SpellModifiers;

public class FireballSpell extends Spell {
    public FireballSpell(ResourceLocation id) {
        super(id, 30, 40); // 1.5s base charge, 2s base cooldown
    }

    @Override
    public void cast(ServerPlayer player, float chargeRatio, SpellModifiers mods) {
        if ((chargeRatio < 0.2F) && (FireballSpell.NoIncantation.MASTERED)) {
            NoIncantation = true;
        } else {return;} // Require at least 20% charge

        Vec3 look = player.getLookAngle();
        double speed = (0.5 + (1.5 * chargeRatio)) * mods.rangeMult();
        float damage = (4.0F + (8.0F * chargeRatio)) * mods.damageMult();
        float radius = 1.0F + (1.5F * chargeRatio);
        int maxTicks = (int) ((40 + (60 * chargeRatio)) * mods.rangeMult());

        FireBallProjectileEntity fireball = new FireBallProjectileEntity(
            ModEntities.FIRE_BALL.get(),
            player,
            look.scale(speed),
            player.level()
        );

        fireball.setPos(
            player.getX() + look.x * 1.2,
            player.getEyeY() - 0.1 + look.y * 1.2,
            player.getZ() + look.z * 1.2
        );
        fireball.setStats(damage, radius, maxTicks);

        player.level().addFreshEntity(fireball);
        player.level().playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.BLAZE_SHOOT,
            SoundSource.PLAYERS,
            1.0F,
            0.8F + (chargeRatio * 0.4F)
        );
    }
}
