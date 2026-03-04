package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.FabricUtil;
import tsg.shadowblade.util.WeaponItems;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VoidSovereignAbility {

    private static final Set<UUID> channeling = new HashSet<>();

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_VOID_SOVEREIGN))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();

            // Shift+RClick → Ultimate
            if (player.isSneaking()) {
                String ability = "void_ultimate";
                int cooldown = 3600;
                if (mod.getCooldownManager().isOnCooldown(player.getUuid(), ability)) {
                    sp.sendMessage(Text.literal("§cUltimate cooldown: " +
                            mod.getCooldownManager().getRemaining(player.getUuid(), ability) + "s"), true);
                    return ActionResult.FAIL;
                }
                mod.getCooldownManager().startCooldown(sp, ability, cooldown, "Oblivion Breaker");
                startCharge(sp, (ServerWorld) world, 160, () -> castUltimate(sp, (ServerWorld) world));
                return ActionResult.SUCCESS;
            }

            // Looking down → Void Rift
            if (player.getPitch() > 60) {
                String ability = "void_rift";
                int cooldown = 300;
                if (mod.getCooldownManager().isOnCooldown(player.getUuid(), ability)) {
                    sp.sendMessage(Text.literal("§cCooldown: " +
                            mod.getCooldownManager().getRemaining(player.getUuid(), ability) + "s"), true);
                    return ActionResult.FAIL;
                }
                mod.getCooldownManager().startCooldown(sp, ability, cooldown, "Void Rift");
                startCharge(sp, (ServerWorld) world, 100, () -> castVoidRift(sp, (ServerWorld) world));
                return ActionResult.SUCCESS;
            }

            // Normal → Void Dominion
            String ability = "void_dominion";
            int cooldown = 180;
            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), ability)) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), ability) + "s"), true);
                return ActionResult.FAIL;
            }
            mod.getCooldownManager().startCooldown(sp, ability, cooldown, "Void Dominion");
            startCharge(sp, (ServerWorld) world, 60, () -> castVoidSlash(sp, (ServerWorld) world));
            return ActionResult.SUCCESS;
        });
    }

    private static void startCharge(ServerPlayerEntity player, ServerWorld world, int totalTicks, Runnable ability) {
        UUID uuid = player.getUuid();
        if (channeling.contains(uuid)) return;
        channeling.add(uuid);

        player.sendMessage(Text.literal("§5Channeling Void Energy..."), false);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, totalTicks, 4));

        final int[] time = {totalTicks};
        FabricUtil.scheduleRepeating(0, 10, task -> {
            if (!player.isAlive() || !channeling.contains(uuid)) {
                task.cancel(); return;
            }
            Vec3d loc = new Vec3d(player.getX(), player.getY(), player.getZ());
            world.spawnParticles(ParticleTypes.PORTAL, loc.x, loc.y, loc.z, 40, 1, 1, 1, 0.2);
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, loc.x, loc.y, loc.z, 25, 1, 1, 1, 0.1);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_AMBIENT,
                    SoundCategory.PLAYERS, 0.6f, 0.5f + (float)(totalTicks - time[0]) / totalTicks);

            time[0] -= 10;
            if (time[0] <= 0) {
                channeling.remove(uuid);
                ability.run();
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                        SoundCategory.PLAYERS, 1f, 0.6f);
                task.cancel();
            }
        });
    }

    private static void castVoidSlash(ServerPlayerEntity player, ServerWorld world) {
        Vec3d loc = new Vec3d(player.getX(), player.getY(), player.getZ());
        world.spawnParticles(ParticleTypes.SONIC_BOOM, loc.x, loc.y, loc.z, 1, 0, 0, 0, 0);

        world.getPlayers(p -> p != player && p.distanceTo(player) <= 15).forEach(target -> {
            target.damage(world, world.getDamageSources().playerAttack(player), 25f);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 1));
        });

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM,
                SoundCategory.PLAYERS, 1f, 0.7f);
    }

    private static void castVoidRift(ServerPlayerEntity player, ServerWorld world) {
        Vec3d loc = new Vec3d(player.getX(), player.getY(), player.getZ());
        world.spawnParticles(ParticleTypes.PORTAL, loc.x, loc.y, loc.z, 300, 3, 3, 3, 0.3);

        world.getPlayers(p -> p != player && p.distanceTo(player) <= 20).forEach(target -> {
            target.damage(world, world.getDamageSources().playerAttack(player), 35f);
            Vec3d knock = new Vec3d(target.getX(), target.getY(), target.getZ()).subtract(loc).normalize().multiply(2.5);
            target.setVelocity(knock);
        });

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                SoundCategory.PLAYERS, 1f, 0.5f);
    }

    private static void castUltimate(ServerPlayerEntity player, ServerWorld world) {
        Vec3d loc = new Vec3d(player.getX(), player.getY(), player.getZ());
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, loc.x, loc.y, loc.z, 5, 0, 0, 0, 0);

        world.getPlayers(p -> p != player && p.distanceTo(player) <= 40).forEach(target -> {
            target.damage(world, world.getDamageSources().playerAttack(player), 60f);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 200, 2));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 200, 1));
        });

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_DEATH,
                SoundCategory.PLAYERS, 1f, 0.5f);

        world.getServer().getPlayerManager().broadcast(
                Text.literal("§0§l" + player.getName().getString() + " has unleashed Oblivion Breaker."), false);
    }

    // Interrupt channeling when taking damage
    public static void onPlayerDamaged(ServerPlayerEntity player) {
        if (channeling.remove(player.getUuid())) {
            player.sendMessage(Text.literal("§cChanneling interrupted!"), false);
        }
    }
}
