package net.xivenestriealsilver.call_of_gaia.entity.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FireBallProjectileEntity extends AbstractHurtingProjectile {
    private float damage = 6.0F;
    private float explosionRadius = 1.5F;
    private int maxTicks = 100;

    public FireBallProjectileEntity(EntityType<? extends FireBallProjectileEntity> type, Level level) {
        super(type, level);
    }

    public FireBallProjectileEntity(EntityType<? extends FireBallProjectileEntity> type, LivingEntity shooter, Vec3 movement, Level level) {
        super(type, shooter, movement, level);
    }

    public void setStats(float damage, float explosionRadius, int maxTicks) {
        this.damage = damage;
        this.explosionRadius = explosionRadius;
        this.maxTicks = maxTicks;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= this.maxTicks) {
            this.discard();
        }
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide()) {
            Entity target = result.getEntity();
            Entity owner = this.getOwner();

            target.igniteForSeconds(5.0F);
            target.hurt(this.damageSources().fireball(this, owner), this.damage);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.level().explode(
                this,
                this.getX(),
                this.getY(),
                this.getZ(),
                this.explosionRadius,
                true,
                Level.ExplosionInteraction.NONE
            );
            this.discard();
        }
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }
}
