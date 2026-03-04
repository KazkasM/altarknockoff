package tsg.shadowblade.ability;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.FabricUtil;
import tsg.shadowblade.util.WeaponItems;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AssassinsGambitAbility {

    private static final Set<UUID> stealthed = new HashSet<>();

    public static void register() {
        // Activate stealth on shift+right-click
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_GAMBIT))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            UUID uuid = player.getUuid();
            var mod = ShadowBladeMod.getInstance();

            if (stealthed.contains(uuid)) return ActionResult.FAIL;

            if (mod.getCooldownManager().isOnCooldown(uuid, "gambit")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(uuid, "gambit") + "s"), true);
                return ActionResult.FAIL;
            }

            int cooldown = mod.getConfig().getInt("gambit.cooldown", 30);
            mod.getCooldownManager().startCooldown(sp, "gambit", cooldown, "Unseen Form");
            startStealth(sp);

            return ActionResult.SUCCESS;
        });

        // Ambush hit on attack while stealthed
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (!(entity instanceof LivingEntity target)) return ActionResult.PASS;

            UUID uuid = player.getUuid();
            if (!stealthed.contains(uuid)) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(Hand.MAIN_HAND);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_GAMBIT)) return ActionResult.PASS;

            // 8 true damage (16 HP)
            double newHp = target.getHealth() - 16;
            if (newHp <= 0) target.setHealth(0);
            else target.setHealth((float) newHp);

            target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 1));

            ServerWorld sw = (ServerWorld) world;
            sw.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
                    SoundCategory.PLAYERS, 1f, 0.6f);

            breakStealth((ServerPlayerEntity) player, true);

            return ActionResult.FAIL; // cancel normal damage, we applied manually
        });
    }

    private static void startStealth(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();
        stealthed.add(uuid);
        player.sendMessage(Text.literal("§8You fade into the shadows..."), false);
        player.setSilent(true);

        final int[] ticks = {200}; // 10 seconds

        FabricUtil.scheduleRepeating(0, 10, task -> {
            if (!player.isAlive() || !stealthed.contains(uuid)) {
                task.cancel();
                return;
            }
            if (ticks[0] <= 0) {
                breakStealth(player, false);
                task.cancel();
                return;
            }
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 20, 0, false, false, false));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20, 3, false, false, false));
            // Enforce silent/no sprinting
            player.setSilent(true);
            player.setSprinting(false);
            ticks[0] -= 10;
        });
    }

    private static void breakStealth(ServerPlayerEntity player, boolean ambush) {
        stealthed.remove(player.getUuid());
        player.removeStatusEffect(StatusEffects.INVISIBILITY);
        player.removeStatusEffect(StatusEffects.SPEED);
        player.setSilent(false);

        if (ambush)
            player.sendMessage(Text.literal("§cAmbush!"), false);
        else
            player.sendMessage(Text.literal("§7You step out of the shadows."), false);
    }

    public static boolean isStealthed(UUID uuid) {
        return stealthed.contains(uuid);
    }
}
