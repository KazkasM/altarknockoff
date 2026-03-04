package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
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

import java.util.ArrayList;
import java.util.List;

public class FirebrandAbility {

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_FIREBRAND))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();
            int cooldown = mod.getConfig().getInt("firebrand.cooldown", 30);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "firebrand")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "firebrand") + "s"), true);
                return ActionResult.FAIL;
            }

            mod.getCooldownManager().startCooldown(sp, "firebrand", cooldown, "Ring of Fire");
            activateRing(sp, (ServerWorld) world);

            return ActionResult.SUCCESS;
        });
    }

    private static void activateRing(ServerPlayerEntity player, ServerWorld world) {
        Vec3d center = new Vec3d(player.getX(), player.getY(), player.getZ());
        double radius = 4.0;

        world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE,
                SoundCategory.PLAYERS, 1f, 1f);

        // Damage + fire nearby entities
        Box box = new Box(center.x - radius, center.y - 2, center.z - radius,
                center.x + radius, center.y + 2, center.z + radius);

        world.getEntitiesByClass(LivingEntity.class, box, e -> e != player).forEach(target -> {
            target.damage((ServerWorld)player.getEntityWorld(), ((ServerWorld)player.getEntityWorld()).getDamageSources().playerAttack(player), 6f); // 3 hearts
            target.setOnFireFor(5);

            Vec3d knock = new Vec3d(target.getX(), target.getY(), target.getZ()).subtract(center).normalize().multiply(0.6);
            target.setVelocity(knock);
        });

        igniteGround(world, center, radius);
    }

    private static void igniteGround(ServerWorld world, Vec3d center, double radius) {
        List<BlockPos> replacedPositions = new ArrayList<>();
        List<net.minecraft.block.BlockState> originalStates = new ArrayList<>();

        for (double x = -radius; x <= radius; x++) {
            for (double z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) continue;

                BlockPos pos = BlockPos.ofFloored(center.x + x, center.y - 1, center.z + z);
                var state = world.getBlockState(pos);

                if (state.isSolid()
                        && state.getBlock() != Blocks.BEDROCK
                        && state.getBlock() != Blocks.OBSIDIAN) {
                    replacedPositions.add(pos);
                    originalStates.add(state);
                    world.setBlockState(pos, Blocks.MAGMA_BLOCK.getDefaultState());
                }

                // Fire on top
                BlockPos above = pos.up();
                if (world.getBlockState(above).isAir()) {
                    world.setBlockState(above, Blocks.FIRE.getDefaultState());
                }
            }
        }

        // Revert after 5 seconds (100 ticks)
        FabricUtil.scheduleLater(100, () -> {
            for (int i = 0; i < replacedPositions.size(); i++) {
                world.setBlockState(replacedPositions.get(i), originalStates.get(i));
            }
            // Remove fire
            for (double x = -radius; x <= radius; x++) {
                for (double z = -radius; z <= radius; z++) {
                    if (x * x + z * z > radius * radius) continue;
                    BlockPos pos = BlockPos.ofFloored(center.x + x, center.y, center.z + z);
                    if (world.getBlockState(pos).getBlock() == Blocks.FIRE) {
                        world.setBlockState(pos, Blocks.AIR.getDefaultState());
                    }
                }
            }
        });
    }
}
