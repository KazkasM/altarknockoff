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

public class WindMaceAbility {

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_WIND_MACE))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();

            int cooldown = mod.getConfig().getInt("wind_mace.cooldown", 15);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "wind_mace")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "wind_mace") + "s"), true);
                return ActionResult.FAIL;
            }

            mod.getCooldownManager().startCooldown(sp, "wind_mace", cooldown, "Cyclone Slam");
            launchAndSlam(sp);

            return ActionResult.SUCCESS;
        });
    }

    private static void launchAndSlam(ServerPlayerEntity player) {
        // Launch upward
        player.setVelocity(new Vec3d(0, 3.5, 0));

        FabricUtil.scheduleRepeating(0, 1, task -> {
            if (!player.isAlive()) { task.cancel(); return; }
            if (player.isOnGround()) {
                cycloneSlam(player);
                task.cancel();
            }
        });
    }

    private static void cycloneSlam(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        Vec3d pos = new Vec3d(player.getX(), player.getY(), player.getZ());
        double radius = 5.0;
        double damage = 16.0; // 8 hearts

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_BREEZE_WIND_BURST.value(),
                SoundCategory.PLAYERS, 1.5f, 0.8f);
        world.spawnParticles(ParticleTypes.CLOUD, pos.x, pos.y, pos.z,
                150, 2.5, 1.5, 2.5, 0.25);

        Box box = player.getBoundingBox().expand(radius);
        world.getEntitiesByClass(LivingEntity.class, box, e -> e != player).forEach(target -> {
            Vec3d knock = new Vec3d(target.getX(), target.getY(), target.getZ()).subtract(pos).normalize().multiply(1.4).add(0, 1.2, 0);
            target.setVelocity(knock);

            double newHp = target.getHealth() - (float) damage;
            if (newHp <= 0) target.setHealth(0);
            else target.setHealth((float) newHp);
        });
    }
}
