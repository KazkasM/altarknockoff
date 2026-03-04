package tsg.shadowblade.ability;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import tsg.shadowblade.ShadowBladeMod;

public class VoidAltarAbility {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient()) return ActionResult.PASS;

            BlockPos pos = hitResult.getBlockPos();
            if (!world.getBlockState(pos).isOf(Blocks.DRAGON_EGG)) return ActionResult.PASS;

            // Must be in The End
            if (world.getRegistryKey() == net.minecraft.world.World.NETHER) return ActionResult.PASS; // Nether guard
            if (!world.getRegistryKey().equals(World.END)) {
                player.sendMessage(Text.literal("§cThe Void only responds within The End."), false);
                return ActionResult.FAIL;
            }

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();

            if (mod.getConfig().getBoolean("void_ascension.unlocked", false)) {
                sp.sendMessage(Text.literal("§5The Void Ascension has already been completed."), false);
                return ActionResult.FAIL;
            }

            if (!mod.getVoidQuestManager().allTenCrafted()) {
                sp.sendMessage(Text.literal("§cAll 10 Legendary Weapons must be forged before awakening the Void."), false);
                return ActionResult.FAIL;
            }

            mod.getConfig().set("void_ascension.active", true);
            mod.getConfig().set("void_ascension.stage", 1);
            mod.getConfig().save();

            world.getServer().getPlayerManager().broadcast(
                    Text.literal("§5§lThe Void Dragon stirs..."), false);

            return ActionResult.SUCCESS;
        });
    }
}
