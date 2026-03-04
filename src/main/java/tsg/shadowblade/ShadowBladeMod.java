package tsg.shadowblade;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tsg.shadowblade.ability.*;
import tsg.shadowblade.command.*;
import tsg.shadowblade.manager.CooldownManager;
import tsg.shadowblade.manager.VoidQuestManager;
import tsg.shadowblade.util.WeaponItems;

public class ShadowBladeMod implements ModInitializer {

    public static final String MOD_ID = "shadowblade";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ShadowBladeMod instance;
    private static MinecraftServer server;

    private CooldownManager cooldownManager;
    private VoidQuestManager voidQuestManager;
    private ShadowBladeConfig config;

    @Override
    public void onInitialize() {
        instance = this;
        config = new ShadowBladeConfig();

        ServerLifecycleEvents.SERVER_STARTED.register(s -> {
            server = s;
            cooldownManager = new CooldownManager();
            voidQuestManager = new VoidQuestManager(config);
            LOGGER.info("ShadowBlade mod enabled successfully.");
        });

        // Register all ability event handlers
        ShadowDashAbility.register();
        WindMaceAbility.register();
        AssassinsGambitAbility.register();
        VerdantZephyrAbility.register();
        FirebrandAbility.register();
        InfernaCrossbowAbility.register();
        RiptideNeedleAbility.register();
        MonsoonAbility.register();
        DeathLamentAbility.register();
        PerennialScepterAbility.register();
        WeaponPassiveAbility.register();
        VoidSovereignAbility.register();
        VoidAltarAbility.register();
        AltarCraftingAbility.register();

        // Register tick events for passives
        ServerTickEvents.END_SERVER_TICK.register(WeaponPassiveAbility::onServerTick);

        // Register commands
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            ShadowBladeCommands.register(dispatcher);
        });

        LOGGER.info("ShadowBlade mod initialized.");
    }

    public static ShadowBladeMod getInstance() {
        return instance;
    }

    public static MinecraftServer getServer() {
        return server;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public VoidQuestManager getVoidQuestManager() {
        return voidQuestManager;
    }

    public ShadowBladeConfig getConfig() {
        return config;
    }
}
