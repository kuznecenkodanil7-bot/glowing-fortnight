package com.entity0.system;

import com.entity0.config.Entity0Config;
import com.entity0.entity.WatcherEntity;
import com.entity0.registry.ModEntities;
import com.entity0.registry.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.SpawnHelper;

import java.util.List;

public final class Entity0Controller {
    private static final String[] MESSAGES = {
            "help me", "behind you", "dont look back", "it sees you", "run",
            "error_chunk_404", "null", "connection_lost", "you cannot leave",
            "it knows", "save yourself", "_", "turn around", "its too late"
    };

    private static long ticks;
    private static long nextChatTick;
    private static long nextLightningTick;
    private static long nextCorruptionTick;
    private static long nextSignTick;
    private static long nextSpawnTick;

    private Entity0Controller() {}

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> reset(server.getOverworld().getRandom()));
        ServerTickEvents.END_SERVER_TICK.register(Entity0Controller::tick);
    }

    private static void reset(Random random) {
        ticks = 0;
        nextChatTick = 20L * 60L * 5L;
        nextLightningTick = 20L * 60L * 12L;
        nextCorruptionTick = 20L * 60L * 12L;
        nextSignTick = 20L * 60L * 15L;
        nextSpawnTick = 20L * 60L * 12L;
    }

    private static void tick(MinecraftServer server) {
        if (!Entity0Config.enabled) return;
        ticks++;
        if (ticks % 20 != 0) return;

        HorrorPhase phase = HorrorPhase.fromTicks(ticks);
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) return;

        if (Entity0Config.chatGlitches && ticks >= nextChatTick) {
            sendGlitchMessage(players, server.getOverworld().getRandom(), phase);
            nextChatTick = ticks + chatDelay(phase);
        }

        if (phase.ordinal() >= HorrorPhase.PHASE_2.ordinal()) {
            if (ticks >= nextSpawnTick) {
                spawnWatcherNearRandomPlayer(server, players, phase);
                nextSpawnTick = ticks + spawnDelay(phase);
            }
            if (Entity0Config.lightning && ticks >= nextLightningTick) {
                strikeNearRandomPlayer(players, server.getOverworld().getRandom());
                nextLightningTick = ticks + lightningDelay(phase);
            }
            if (Entity0Config.worldCorruption && ticks >= nextCorruptionTick) {
                corruptNearRandomPlayer(players, server.getOverworld().getRandom(), phase);
                nextCorruptionTick = ticks + corruptionDelay(phase);
            }
            if (ticks >= nextSignTick) {
                placeHelpSign(players, server.getOverworld().getRandom());
                nextSignTick = ticks + 20L * 60L * 8L;
            }
        }
    }

    private static long chatDelay(HorrorPhase phase) {
        return switch (phase) {
            case PHASE_1 -> 20L * 60L * 5L;
            case PHASE_2 -> 20L * 60L * 4L;
            case PHASE_3 -> 20L * 60L * 2L;
            case PHASE_4 -> 20L * 60L * 1L;
        };
    }

    private static long lightningDelay(HorrorPhase phase) {
        return switch (phase) {
            case PHASE_1 -> 20L * 60L * 99L;
            case PHASE_2 -> 20L * 60L * 8L;
            case PHASE_3 -> 20L * 60L * 4L;
            case PHASE_4 -> 20L * 60L * 2L;
        };
    }

    private static long corruptionDelay(HorrorPhase phase) {
        return switch (phase) {
            case PHASE_1 -> 20L * 60L * 99L;
            case PHASE_2 -> 20L * 60L * 6L;
            case PHASE_3 -> 20L * 60L * 3L;
            case PHASE_4 -> 20L * 60L * 2L;
        };
    }

    private static long spawnDelay(HorrorPhase phase) {
        return switch (phase) {
            case PHASE_1 -> 20L * 60L * 99L;
            case PHASE_2 -> 20L * 60L * 5L;
            case PHASE_3 -> 20L * 60L * 3L;
            case PHASE_4 -> 20L * 60L * 1L;
        };
    }

    private static void sendGlitchMessage(List<ServerPlayerEntity> players, Random random, HorrorPhase phase) {
        String message = MESSAGES[random.nextInt(MESSAGES.length)];
        if (phase.ordinal() >= HorrorPhase.PHASE_3.ordinal() && random.nextFloat() < 0.35F) {
            message = glitch(message, random);
        }
        Formatting color = switch (random.nextInt(3)) {
            case 0 -> Formatting.DARK_RED;
            case 1 -> Formatting.DARK_GRAY;
            default -> Formatting.RED;
        };
        String sender = switch (random.nextInt(3)) {
            case 0 -> "???";
            case 1 -> "_";
            default -> "";
        };
        Text text = Text.literal(sender.isEmpty() ? message : "<" + sender + "> " + message).formatted(color);
        for (ServerPlayerEntity player : players) {
            player.sendMessage(text, false);
        }
    }

    private static String glitch(String message, Random random) {
        if (message.length() < 3) return message + message;
        int i = random.nextBetween(1, message.length() - 2);
        return message.substring(0, i) + message.charAt(i + 1) + message.charAt(i) + message.substring(i + 2);
    }

    private static void spawnWatcherNearRandomPlayer(MinecraftServer server, List<ServerPlayerEntity> players, HorrorPhase phase) {
        ServerPlayerEntity player = players.get(server.getOverworld().getRandom().nextInt(players.size()));
        ServerWorld world = player.getServerWorld();

        if (Entity0Config.onlyOneWatcher && !world.getEntitiesByClass(WatcherEntity.class, player.getBoundingBox().expand(256.0D), watcher -> true).isEmpty()) {
            return;
        }

        Random random = world.getRandom();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        int distance = phase == HorrorPhase.PHASE_2 ? 55 + random.nextInt(30) : 22 + random.nextInt(34);
        int x = player.getBlockX() + (int)Math.round(Math.cos(angle) * distance);
        int z = player.getBlockZ() + (int)Math.round(Math.sin(angle) * distance);
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

        WatcherEntity watcher = ModEntities.WATCHER.create(world);
        if (watcher == null) return;
        watcher.refreshPositionAndAngles(x + 0.5D, y, z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(watcher);
        world.playSound(null, watcher.getBlockPos(), ModSounds.BREATHING, SoundCategory.HOSTILE, 0.3F, 0.6F);
    }

    private static void strikeNearRandomPlayer(List<ServerPlayerEntity> players, Random random) {
        ServerPlayerEntity player = players.get(random.nextInt(players.size()));
        ServerWorld world = player.getServerWorld();
        BlockPos pos = player.getBlockPos().add(random.nextBetween(-6, 6), 0, random.nextBetween(-6, 6));
        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
        if (lightning == null) return;
        lightning.refreshPositionAfterTeleport(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        lightning.setCosmetic(true);
        world.spawnEntity(lightning);
    }

    private static void corruptNearRandomPlayer(List<ServerPlayerEntity> players, Random random, HorrorPhase phase) {
        ServerPlayerEntity player = players.get(random.nextInt(players.size()));
        ServerWorld world = player.getServerWorld();
        int radius = Entity0Config.corruptionRadius;
        int attempts = switch (phase) {
            case PHASE_1 -> 0;
            case PHASE_2 -> 24;
            case PHASE_3 -> 72;
            case PHASE_4 -> 160;
        };
        for (int i = 0; i < attempts; i++) {
            BlockPos pos = player.getBlockPos().add(random.nextBetween(-radius, radius), random.nextBetween(-3, 3), random.nextBetween(-radius, radius));
            Block block = world.getBlockState(pos).getBlock();
            if (block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.PODZOL) {
                world.setBlockState(pos, Blocks.BLACKSTONE.getDefaultState());
            } else if (block == Blocks.OAK_LEAVES || block == Blocks.BIRCH_LEAVES || block == Blocks.SPRUCE_LEAVES || block == Blocks.JUNGLE_LEAVES || block == Blocks.ACACIA_LEAVES || block == Blocks.DARK_OAK_LEAVES || block == Blocks.MANGROVE_LEAVES || block == Blocks.CHERRY_LEAVES) {
                world.setBlockState(pos, Blocks.AIR.getDefaultState());
            } else if (phase.ordinal() >= HorrorPhase.PHASE_3.ordinal() && random.nextFloat() < 0.08F && block != Blocks.BEDROCK && block != Blocks.OBSIDIAN) {
                world.setBlockState(pos, Blocks.AIR.getDefaultState());
            }
        }
    }

    private static void placeHelpSign(List<ServerPlayerEntity> players, Random random) {
        ServerPlayerEntity player = players.get(random.nextInt(players.size()));
        ServerWorld world = player.getServerWorld();
        BlockPos pos = player.getBlockPos().add(random.nextBetween(-24, 24), 0, random.nextBetween(-24, 24));
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        BlockPos signPos = new BlockPos(pos.getX(), y, pos.getZ());
        if (!world.getBlockState(signPos).isAir()) return;
        world.setBlockState(signPos, Blocks.OAK_SIGN.getDefaultState());
        if (world.getBlockEntity(signPos) instanceof SignBlockEntity sign) {
            sign.setText(sign.getText(true).withMessage(0, Text.literal("HELP!!!").formatted(Formatting.DARK_RED)), true);
            sign.markDirty();
        }
    }
}
