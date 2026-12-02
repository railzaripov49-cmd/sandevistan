package com.railzaripov.sandevistan;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.railzaripov.sandevistan.network.ToggleSandevistanPayload;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SandevistanMod implements ModInitializer {
    public static final int ACTIVE_TICKS = 300; // 15 seconds
    public static final double SLOW_RADIUS = 24.0;
    public static final double MAX_ENERGY = 100.0;
    private static final double ENERGY_DRAIN_PER_TICK = MAX_ENERGY / ACTIVE_TICKS;
    private static final double ENERGY_REGEN_PER_TICK = MAX_ENERGY / 400.0;
    private static final Map<UUID, Integer> ACTIVE = new HashMap<>();
    private static final Map<UUID, Double> ENERGY = new HashMap<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("sandevistan")
                .executes(context -> toggle(context.getSource().getPlayer()))));
        PayloadTypeRegistry.playC2S().register(ToggleSandevistanPayload.ID, ToggleSandevistanPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ToggleSandevistanPayload.ID, (payload, context) ->
            context.server().execute(() -> toggle(context.player())));
        ServerTickEvents.END_SERVER_TICK.register(SandevistanMod::tickServer);
    }

    public static int toggle(ServerPlayerEntity player) {
        UUID id = player.getUuid();
        if (ACTIVE.remove(id) != null) {
            player.sendMessage(Text.literal("§b⚡ SANDEVISTAN §7ДЕАКТИВИРОВАН"), true);
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.65f, 1.4f);
            return Command.SINGLE_SUCCESS;
        }

        double energy = ENERGY.getOrDefault(id, MAX_ENERGY);
        if (energy < 15.0) {
            player.sendMessage(Text.literal("§bSANDEVISTAN §7Недостаточно заряда"), true);
            return 0;
        }

        int duration = (int) Math.min(ACTIVE_TICKS,
            Math.floor(energy / ENERGY_DRAIN_PER_TICK));
        ACTIVE.put(id, duration);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.65f);
        player.sendMessage(Text.literal("§b⚡ SANDEVISTAN §fАКТИВИРОВАН · 15 СЕК"), true);
        return Command.SINGLE_SUCCESS;
    }

    private static void tickServer(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();
            double energy = ENERGY.getOrDefault(id, MAX_ENERGY);
            Integer remaining = ACTIVE.get(id);
            if (remaining != null) {
                energy = Math.max(0.0, energy - ENERGY_DRAIN_PER_TICK);
                remaining--;
                if (remaining <= 0 || energy <= 0.0) {
                    ACTIVE.remove(id);
                    player.sendMessage(Text.literal("§bSANDEVISTAN §7Эффект завершён"), true);
                    player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 0.5f, 0.8f);
                } else {
                    ACTIVE.put(id, remaining);
                }
            } else {
                energy = Math.min(MAX_ENERGY, energy + ENERGY_REGEN_PER_TICK);
            }
            ENERGY.put(id, energy);
        }
    }

    public static boolean isActiveNear(Entity entity) {
        if (entity.getWorld().isClient() || !(entity.getWorld() instanceof ServerWorld world)) return false;
        Vec3d pos = entity.getPos();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (ACTIVE.containsKey(player.getUuid())
                    && player.squaredDistanceTo(pos) <= SLOW_RADIUS * SLOW_RADIUS) return true;
        }
        return false;
    }

    public static boolean isActive(ServerPlayerEntity player) {
        return ACTIVE.containsKey(player.getUuid());
    }
}