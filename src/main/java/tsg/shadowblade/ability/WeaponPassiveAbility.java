package tsg.shadowblade.ability;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import tsg.shadowblade.util.TaskScheduler;
import tsg.shadowblade.util.WeaponItems;

public class WeaponPassiveAbility {

    private static int tickCounter = 0;

    public static void register() {
        // Registration done via ServerTickEvents in main mod class
    }

    public static void onServerTick(MinecraftServer server) {
        TaskScheduler.INSTANCE.tick();

        tickCounter++;
        if (tickCounter % 20 != 0) return;

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            var item = player.getMainHandStack();
            int model = WeaponItems.getWeaponId(item);

            switch (model) {
                case WeaponItems.ID_ZEPHYR    -> giveEffect(player, StatusEffects.SPEED, 1);
                case WeaponItems.ID_WIND_MACE -> giveEffect(player, StatusEffects.SPEED, 1);
                case WeaponItems.ID_MONSOON   -> {
                    giveEffect(player, StatusEffects.WATER_BREATHING, 0);
                    giveEffect(player, StatusEffects.DOLPHINS_GRACE, 0);
                }
                case WeaponItems.ID_RIPTIDE   -> {
                    giveEffect(player, StatusEffects.WATER_BREATHING, 0);
                    giveEffect(player, StatusEffects.DOLPHINS_GRACE, 0);
                }
                case WeaponItems.ID_INFERNA   -> giveEffect(player, StatusEffects.FIRE_RESISTANCE, 0);
                case WeaponItems.ID_LAMENT    -> giveEffect(player, StatusEffects.STRENGTH, 1);
                case WeaponItems.ID_FIREBRAND -> giveEffect(player, StatusEffects.FIRE_RESISTANCE, 0);
                case WeaponItems.ID_SCEPTER   -> giveEffect(player, StatusEffects.RESISTANCE, 0);
            }
        }
    }

    private static void giveEffect(ServerPlayerEntity player, RegistryEntry<StatusEffect> effect, int amplifier) {
        player.addStatusEffect(new StatusEffectInstance(effect, 40, amplifier, false, false, false));
    }
}
