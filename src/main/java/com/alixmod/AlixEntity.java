package com.alixmod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AlixEntity extends PathfinderMob {
    private String order = "sigue";
    private BlockPos target;
    private int working;

    public AlixEntity(EntityType<? extends AlixEntity> type, Level level) {
        super(type, level);
        setCustomName(Component.literal("Alix"));
        setCustomNameVisible(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 32);
    }

    public void setOrder(String order) {
        this.order = order;
        target = null;
        setTarget(null);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                m -> order.equals("ataca") && !(m instanceof NullEntity) && !(m instanceof Creeper)));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level() instanceof ServerLevel server)
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> ChestMenu.threeRows(id, inv,
                    AlixData.get(server.getServer()).inventory), Component.literal("Inventario de Alix")));
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (!(level() instanceof ServerLevel server)) return;
        AlixData data = AlixData.get(server.getServer());
        if (data.alix != null && !data.alix.equals(getUUID())) { discard(); return; }

        if (tickCount % 20 == 0) equipSword(data);
        Player p = server.getNearestPlayer(this, -1);
        if (p == null || getTarget() != null || order.equals("quieta")) return;

        boolean gathering = order.equals("madera") || order.equals("piedra")
                || order.equals("hierro") || order.equals("diamante");
        if (gathering && distanceTo(p) < 40) {
            gather(server, data);
        } else if (tickCount % 10 == 0) {
            if (distanceTo(p) > 24) teleportTo(p.getX(), p.getY(), p.getZ());
            else if (distanceTo(p) > 4) getNavigation().moveTo(p, 1.1);
            else getNavigation().stop();
        }
    }

    private void equipSword(AlixData data) {
        ItemStack best = ItemStack.EMPTY;
        for (int i = 0; i < data.inventory.getContainerSize(); i++) {
            ItemStack s = data.inventory.getItem(i);
            if (s.getItem() instanceof SwordItem sword && (best.isEmpty()
                    || sword.getDamage() > ((SwordItem) best.getItem()).getDamage())) best = s;
        }
        setItemSlot(EquipmentSlot.MAINHAND, best.copy());
        setDropChance(EquipmentSlot.MAINHAND, 0); // es una copia: no debe duplicarse
    }

    private boolean wanted(BlockState s) {
        return switch (order) {
            case "madera" -> s.is(BlockTags.LOGS);
            case "piedra" -> s.is(BlockTags.BASE_STONE_OVERWORLD);
            case "hierro" -> s.is(BlockTags.IRON_ORES);
            default -> s.is(BlockTags.DIAMOND_ORES);
        };
    }

    private void gather(ServerLevel server, AlixData data) {
        if (target == null || !wanted(server.getBlockState(target))) {
            if (tickCount % 20 != 0) return;
            target = BlockPos.findClosestMatch(blockPosition(), 12, 8,
                    pos -> wanted(server.getBlockState(pos))).orElse(null);
            working = 0;
            if (target == null) {
                AlixMod.broadcast(server.getServer(), "<Alix> No encuentro " + order + " por aqui");
                order = "sigue";
            }
            return;
        }
        getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        double dist = distanceToSqr(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        if (++working > 400) { // no llega: deja esta orden
            AlixMod.broadcast(server.getServer(), "<Alix> No llego hasta ahi");
            setOrder("sigue");
        } else if (dist > 25) {
            if (working % 10 == 1)
                getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), 1.0);
        } else if (working % 20 == 0) {
            swing(InteractionHand.MAIN_HAND);
            for (ItemStack drop : Block.getDrops(server.getBlockState(target), server, target, null, this,
                    new ItemStack(Items.IRON_PICKAXE))) {
                ItemStack rest = data.inventory.addItem(drop);
                if (!rest.isEmpty()) spawnAtLocation(rest);
            }
            server.destroyBlock(target, false);
            target = null;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }
}
