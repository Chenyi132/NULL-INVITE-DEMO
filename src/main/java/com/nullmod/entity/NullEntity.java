package com.nullmod.entity;

import com.nullmod.world.NullData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Observa de lejos y se desvanece cuando lo miran. En fase 4 se acerca y golpea. */
public class NullEntity extends PathfinderMob {
    private int seen;

    public NullEntity(EntityType<? extends NullEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel server)) return;
        Player p = server.getNearestPlayer(this, 96);
        if (p == null || tickCount > 600) { vanish(server); return; }
        getLookControl().setLookAt(p, 30, 30);

        int phase = NullData.get(server.getServer()).phase();
        if (phase >= 4) {
            if (tickCount % 10 == 0) getNavigation().moveTo(p, 1.1);
            if (distanceTo(p) < 2) { doHurtTarget(p); vanish(server); }
            return;
        }

        Vec3 toMe = getEyePosition().subtract(p.getEyePosition()).normalize();
        boolean looked = p.getViewVector(1).dot(toMe) > 0.96 && p.hasLineOfSight(this);
        if (looked) seen++;
        if (seen > 15 || distanceTo(p) < 14 - phase * 2) vanish(server);
    }

    private void vanish(ServerLevel server) {
        server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 30, 0.3, 0.8, 0.3, 0.02);
        playSound(SoundEvents.ENDERMAN_TELEPORT, 0.6f, 0.4f);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level() instanceof ServerLevel server) vanish(server);
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
