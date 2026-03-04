package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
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

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class DeathLamentAbility {

    // Tracks entities with decay stacks for the anti-heal and harvest effects
    public static final Map<UUID, Integer> decayStacks = new HashMap<>();

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_LAMENT))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();

            int cooldown = mod.getConfig().getInt("lament.cooldown", 45);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "lament")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "lament") + "s"), true);
                return ActionResult.FAIL;
            }

            mod.getCooldownManager().startCooldown(sp, "lament", cooldown, "Deathblight");
            startField(sp, (ServerWorld) world);

            return ActionResult.SUCCESS;
        });

        // Harvest of the Damned — heal on kill
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register(DeathLamentAbility::onKill);
    }

    private static void onKill(net.minecraft.server.world.ServerWorld world2, net.minecraft.entity.Entity entity2, net.minecraft.entity.LivingEntity killedEntity2, net.minecraft.entity.damage.DamageSource damageSource2) {
            if (!(entity2 instanceof ServerPlayerEntity killer)) return;
            if (!(killedEntity2 instanceof LivingEntity dead)) return;
            UUID id = dead.getUuid();
            if (!decayStacks.containsKey(id)) return;

            var maxHpAttr = killer.getAttributeInstance(EntityAttributes.MAX_HEALTH);
            double maxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;
            killer.setHealth((float) Math.min(killer.getHealth() + 4.0, maxHp));

            ShadowBladeMod.getInstance().getCooldownManager()
                    .reduceCooldown(killer.getUuid(), "lament", 3);

            world2.spawnParticles(ParticleTypes.SOUL,
                    killer.getX(), killer.getY() + 1, killer.getZ(), 30, 0.4, 0.4, 0.4, 0.0);
            decayStacks.remove(id);
    }

    private static void startField(ServerPlayerEntity caster, ServerWorld world) {
        world.playSound(null, caster.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN,
                SoundCategory.PLAYERS, 1f, 0.5f);

        final double[] radius = {2.0};
        final double maxRadius = 15.0, growth = 0.6;
        final int[] ticks = {0};
        final int maxTicks = 300;

        FabricUtil.scheduleRepeating(0, 10, task -> {
            if (!caster.isAlive() || ticks[0] >= maxTicks) { task.cancel(); return; }

            Vec3d center = new Vec3d(caster.getX(), caster.getY(), caster.getZ());
            spawnParticles(world, center, radius[0]);

            Box box = new Box(center.x - radius[0], center.y - 4, center.z - radius[0],
                    center.x + radius[0], center.y + 4, center.z + radius[0]);

            world.getEntitiesByClass(LivingEntity.class, box, e -> e != caster).forEach(target -> {
                applyDecay(target, world);
            });

            if (radius[0] < maxRadius) radius[0] += growth;
            ticks[0] += 10;
        });
    }

    private static void applyDecay(LivingEntity target, ServerWorld world) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 40, 1));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 2));
        target.setFrozenTicks(100);

        UUID id = target.getUuid();
        int stacks = decayStacks.getOrDefault(id, 0) + 1;
        decayStacks.put(id, stacks);

        if (stacks >= 5) {
            float newHp = target.getHealth() - 10;
            if (newHp <= 0) target.setHealth(0);
            else target.setHealth(newHp);
            world.playSound(null, target.getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK,
                    SoundCategory.PLAYERS, 1f, 0.7f);
            decayStacks.put(id, 0);
        }
    }

    private static void spawnParticles(ServerWorld world, Vec3d center, double radius) {
        for (double angle = 0; angle < 360; angle += 10) {
            double x = radius * Math.cos(Math.toRadians(angle));
            double z = radius * Math.sin(Math.toRadians(angle));
            ((ServerWorld)world).spawnParticles(ParticleTypes.SOUL, center.x + x, center.y + 0.1, center.z + z, 1, 0, 0, 0, 0);
            world.spawnParticles(ParticleTypes.SNOWFLAKE, center.x + x, center.y + 0.1, center.z + z, 1, 0, 0, 0, 0);
        }
    }
}
