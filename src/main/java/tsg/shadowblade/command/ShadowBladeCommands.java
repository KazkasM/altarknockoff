package tsg.shadowblade.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.WeaponItems;

import static net.minecraft.server.command.CommandManager.literal;
import static net.minecraft.server.command.CommandManager.argument;

/**
 * All admin commands consolidated.
 * /shadowblade give <weapon> [player]
 * /shadowblade reset <weapon>   -- clears crafted flag
 * /shadowblade status           -- show all weapon crafted states
 */
public class ShadowBladeCommands {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
            literal("shadowblade")
                .requires(src -> true)
                .then(literal("give")
                    .then(argument("weapon", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            for (String w : WEAPONS) builder.suggest(w);
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            ServerCommandSource src = ctx.getSource();
                            ServerPlayerEntity target = src.getPlayerOrThrow();
                            String weapon = StringArgumentType.getString(ctx, "weapon");
                            giveWeapon(target, weapon, src);
                            return 1;
                        })
                    )
                )
                .then(literal("reset")
                    .then(argument("weapon", StringArgumentType.word())
                        .executes(ctx -> {
                            String weapon = StringArgumentType.getString(ctx, "weapon");
                            resetWeapon(weapon, ctx.getSource());
                            return 1;
                        })
                    )
                )
                .then(literal("status")
                    .executes(ctx -> {
                        showStatus(ctx.getSource());
                        return 1;
                    })
                )
                .then(literal("voidstage")
                    .then(argument("stage", StringArgumentType.word())
                        .executes(ctx -> {
                            int stage = Integer.parseInt(StringArgumentType.getString(ctx, "stage"));
                            ShadowBladeMod.getInstance().getVoidQuestManager().setStage(stage);
                            ctx.getSource().sendFeedback(() -> Text.literal("§5Void stage set to " + stage), true);
                            return 1;
                        })
                    )
                )
        );

        // Shorthand give commands
        for (String weapon : WEAPONS) {
            final String w = weapon;
            dispatcher.register(
                literal(w)
                    .requires(src -> true)
                    .executes(ctx -> {
                        giveWeapon(ctx.getSource().getPlayerOrThrow(), w, ctx.getSource());
                        return 1;
                    })
            );
        }
    }

    private static final String[] WEAPONS = {
        "nightfall", "windmace", "gambit", "zephyr", "firebrand",
        "inferna", "riptide", "monsoon", "lament", "scepter", "voidsovereign"
    };

    private static void giveWeapon(ServerPlayerEntity player, String weapon, ServerCommandSource src) {
        var item = switch (weapon.toLowerCase()) {
            case "nightfall", "shadowblade" -> WeaponItems.createNightfall();
            case "windmace", "wind_mace" -> WeaponItems.createWindMace();
            case "gambit" -> WeaponItems.createAssassinsGambit();
            case "zephyr" -> WeaponItems.createVerdantZephyr();
            case "firebrand" -> WeaponItems.createFirebrand();
            case "inferna" -> WeaponItems.createInfernaCrossbow();
            case "riptide" -> WeaponItems.createRiptideNeedle();
            case "monsoon" -> WeaponItems.createMonsoon();
            case "lament" -> WeaponItems.createLament();
            case "scepter", "life" -> WeaponItems.createPerennialScepter();
            case "voidsovereign", "void" -> WeaponItems.createVoidSovereign();
            default -> null;
        };

        if (item == null) {
            src.sendError(Text.literal("§cUnknown weapon: " + weapon));
            return;
        }

        player.getInventory().insertStack(item);
        src.sendFeedback(() -> Text.literal("§aGave §f" + weapon + " §ato §f" + player.getName().getString()), true);
    }

    private static void resetWeapon(String weapon, ServerCommandSource src) {
        String key = switch (weapon.toLowerCase()) {
            case "nightfall", "shadowblade" -> "shadow_blade";
            case "windmace" -> "wind_mace";
            case "gambit" -> "gambit";
            case "zephyr" -> "zephyr";
            case "firebrand" -> "firebrand";
            case "inferna" -> "inferna";
            case "riptide" -> "riptide";
            case "monsoon" -> "monsoon";
            case "lament" -> "lament";
            case "scepter", "life" -> "life";
            default -> null;
        };

        if (key == null) { src.sendError(Text.literal("§cUnknown weapon.")); return; }
        ShadowBladeMod.getInstance().getConfig().set(key + ".crafted", false);
        ShadowBladeMod.getInstance().getConfig().save();
        src.sendFeedback(() -> Text.literal("§aReset crafted flag for " + key), true);
    }

    private static void showStatus(ServerCommandSource src) {
        var config = ShadowBladeMod.getInstance().getConfig();
        String[] keys = {"shadow_blade","wind_mace","gambit","zephyr","firebrand",
                "inferna","riptide","monsoon","lament","life"};
        StringBuilder sb = new StringBuilder("§6Weapon Status:\n");
        for (String k : keys) {
            boolean crafted = config.getBoolean(k + ".crafted", false);
            sb.append("  §7").append(k).append(": ").append(crafted ? "§aCrafted" : "§cNot Crafted").append("\n");
        }
        src.sendFeedback(() -> Text.literal(sb.toString()), false);
    }
}
