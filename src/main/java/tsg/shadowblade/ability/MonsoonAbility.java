package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.FabricUtil;
import tsg.shadowblade.util.WeaponItems;

import java.util.HashSet;
import java.util.Set;

public class MonsoonAbility {

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_MONSOON))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();

            int cooldown = mod.getConfig().getInt("monsoon.cooldown", 25);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "monsoon")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "monsoon") + "s"), true);
                return ActionResult.FAIL;
            }

            boolean success = performDash(sp, (ServerWorld) world);
            if (success) mod.getCooldownManager().startCooldown(sp, "monsoon", cooldown, "Flowing Step");

            return success ? ActionResult.SUCCESS : ActionResult.FAIL;
        });
    }

    private static boolean performDash(ServerPlayerEntity player, ServerWorld world) {
        Vec3d start = new Vec3d(player.getX(), player.getY(), player.getZ());
        Vec3d direction = player.getRotationVec(1.0f).normalize();
        double maxDistance = 6.0, stepSize = 0.5;

        for (double i = 0; i <= maxDistance; i += stepSize) {
            Vec3d check = start.add(direction.multiply(i));
            BlockPos bp = BlockPos.ofFloored(check);
            if (world.getBlockState(bp).isSolid() || world.getBlockState(bp.up()).isSolid()) {
                player.sendMessage(Text.literal("§cYou cannot dash through walls."), false);
                return false;
            }
        }

        Set<LivingEntity> hitTargets = new HashSet<>();
        world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_TRIDENT_RIPTIDE_3.value(),
                SoundCategory.PLAYERS, 1f, 1f);

        for (double i = 0; i <= maxDistance; i += stepSize) {
            Vec3d point = start.add(direction.multiply(i));
            world.spawnParticles(ParticleTypes.SPLASH, point.x, point.y, point.z, 3, 0.1, 0.1, 0.1, 0);

            Box box = new Box(point.x - 0.8, point.y - 1, point.z - 0.8,
                    point.x + 0.8, point.y + 1, point.z + 0.8);
            world.getEntitiesByClass(LivingEntity.class, box, e -> e != player && !hitTargets.contains(e))
                    .forEach(target -> {
                        hitTargets.add(target);
                        markTarget(player, target, world);
                    });
        }

        Vec3d dest = start.add(direction.multiply(maxDistance));
        player.teleport((ServerWorld)player.getEntityWorld(), dest.x, dest.y, dest.z, java.util.Set.of(), player.getYaw(), player.getPitch(), false);
        return true;
    }

    private static void markTarget(ServerPlayerEntity caster, LivingEntity target, ServerWorld world) {
        target.setGlowing(true);
        FabricUtil.scheduleLater(40, () -> {
            target.setGlowing(false);
            if (!target.isDead()) detonate(caster, target, world);
        });
    }

    private static void detonate(ServerPlayerEntity caster, LivingEntity target, ServerWorld world) {
        world.spawnParticles(ParticleTypes.BUBBLE_POP,
                target.getX(), target.getY(), target.getZ(), 80, 0.5, 0.5, 0.5, 0.1);
        world.playSound(null, target.getBlockPos(), SoundEvents.BLOCK_CONDUIT_ATTACK_TARGET,
                SoundCategory.PLAYERS, 1f, 0.8f);

        double baseDamage = 10.0;
        var maxHealthAttr = target.getAttributeInstance(EntityAttributes.MAX_HEALTH);
        double maxHealth = maxHealthAttr != null ? maxHealthAttr.getValue() : 20.0;
        double missing = maxHealth - target.getHealth();
        double finalDamage = baseDamage + missing * 0.10;

        float newHp = target.getHealth() - (float) finalDamage;
        if (newHp <= 0) {
            target.setHealth(0);
            // Execution heal (4 hearts)
            var maxCasterHp = caster.getAttributeInstance(EntityAttributes.MAX_HEALTH);
            double max = maxCasterHp != null ? maxCasterHp.getValue() : 20.0;
            caster.setHealth((float) Math.min(caster.getHealth() + 8.0, max));
            world.spawnParticles(ParticleTypes.HEART,
                    caster.getX(), caster.getY() + 1, caster.getZ(), 10, 0.3, 0.3, 0.3, 0);
        } else {
            target.setHealth(newHp);
        }
    }
}
