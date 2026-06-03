package com.entity0.entity;

import com.entity0.Entity0Mod;
import com.entity0.registry.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

public class WatcherEntity extends ZombieEntity {
    private int stareTicks;
    private int breakCooldown;

    public WatcherEntity(EntityType<? extends ZombieEntity> type, World world) {
        super(type, world);
        this.setCustomName(Text.literal(""));
        this.setCustomNameVisible(false);
        this.setSilent(false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new WatchGoal(this));
    }

    @Override
    public boolean burnsInDaylight() {
        return false;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity) {
            return super.damage(source, amount * 0.35F);
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        ServerWorld world = (ServerWorld) this.getWorld();
        PlayerEntity target = world.getClosestPlayer(this, 64.0D);
        if (target == null) return;

        this.getLookControl().lookAt(target, 90.0F, 90.0F);
        double distance = this.distanceTo(target);

        if (distance <= 28.0D && this.age % 60 == 0) {
            world.playSound(null, this.getBlockPos(), ModSounds.BREATHING, SoundCategory.HOSTILE,
                    (float)Math.max(0.05D, 1.0D - distance / 30.0D), 0.55F);
        }

        if (distance <= 1.8D && target instanceof ServerPlayerEntity serverPlayer) {
            touchPlayer(serverPlayer);
            return;
        }

        if (distance < 18.0D) {
            Vec3d dir = target.getPos().subtract(this.getPos()).normalize();
            this.setVelocity(dir.x * 0.48D, this.getVelocity().y, dir.z * 0.48D);
            this.velocityModified = true;
            breakObstacle(world, target);
        }
    }

    private void touchPlayer(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) this.getWorld();
        world.playSound(null, player.getBlockPos(), ModSounds.JUMPSCARE, SoundCategory.HOSTILE, 1.0F, 0.75F);
        player.sendMessage(Text.literal("connection_lost").formatted(Formatting.DARK_RED), false);

        // Uses a command for version-resistant dimension teleporting.
        String command = "execute in entity0:dimension_0 run tp " + player.getName().getString() + " 0 90 0";
        player.getServer().getCommandManager().executeWithPrefix(player.getCommandSource().withLevel(4).withSilent(), command);
    }

    private void breakObstacle(ServerWorld world, PlayerEntity target) {
        if (breakCooldown-- > 0) return;
        breakCooldown = 14;

        BlockPos front = this.getBlockPos().offset(this.getHorizontalFacing());
        BlockState state = world.getBlockState(front);
        if (!state.isAir() && state.getBlock() != Blocks.BEDROCK && state.getBlock() != Blocks.OBSIDIAN) {
            world.breakBlock(front, false, this);
            world.playSound(null, front, SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS, 0.8F, 0.55F);
        }
    }

    private static final class WatchGoal extends Goal {
        private final WatcherEntity watcher;

        private WatchGoal(WatcherEntity watcher) {
            this.watcher = watcher;
            this.setControls(EnumSet.of(Control.LOOK, Control.MOVE));
        }

        @Override
        public boolean canStart() {
            return true;
        }

        @Override
        public void tick() {
            World world = watcher.getWorld();
            if (world.isClient) return;
            PlayerEntity player = world.getClosestPlayer(watcher, 64.0D);
            if (player == null) return;
            watcher.getLookControl().lookAt(player, 90.0F, 90.0F);
        }
    }
}
