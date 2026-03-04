package tsg.shadowblade.ability;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.*;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.WeaponItems;

/**
 * Handles all altar-based weapon crafting interactions.
 * Each weapon has a specific altar block the player right-clicks
 * while holding the required ingredients.
 *
 * Altar map (matching original plugin):
 *  Nightfall Greatsword  — Crying Obsidian (Shadow Forge)
 *  Wyndham Greathammer   — Lightning Rod
 *  Assassin's Gambit     — Chiseled Stone Bricks
 *  Verdant Zephyr        — Moss Stone
 *  Firebrand             — Nether Brick Fence (Fortress)
 *  Inferna Crossbow      — Nether Wart Block
 *  Riptide Needle        — Blue Ice
 *  Monsoon               — Dark Prismarine
 *  Lament of Nightmare   — Soul Sand
 *  Perennial Scepter     — Moss Block
 */
public class AltarCraftingAbility {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (!(player instanceof ServerPlayerEntity sp)) return ActionResult.PASS;

            BlockPos pos = hitResult.getBlockPos();
            Block block = world.getBlockState(pos).getBlock();
            ItemStack held = sp.getMainHandStack();

            if (block == Blocks.CRYING_OBSIDIAN) return tryCraftNightfall(sp, (ServerWorld) world, held);
            if (block == Blocks.LIGHTNING_ROD) return tryCraftWindMace(sp, (ServerWorld) world, held);
            if (block == Blocks.CHISELED_STONE_BRICKS) return tryCraftGambit(sp, (ServerWorld) world, held);
            if (block == Blocks.MOSSY_COBBLESTONE) return tryCraftZephyr(sp, (ServerWorld) world, held);
            if (block == Blocks.NETHER_BRICK_FENCE) return tryCraftFirebrand(sp, (ServerWorld) world, held);
            if (block == Blocks.NETHER_WART_BLOCK) return tryCraftInferna(sp, (ServerWorld) world, held);
            if (block == Blocks.BLUE_ICE) return tryCraftRiptide(sp, (ServerWorld) world, held);
            if (block == Blocks.DARK_PRISMARINE) return tryCraftMonsoon(sp, (ServerWorld) world, held);
            if (block == Blocks.SOUL_SAND) return tryCraftLament(sp, (ServerWorld) world, held);
            if (block == Blocks.MOSS_BLOCK) return tryCraftScepter(sp, (ServerWorld) world, held);
            return ActionResult.PASS;
        });
    }

    // ---- Nightfall Greatsword: Diamond Sword + 4 Crying Obsidian ----
    private static ActionResult tryCraftNightfall(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.DIAMOND_SWORD) return ActionResult.PASS;
        if (!hasItems(p, Items.CRYING_OBSIDIAN, 4)) {
            p.sendMessage(Text.literal("§cYou need a Diamond Sword and 4 Crying Obsidian."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.DIAMOND_SWORD, 1);
        consumeItem(p, Items.CRYING_OBSIDIAN, 4);
        forge(p, w, WeaponItems.createNightfall(), "shadow_blade", "§5§lNightfall Greatsword");
        return ActionResult.SUCCESS;
    }

    // ---- Wyndham Greathammer: Mace + 4 Breeze Rods ----
    private static ActionResult tryCraftWindMace(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.MACE) return ActionResult.PASS;
        if (!hasItems(p, Items.BREEZE_ROD, 4)) {
            p.sendMessage(Text.literal("§cYou need a Mace and 4 Breeze Rods."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.MACE, 1);
        consumeItem(p, Items.BREEZE_ROD, 4);
        forge(p, w, WeaponItems.createWindMace(), "wind_mace", "§b§lWyndham Greathammer");
        return ActionResult.SUCCESS;
    }

    // ---- Assassin's Gambit: Netherite Sword + 8 Phantom Membranes ----
    private static ActionResult tryCraftGambit(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.NETHERITE_SWORD) return ActionResult.PASS;
        if (!hasItems(p, Items.PHANTOM_MEMBRANE, 8)) {
            p.sendMessage(Text.literal("§cYou need a Netherite Sword and 8 Phantom Membranes."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.NETHERITE_SWORD, 1);
        consumeItem(p, Items.PHANTOM_MEMBRANE, 8);
        forge(p, w, WeaponItems.createAssassinsGambit(), "gambit", "§8§lAssassin's Gambit");
        return ActionResult.SUCCESS;
    }

    // ---- Verdant Zephyr: Bow + 16 Feathers ----
    private static ActionResult tryCraftZephyr(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.BOW) return ActionResult.PASS;
        if (!hasItems(p, Items.FEATHER, 16)) {
            p.sendMessage(Text.literal("§cYou need a Bow and 16 Feathers."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.BOW, 1);
        consumeItem(p, Items.FEATHER, 16);
        forge(p, w, WeaponItems.createVerdantZephyr(), "zephyr", "§a§lVerdant Zephyr");
        return ActionResult.SUCCESS;
    }

    // ---- Firebrand: Netherite Axe + 8 Magma Cream ----
    private static ActionResult tryCraftFirebrand(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.NETHERITE_AXE) return ActionResult.PASS;
        if (!hasItems(p, Items.MAGMA_CREAM, 8)) {
            p.sendMessage(Text.literal("§cYou need a Netherite Axe and 8 Magma Cream."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.NETHERITE_AXE, 1);
        consumeItem(p, Items.MAGMA_CREAM, 8);
        forge(p, w, WeaponItems.createFirebrand(), "firebrand", "§c§lFirebrand");
        return ActionResult.SUCCESS;
    }

    // ---- Inferna Crossbow: Crossbow + 8 Blaze Powder ----
    private static ActionResult tryCraftInferna(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.CROSSBOW) return ActionResult.PASS;
        if (!hasItems(p, Items.BLAZE_POWDER, 8)) {
            p.sendMessage(Text.literal("§cYou need a Crossbow and 8 Blaze Powder."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.CROSSBOW, 1);
        consumeItem(p, Items.BLAZE_POWDER, 8);
        forge(p, w, WeaponItems.createInfernaCrossbow(), "inferna", "§6§lInferna Crossbow");
        return ActionResult.SUCCESS;
    }

    // ---- Riptide Needle: Iron Sword + 8 Prismarine Shards ----
    private static ActionResult tryCraftRiptide(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.IRON_SWORD) return ActionResult.PASS;
        if (!hasItems(p, Items.PRISMARINE_SHARD, 8)) {
            p.sendMessage(Text.literal("§cYou need an Iron Sword and 8 Prismarine Shards."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.IRON_SWORD, 1);
        consumeItem(p, Items.PRISMARINE_SHARD, 8);
        forge(p, w, WeaponItems.createRiptideNeedle(), "riptide", "§b§lRiptide Needle");
        return ActionResult.SUCCESS;
    }

    // ---- Monsoon: Stone Sword + 8 Nautilus Shells ----
    private static ActionResult tryCraftMonsoon(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.STONE_SWORD) return ActionResult.PASS;
        if (!hasItems(p, Items.NAUTILUS_SHELL, 8)) {
            p.sendMessage(Text.literal("§cYou need a Stone Sword and 8 Nautilus Shells."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.STONE_SWORD, 1);
        consumeItem(p, Items.NAUTILUS_SHELL, 8);
        forge(p, w, WeaponItems.createMonsoon(), "monsoon", "§3§lMonsoon");
        return ActionResult.SUCCESS;
    }

    // ---- Lament of the Nightmare: Netherite Hoe + 8 Wither Rose ----
    private static ActionResult tryCraftLament(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.NETHERITE_HOE) return ActionResult.PASS;
        if (!hasItems(p, Items.WITHER_ROSE, 8)) {
            p.sendMessage(Text.literal("§cYou need a Netherite Hoe and 8 Wither Roses."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.NETHERITE_HOE, 1);
        consumeItem(p, Items.WITHER_ROSE, 8);
        forge(p, w, WeaponItems.createLament(), "lament", "§8§lLament of the Nightmare");
        return ActionResult.SUCCESS;
    }

    // ---- Perennial Scepter: Blaze Rod + 8 Spore Blossoms ----
    private static ActionResult tryCraftScepter(ServerPlayerEntity p, ServerWorld w, ItemStack held) {
        if (held.getItem() != Items.BLAZE_ROD) return ActionResult.PASS;
        if (!hasItems(p, Items.SPORE_BLOSSOM, 8)) {
            p.sendMessage(Text.literal("§cYou need a Blaze Rod and 8 Spore Blossoms."), false);
            return ActionResult.FAIL;
        }
        consumeItem(p, Items.BLAZE_ROD, 1);
        consumeItem(p, Items.SPORE_BLOSSOM, 8);
        forge(p, w, WeaponItems.createPerennialScepter(), "life", "§a§lPerennial Scepter");
        return ActionResult.SUCCESS;
    }

    // ---- Helpers ----

    private static boolean hasItems(ServerPlayerEntity p, net.minecraft.item.Item item, int count) {
        int found = 0;
        for (int _i = 0; _i < p.getInventory().size(); _i++) { var stack = p.getInventory().getStack(_i);
            if (stack.getItem() == item) found += stack.getCount();
        }
        return found >= count;
    }

    private static void consumeItem(ServerPlayerEntity p, net.minecraft.item.Item item, int count) {
        p.getInventory().remove(s -> s.getItem() == item, count, p.playerScreenHandler.getCraftingInput());
    }

    private static void forge(ServerPlayerEntity p, ServerWorld w, ItemStack result,
                              String configKey, String displayName) {
        p.getInventory().insertStack(result);
        ShadowBladeMod.getInstance().getConfig().set(configKey + ".crafted", true);
        ShadowBladeMod.getInstance().getConfig().save();

        w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_ANVIL_USE, SoundCategory.PLAYERS, 1f, 1f);

        // Broadcast legendary forge to all players
        w.getServer().getPlayerManager().getPlayerList().forEach(online -> {
            online.sendMessage(Text.literal(""), false);
            online.sendMessage(Text.literal("§6§l⚔ LEGENDARY FORGE ⚔"), false);
            online.sendMessage(Text.literal("§f" + p.getName().getString() +
                    " §7has forged " + displayName + "§7."), false);
            online.sendMessage(Text.literal(""), false);
        });
    }
}
