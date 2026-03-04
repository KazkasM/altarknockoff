package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.FabricUtil;
import tsg.shadowblade.util.WeaponItems;

import java.util.Random;

public class VerdantZephyrAbility {

    private static final String ZEPHYR_TAG = "shadowblade_zephyr";
    private static final Random rand = new Random();

    public static void register() {
        // Trigger on any right-click with the Zephyr bow
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_ZEPHYR))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();
            int cooldown = mod.getConfig().getInt("zephyr.cooldown", 20);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "zephyr")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "zephyr") + "s"), true);
                return ActionResult.FAIL;
            }

            mod.getCooldownManager().startCooldown(sp, "zephyr", cooldown, "Echo of the Valley");
            activateEcho(sp, (ServerWorld) world);

            return ActionResult.SUCCESS;
        });
    }

    private static void activateEcho(ServerPlayerEntity player, ServerWorld world) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_BREEZE_SHOOT,
                SoundCategory.PLAYERS, 1f, 1f);
        world.spawnParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY() + 1, player.getZ(),
                60, 0.6, 0.6, 0.6, 0.05);

        Vec3d baseDir = player.getRotationVec(1.0f);

        for (int i = 0; i < 7; i++) {
            ArrowEntity arrow = new ArrowEntity(world, player, ItemStack.EMPTY, ItemStack.EMPTY);

            Vec3d spread = new Vec3d(
                    (rand.nextDouble() - 0.5) * 0.4,
                    (rand.nextDouble() - 0.5) * 0.2,
                    (rand.nextDouble() - 0.5) * 0.4
            );

            Vec3d vel = baseDir.multiply(1.6).add(spread);
            arrow.setVelocity(vel.x, vel.y, vel.z, 1.0f, 0f);
            arrow.setCritical(false);
            arrow.pickupType = net.minecraft.entity.projectile.PersistentProjectileEntity.PickupPermission.DISALLOWED;

            world.spawnEntity(arrow);
            ZephyrArrowTracker.mark(arrow);

            // Auto-remove after 20 ticks
            FabricUtil.scheduleLater(20, () -> {
                if (!arrow.isRemoved()) arrow.discard();
            });
        }
    }

    public static boolean isZephyrArrow(ArrowEntity arrow) {
        return ZephyrArrowTracker.isMarked(arrow);
    }

    public static void onArrowHit(ArrowEntity arrow, LivingEntity target) {
        float trueDamage = 3.0f;
        float newHp = target.getHealth() - trueDamage;
        if (newHp <= 0) target.setHealth(0);
        else target.setHealth(newHp);
        arrow.discard();
    }
}
