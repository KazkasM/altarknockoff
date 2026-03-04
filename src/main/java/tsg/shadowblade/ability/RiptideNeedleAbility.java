package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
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

public class RiptideNeedleAbility {

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_RIPTIDE))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();
            int cooldown = mod.getConfig().getInt("riptide.cooldown", 20);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "riptide")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "riptide") + "s"), true);
                return ActionResult.FAIL;
            }

            mod.getCooldownManager().startCooldown(sp, "riptide", cooldown, "Flowing Strikes");
            activate(sp, (ServerWorld) world);

            return ActionResult.SUCCESS;
        });
    }

    private static void activate(ServerPlayerEntity player, ServerWorld world) {
        Vec3d direction = player.getRotationVec(1.0f).normalize();
        final int[] hits = {10};

        FabricUtil.scheduleRepeating(0, 1, task -> {
            if (hits[0] <= 0 || !player.isAlive()) { task.cancel(); return; }

            Vec3d center = new Vec3d(player.getX(), player.getY(), player.getZ()).add(direction.multiply(2)).add(0, 1, 0);
            Box box = new Box(center.x - 2, center.y - 2, center.z - 2,
                    center.x + 2, center.y + 2, center.z + 2);

            world.getEntitiesByClass(LivingEntity.class, box, e -> e != player).forEach(target -> {
                float newHp = target.getHealth() - 1.0f;
                if (newHp <= 0) target.setHealth(0);
                else target.setHealth(newHp);
            });

            world.spawnParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z, 6, 0, 0, 0, 0);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
                    SoundCategory.PLAYERS, 0.7f, 1.8f);

            hits[0]--;
        });
    }
}
