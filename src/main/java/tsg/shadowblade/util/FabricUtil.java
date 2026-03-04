package tsg.shadowblade.util;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import tsg.shadowblade.ShadowBladeMod;

import java.util.function.Consumer;

public class FabricUtil {

    /**
     * Schedule a repeating task on the main server thread.
     * Returns a handle that can be used to cancel.
     */
    public static ScheduledTask scheduleRepeating(int delayTicks, int periodTicks, Consumer<ScheduledTask> task) {
        ScheduledTask handle = new ScheduledTask();
        handle.delayLeft = delayTicks;
        handle.period = periodTicks;
        handle.task = task;
        TaskScheduler.INSTANCE.add(handle);
        return handle;
    }

    public static ScheduledTask scheduleLater(int delayTicks, Runnable task) {
        return scheduleRepeating(delayTicks, -1, t -> {
            task.run();
            t.cancel();
        });
    }

    public static void playSound(ServerWorld world, Vec3d pos, SoundEvent sound, float volume, float pitch) {
        world.playSound(null, pos.x, pos.y, pos.z, sound, SoundCategory.PLAYERS, volume, pitch);
    }

    public static void spawnParticles(ServerWorld world, ParticleEffect particle, Vec3d pos,
                                      int count, double spreadX, double spreadY, double spreadZ, double speed) {
        world.spawnParticles(particle, pos.x, pos.y, pos.z, count, spreadX, spreadY, spreadZ, speed);
    }

    public static void sendActionBar(ServerPlayerEntity player, String message) {
        player.sendMessage(Text.literal(message), true);
    }

    public static void applyEffect(ServerPlayerEntity player, RegistryEntry<StatusEffect> effect, int durationTicks, int amplifier) {
        player.addStatusEffect(new StatusEffectInstance(effect, durationTicks, amplifier, false, false, false));
    }

    public static void removeEffect(ServerPlayerEntity player, RegistryEntry<StatusEffect> effect) {
        player.removeStatusEffect(effect);
    }

    public static class ScheduledTask {
        int delayLeft;
        int period;
        Consumer<ScheduledTask> task;
        boolean cancelled = false;

        public void cancel() { cancelled = true; }
        public boolean isCancelled() { return cancelled; }
    }
}
