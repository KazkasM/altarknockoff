package tsg.shadowblade.ability;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.FabricUtil;
import tsg.shadowblade.util.WeaponItems;

public class ShadowDashAbility {

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_NIGHTFALL))
                return ActionResult.PASS;

            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();

            int cooldownSec = mod.getConfig().getInt("shadow_blade.cooldown", 300);
            String abilityId = "shadow_dash";

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), abilityId)) {
                long rem = mod.getCooldownManager().getRemaining(player.getUuid(), abilityId);
                serverPlayer.sendMessage(Text.literal("§cCooldown: " + rem + "s"), true);
                return ActionResult.FAIL;
            }

            if (!canDash(serverPlayer)) return ActionResult.FAIL;

            mod.getCooldownManager().startCooldown(serverPlayer, abilityId, cooldownSec, "Shadow Dash");
            startDash(serverPlayer);

            return ActionResult.SUCCESS;
        });
    }

    private static boolean canDash(ServerPlayerEntity player) {
        Vec3d direction = player.getRotationVec(1.0f);
        if (direction.y < -0.6) {
            player.sendMessage(Text.literal("§7The shadows refuse to drag you into the earth."), false);
            return false;
        }
        double dashBlocks = ShadowBladeMod.getInstance().getConfig().getDouble("shadow_blade.dash_blocks", 30.0);
        Vec3d checkDir = direction.normalize().multiply(dashBlocks / 10.0);
        BlockPos next = BlockPos.ofFloored(new Vec3d(player.getX(), player.getY(), player.getZ()).add(checkDir));
        if (player.getEntityWorld().getBlockState(next).isSolid()) {
            player.sendMessage(Text.literal("§7The shadows cannot pass through solid matter."), false);
            return false;
        }
        return true;
    }

    private static void startDash(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        double dashBlocks = ShadowBladeMod.getInstance().getConfig().getDouble("shadow_blade.dash_blocks", 30.0);
        Vec3d direction = player.getRotationVec(1.0f).normalize().multiply(dashBlocks / 10.0);

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 100, 1, false, false));

        final int[] ticks = {0};
        FabricUtil.scheduleRepeating(0, 1, task -> {
            if (ticks[0] >= 10 || !player.isAlive()) {
                player.removeStatusEffect(StatusEffects.INVISIBILITY);
                applyShadowBurst(player);
                task.cancel();
                return;
            }

            Vec3d next = new Vec3d(player.getX(), player.getY(), player.getZ()).add(direction);
            BlockPos nextBlock = BlockPos.ofFloored(next);
            if (world.getBlockState(nextBlock).isSolid()) {
                player.removeStatusEffect(StatusEffects.INVISIBILITY);
                task.cancel();
                return;
            }

            player.teleport((ServerWorld)player.getEntityWorld(), next.x, next.y, next.z, java.util.Set.of(), player.getYaw(), player.getPitch(), false);
            world.spawnParticles(ParticleTypes.SMOKE, player.getX(), player.getY(), player.getZ(),
                    10, 0.2, 0.2, 0.2, 0);
            ticks[0]++;
        });
    }

    private static void applyShadowBurst(ServerPlayerEntity caster) {
        ServerWorld world = (ServerWorld) caster.getEntityWorld();
        double radius = 10.0;

        world.getPlayers().forEach(target -> {
            if (target == caster) return;
            if (target.distanceTo(caster) <= radius) {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0));
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0));
            }
        });

        world.spawnParticles(ParticleTypes.LARGE_SMOKE,
                caster.getX(), caster.getY(), caster.getZ(),
                80, 1, 1, 1, 0.1);
        world.playSound(null, caster.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_SCREAM,
                net.minecraft.sound.SoundCategory.PLAYERS, 1f, 0.5f);
    }
}
