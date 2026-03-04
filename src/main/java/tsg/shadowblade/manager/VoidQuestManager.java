package tsg.shadowblade.manager;

import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.ShadowBladeConfig;

public class VoidQuestManager {

    private final ShadowBladeConfig config;

    public VoidQuestManager(ShadowBladeConfig config) {
        this.config = config;
    }

    public int getStage() {
        return config.getInt("void_ascension.stage", 0);
    }

    public void setStage(int stage) {
        config.set("void_ascension.stage", stage);
        config.save();
    }

    public void advanceStage() {
        int next = getStage() + 1;
        setStage(next);
        if (ShadowBladeMod.getServer() != null) {
            ShadowBladeMod.getServer().getPlayerManager().broadcast(
                    Text.literal("§5§lVoid Ascension → Stage " + next), false);
        }
    }

    public void checkProgress() {
        switch (getStage()) {
            case 1 -> { if (config.getInt("void_ascension.endermen_killed",0) >= 150) advanceStage(); }
            case 3 -> { if (config.getInt("void_ascension.withers_killed",0) >= 1) advanceStage(); }
            case 4 -> { if (config.getDouble("void_ascension.travel_distance",0) >= 10000) advanceStage(); }
            case 6 -> { if (config.getInt("void_ascension.shulkers_killed",0) >= 20) advanceStage(); }
            case 7 -> { if (config.getInt("void_ascension.total_hostile_kills",0) >= 300) advanceStage(); }
            case 8 -> { if (config.getInt("void_ascension.crystals_placed",0) >= 20) advanceStage(); }
        }
    }

    public void addEndermanKill() {
        if (getStage() != 1) return;
        int v = config.getInt("void_ascension.endermen_killed",0) + 1;
        config.set("void_ascension.endermen_killed", v);
        config.save();
        checkProgress();
    }

    public void addWitherKill() {
        if (getStage() != 3) return;
        int v = config.getInt("void_ascension.withers_killed",0) + 1;
        config.set("void_ascension.withers_killed", v);
        config.save();
        checkProgress();
    }

    public void addTravel(double distance) {
        if (getStage() != 4) return;
        double v = config.getDouble("void_ascension.travel_distance",0) + distance;
        config.set("void_ascension.travel_distance", v);
        config.save();
        checkProgress();
    }

    public void addShulkerKill() {
        if (getStage() != 6) return;
        int v = config.getInt("void_ascension.shulkers_killed",0) + 1;
        config.set("void_ascension.shulkers_killed", v);
        config.save();
        checkProgress();
    }

    public void addHostileKill() {
        if (getStage() != 7) return;
        int v = config.getInt("void_ascension.total_hostile_kills",0) + 1;
        config.set("void_ascension.total_hostile_kills", v);
        config.save();
        checkProgress();
    }

    public void addCrystalPlaced() {
        if (getStage() != 8) return;
        int v = config.getInt("void_ascension.crystals_placed",0) + 1;
        config.set("void_ascension.crystals_placed", v);
        config.save();
        checkProgress();
    }

    public boolean allTenCrafted() {
        String[] keys = {"shadow_blade","wind_mace","gambit","zephyr","firebrand",
                "inferna","riptide","monsoon","lament","life"};
        for (String k : keys) {
            if (!config.getBoolean(k + ".crafted", false)) return false;
        }
        return true;
    }
}
