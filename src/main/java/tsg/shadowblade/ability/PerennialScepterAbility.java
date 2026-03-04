package tsg.shadowblade.ability;
import net.minecraft.util.ActionResult;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.GrassBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.*;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import tsg.shadowblade.ShadowBladeMod;
import tsg.shadowblade.util.FabricUtil;
import tsg.shadowblade.util.WeaponItems;

import java.util.List;
import java.util.Random;

public class PerennialScepterAbility {

    private static final Random rand = new Random();
    private static final Block[] FLOWERS = {
            Blocks.DANDELION, Blocks.POPPY, Blocks.BLUE_ORCHID, Blocks.ALLIUM,
            Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY
    };

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;

            ItemStack item = player.getStackInHand(hand);
            if (!WeaponItems.isWeapon(item, WeaponItems.ID_SCEPTER))
                return ActionResult.PASS;

            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            var mod = ShadowBladeMod.getInstance();
            int cooldown = mod.getConfig().getInt("life.cooldown", 240);

            if (mod.getCooldownManager().isOnCooldown(player.getUuid(), "life")) {
                sp.sendMessage(Text.literal("§cCooldown: " +
                        mod.getCooldownManager().getRemaining(player.getUuid(), "life") + "s"), true);
                return ActionResult.FAIL;
            }

            mod.getCooldownManager().startCooldown(sp, "life", cooldown, "Flourish");
            startFlourish(sp, (ServerWorld) world);

            return ActionResult.SUCCESS;
        });
    }

    private static void startFlourish(ServerPlayerEntity player, ServerWorld world) {
        Vec3d center = new Vec3d(player.getX(), player.getY(), player.getZ());
        final int[] ticks = {0};
        final int[] radius = {2};

        FabricUtil.scheduleRepeating(0, 20, task -> {
            if (ticks[0] >= 15) { task.cancel(); return; }
            radius[0]++;
            int r = radius[0];

            // Grow crops + spread grass + flowers
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = BlockPos.ofFloored(center.x + x, center.y, center.z + z);
                    var state = world.getBlockState(pos);

                    // Instantly grow crops
                    if (state.getBlock() instanceof CropBlock crop) {
                        world.setBlockState(pos, crop.withAge(crop.getMaxAge()));
                    }

                    // Spread grass
                    if (state.isOf(Blocks.DIRT))
                        world.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState());

                    // Flowers on grass
                    if (state.isOf(Blocks.GRASS_BLOCK)) {
                        BlockPos above = pos.up();
                        if (world.getBlockState(above).isAir()) {
                            if (rand.nextDouble() < 0.35)
                                world.setBlockState(above, FLOWERS[rand.nextInt(FLOWERS.length)].getDefaultState());
                            else if (rand.nextDouble() < 0.6)
                                world.setBlockState(above, Blocks.SHORT_GRASS.getDefaultState());
                        }
                    }
                }
            }

            // Heal + cleanse players, damage undead
            Box box = new Box(center.x - r, center.y - r, center.z - r,
                    center.x + r, center.y + r, center.z + r);
            world.getEntitiesByClass(LivingEntity.class, box, e -> true).forEach(entity -> {
                if (entity instanceof ServerPlayerEntity p) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 2));
                    p.removeStatusEffect(StatusEffects.POISON);
                    p.removeStatusEffect(StatusEffects.WITHER);
                } else if (entity instanceof ZombieEntity || entity instanceof SkeletonEntity
                        || entity instanceof WitherSkeletonEntity || entity instanceof PhantomEntity
                        || entity instanceof DrownedEntity) {
                    entity.damage((ServerWorld)entity.getEntityWorld(), ((ServerWorld)entity.getEntityWorld()).getDamageSources().magic(), 2f);
                }
            });

            // Particles + sound
            world.spawnParticles(ParticleTypes.FALLING_NECTAR,
                    center.x, center.y + 1.5, center.z, 60, r, 1, r, 0.1);
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                    center.x, center.y, center.z, 100, r, 1, r, 0.1);
            world.playSound(null, BlockPos.ofFloored(center), SoundEvents.ENTITY_ALLAY_AMBIENT_WITH_ITEM,
                    SoundCategory.PLAYERS, 0.7f, 1.2f);

            ticks[0]++;
        });
    }
}
