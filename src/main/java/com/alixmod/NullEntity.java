package com.alixmod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class NullEntity extends Monster {
    private static final EntityDataAccessor<Boolean> ANGRY =
            SynchedEntityData.defineId(NullEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int CHILL = 2400; // 2 minutos tranquilo
    private static final int END = CHILL + 3600; // 3 minutos de terror
    private int age;

    public NullEntity(EntityType<? extends NullEntity> type, Level level) {
        super(type, level);
        setCustomName(Component.literal("null"));
        setCustomNameVisible(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    public boolean isAngry() { return entityData.get(ANGRY); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ANGRY, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("age", age);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        age = tag.getInt("age");
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 32));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                p -> isAngry()));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return isAngry() && super.hurt(source, amount);
    }

    private void say(ServerLevel server, String text) {
        AlixMod.broadcast(server.getServer(), "<null> " + text);
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (!(level() instanceof ServerLevel server)) return;
        age++;
        Player p = server.getNearestPlayer(this, -1);
        if (p == null) return;
        if (distanceTo(p) > 32) teleportTo(p.getX() + 6, p.getY(), p.getZ() + 6);

        if (age < CHILL) {
            if (tickCount % 10 == 0) {
                if (distanceTo(p) > 4) getNavigation().moveTo(p, 0.9);
                else getNavigation().stop();
            }
            switch (age) {
                case 60 -> say(server, "hola! gracias por invitarme");
                case 600 -> say(server, "que casa mas chula estas haciendo");
                case 1400 -> say(server, "en que carpeta guardas tus cosas?");
                case 2100 -> say(server, "no apagues el juego");
                default -> { }
            }
            return;
        }

        if (!isAngry()) {
            entityData.set(ANGRY, true);
            say(server, "ya no quiero jugar");
        }
        if (tickCount % 10 == 0 && server.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            BlockPos pos = blockPosition().offset(random.nextInt(9) - 4, -1, random.nextInt(9) - 4);
            var state = server.getBlockState(pos);
            if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.STONE))
                server.setBlockAndUpdate(pos, Blocks.BLACKSTONE.defaultBlockState());
        }
        if (tickCount % 200 == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100));
        if (age > END) {
            AlixMod.broadcast(server.getServer(), "§enull ha abandonado la partida");
            discard();
        }
    }
}
