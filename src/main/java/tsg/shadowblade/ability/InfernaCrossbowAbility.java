package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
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

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class InfernaCrossbowAbility {

    // Track our custom fireballs
    private static final Set<SmallFireballEntity> infernaFireballs =
            Collections.newSetFromMap(new WeakHashMap<>());

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_INFERNA))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();
            int cooldown = mod.getConfig().getInt("inferna.cooldown", 25);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "inferna")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "inferna") + "s"), true);
                return ActionResult.FAIL;
            }

            mod.getCooldownManager().startCooldown(sp, "inferna", cooldown, "Hellstorm");
            shootTripleFireballs(sp, (ServerWorld) world);

            return ActionResult.SUCCESS;
        });
    }

    private static void shootTripleFireballs(ServerPlayerEntity player, ServerWorld world) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT,
                SoundCategory.PLAYERS, 1f, 0.9f);

        Vec3d dir = player.getRotationVec(1.0f);

        for (int i = -1; i <= 1; i++) {
            double angle = Math.toRadians(i * 10);
            double cos = Math.cos(angle), sin = Math.sin(angle);
            Vec3d rotated = new Vec3d(
                    dir.x * cos - dir.z * sin,
                    dir.y,
                    dir.x * sin + dir.z * cos
            ).normalize().multiply(1.6);

            SmallFireballEntity fireball = new SmallFireballEntity(net.minecraft.entity.EntityType.SMALL_FIREBALL, world);
            fireball.setPosition(player.getX(), player.getEyeY(), player.getZ());
            fireball.setVelocity(rotated.x, rotated.y, rotated.z);
            world.spawnEntity(fireball);
            infernaFireballs.add(fireball);
        }
    }

    public static boolean isInfernaFireball(SmallFireballEntity fireball) {
        return infernaFireballs.contains(fireball);
    }

    public static void onFireballHit(SmallFireballEntity fireball, ServerWorld world) {
        Vec3d loc = new Vec3d(fireball.getX(), fireball.getY(), fireball.getZ());

        world.spawnParticles(ParticleTypes.FLAME, loc.x, loc.y, loc.z,
                100, 1, 1, 1, 0.1);
        world.playSound(null, fireball.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE,
                SoundCategory.PLAYERS, 1f, 0.8f);

        double radius = 3.0;
        double damage = 16.0; // 8 hearts per fireball

        Box box = new Box(loc.x - radius, loc.y - radius, loc.z - radius,
                loc.x + radius, loc.y + radius, loc.z + radius);

        world.getEntitiesByClass(LivingEntity.class, box, e -> true).forEach(target -> {
            float newHp = target.getHealth() - (float) damage;
            if (newHp <= 0) target.setHealth(0);
            else target.setHealth(newHp);
        });

        createMagmaScar(world, loc);
        fireball.discard();
    }

    private static void createMagmaScar(ServerWorld world, Vec3d center) {
        int radius = 2;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                BlockPos pos = BlockPos.ofFloored(center.x + x, center.y - 1, center.z + z);
                if (pos.toCenterPos().distanceTo(center) <= radius && world.getBlockState(pos).isSolid()) {
                    var original = world.getBlockState(pos);
                    world.setBlockState(pos, Blocks.MAGMA_BLOCK.getDefaultState());
                    FabricUtil.scheduleLater(100, () -> {
                        if (world.getBlockState(pos).getBlock() == Blocks.MAGMA_BLOCK)
                            world.setBlockState(pos, original);
                    });
                }
            }
        }
    }
}
