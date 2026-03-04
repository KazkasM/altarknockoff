package tsg.shadowblade.manager;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks per-player ability cooldowns.
 * Boss bar cooldown display is done via action bar messages since Fabric
 * server-side doesn't have a BossBar API equivalent in base fabric-api without
 * extra mixins — we use action bar (overlay message) instead.
 */
public class CooldownManager {

    // key = "uuid:abilityId"  value = System.currentTimeMillis() end time
    private final Map<String, Long> cooldowns = new HashMap<>();

    private String key(UUID uuid, String ability) {
        return uuid + ":" + ability;
    }

    public boolean isOnCooldown(UUID uuid, String ability) {
        Long end = cooldowns.get(key(uuid, ability));
        if (end == null) return false;
        if (System.currentTimeMillis() >= end) {
            cooldowns.remove(key(uuid, ability));
            return false;
        }
        return true;
    }

    public long getRemaining(UUID uuid, String ability) {
        Long end = cooldowns.get(key(uuid, ability));
        if (end == null) return 0;
        return Math.max(0, (end - System.currentTimeMillis()) / 1000);
    }

    /**
     * Start a cooldown for a player.
     * Sends an action-bar message at the start; the WeaponPassiveAbility tick
     * handler will periodically remind the player of remaining time.
     */
    public void startCooldown(ServerPlayerEntity player, String ability, int seconds, String displayName) {
        String key = key(player.getUuid(), ability);
        cooldowns.put(key, System.currentTimeMillis() + seconds * 1000L);
        player.sendMessage(Text.literal("§b" + displayName + " §7— cooldown: §c" + seconds + "s"), true);
    }

    public void reduceCooldown(UUID uuid, String ability, int seconds) {
        String key = key(uuid, ability);
        if (cooldowns.containsKey(key)) {
            cooldowns.put(key, cooldowns.get(key) - seconds * 1000L);
        }
    }

    public void clearCooldown(UUID uuid, String ability) {
        cooldowns.remove(key(uuid, ability));
    }
}
