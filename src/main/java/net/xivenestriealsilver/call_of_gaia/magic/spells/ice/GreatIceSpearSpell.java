package net.xivenestriealsilver.call_of_gaia.magic.spells.ice;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingType;
import net.xivenestriealsilver.call_of_gaia.entity.custom.IceSpearProjectileEntity;
import net.xivenestriealsilver.call_of_gaia.magic.AbstractSpell;
import org.jetbrains.annotations.Nullable;

public class GreatIceSpearSpell extends AbstractSpell {

    public GreatIceSpearSpell() {
        super(80, 50, 90, 18);
    }

    @Override
    public void castSpell(Level level, LivingEntity caster, @Nullable LivingEntity target, CastingType castingType) {
        if (level.isClientSide()) return;

        IceSpearProjectileEntity spear = new IceSpearProjectileEntity(caster, level);

        spear.setSpearScale(2.5f);

        spear.setBaseDamage(getModifiedDamage(castingType));

        spear.pickup = AbstractArrow.Pickup.DISALLOWED;

        spear.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), 0.0F, 2.5F, 0.5F);

        level.addFreshEntity(spear);

        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.2F);
    }
}
