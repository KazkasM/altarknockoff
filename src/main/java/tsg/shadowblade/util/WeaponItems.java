package tsg.shadowblade.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Factory methods for all legendary weapon ItemStacks.
 * Fabric/Vanilla uses DataComponents (1.21+) for item meta.
 * Custom model data and weapon type detection is done via a custom NBT tag
 * "shadowblade.weapon_id" stored in the item's custom NBT data.
 */
public class WeaponItems {

    // Weapon IDs
    public static final int ID_NIGHTFALL      = 1;
    public static final int ID_WIND_MACE      = 2;
    public static final int ID_GAMBIT         = 3;
    public static final int ID_ZEPHYR         = 4;
    public static final int ID_FIREBRAND      = 5;
    public static final int ID_INFERNA        = 6;
    public static final int ID_RIPTIDE        = 7;
    public static final int ID_MONSOON        = 8;
    public static final int ID_LAMENT         = 9;
    public static final int ID_SCEPTER        = 10;
    public static final int ID_VOID_SOVEREIGN = 11;

    // -------------------------------------------------------

    public static ItemStack createNightfall() {
        ItemStack stack = new ItemStack(Items.DIAMOND_SWORD);
        applyMeta(stack, ID_NIGHTFALL, "§5§lNightfall Greatsword", List.of(
                "§7Forged from pure darkness.",
                "",
                "§5Shift Right Click §7→ Shadow Dash",
                "",
                "§7• Dash forward 30 blocks",
                "§7  while veiled."
        ));
        applyAttackStats(stack, 7.0, -2.4);
        return stack;
    }

    public static ItemStack createWindMace() {
        ItemStack stack = new ItemStack(Items.MACE);
        applyMeta(stack, ID_WIND_MACE, "§b§lWyndham Greathammer", List.of(
                "§7Forged within the heart",
                "§7of a raging tempest.",
                "",
                "§bShift Right Click §7→ Cyclone Slam",
                "",
                "§7• Launches user high in the air",
                "§7• Damage is dealt to enemies",
                "§7  who are near the base of the launch."
        ));
        return stack;
    }

    public static ItemStack createAssassinsGambit() {
        ItemStack stack = new ItemStack(Items.NETHERITE_SWORD);
        applyMeta(stack, ID_GAMBIT, "§8§lAssassin's Gambit", List.of(
                "§7A blade carried by those who walk unseen.",
                "",
                "§fShift Right Click §7→ Unseen Form",
                "§7• 10s Invisibility",
                "§7• Speed IV",
                "§7• Silent Movement",
                "",
                "§cFirst Hit:",
                "§7• 8 True Damage",
                "§7• Blindness"
        ));
        applyAttackStats(stack, 7.0, -2.4);
        return stack;
    }

    public static ItemStack createVerdantZephyr() {
        ItemStack stack = new ItemStack(Items.BOW);
        applyMeta(stack, ID_ZEPHYR, "§a§lVerdant Zephyr", List.of(
                "§7The bow of wandering gales.",
                "",
                "§aShift Right Click §7→ Echo of the Valley",
                "",
                "§7• Fires 7 wind arrows",
                "§7• 3 Hearts Total True Damage"
        ));
        return stack;
    }

    public static ItemStack createFirebrand() {
        ItemStack stack = new ItemStack(Items.NETHERITE_AXE);
        applyMeta(stack, ID_FIREBRAND, "§c§lFirebrand", List.of(
                "§7An axe forged in temperatures",
                "§7far too hot for normal circumstances.",
                "",
                "§cShift Right Click §7→ Ring of Fire",
                "",
                "§7• 4 Block Radius",
                "§7• 3 Hearts Damage",
                "§7• Burns enemies"
        ));
        applyAttackStats(stack, 8.0, -3.0);
        return stack;
    }

    public static ItemStack createInfernaCrossbow() {
        ItemStack stack = new ItemStack(Items.CROSSBOW);
        applyMeta(stack, ID_INFERNA, "§6§lInferna Crossbow", List.of(
                "§7Forged from volcanic wrath.",
                "",
                "§6Shift Right Click §7→ Hellstorm",
                "",
                "§7• 3 Massive Fireballs",
                "§7• 4 Hearts Damage",
                "§7• Leaves Magma Scar"
        ));
        return stack;
    }

    public static ItemStack createRiptideNeedle() {
        ItemStack stack = new ItemStack(Items.IRON_SWORD);
        applyMeta(stack, ID_RIPTIDE, "§b§lRiptide Needle", List.of(
                "§7A blade that flows like water.",
                "",
                "§bShift Right Click §7→ Flowing Strikes",
                "",
                "§7• Rapid Multi-Hit Slashes"
        ));
        applyAttackStats(stack, 7.0, -2.4);
        return stack;
    }

    public static ItemStack createMonsoon() {
        ItemStack stack = new ItemStack(Items.STONE_SWORD);
        applyMeta(stack, ID_MONSOON, "§3§lMonsoon", List.of(
                "§7A dagger born from the abyss.",
                "",
                "§bShift Right Click §7→ Flowing Step",
                "§7• Dash through enemies",
                "§7• Delayed water detonation"
        ));
        applyAttackStats(stack, 7.0, -2.4);
        return stack;
    }

    public static ItemStack createLament() {
        ItemStack stack = new ItemStack(Items.NETHERITE_HOE);
        applyMeta(stack, ID_LAMENT, "§8§lLament of the Nightmare", List.of(
                "§7A relic of frostbitten extinction.",
                "",
                "§fShift Right Click §7→ Deathblight",
                "",
                "§7• Expanding frost field",
                "§7• Wither & Freeze enemies",
                "§7• Healing reduced by 50%",
                "§7• Decay detonation",
                "",
                "§8Harvest of the Damned:",
                "§7• Heal on kill",
                "§7• Reduce cooldown"
        ));
        applyAttackStats(stack, 8.0, -2.4);
        return stack;
    }

    public static ItemStack createPerennialScepter() {
        ItemStack stack = new ItemStack(Items.BLAZE_ROD);
        applyMeta(stack, ID_SCEPTER, "§a§lPerennial Scepter", List.of(
                "§7A relic of eternal bloom.",
                "",
                "§aShift Right Click §7→ Flourish",
                "",
                "§7• Expanding life field",
                "§7• Resistance II",
                "§7• Cleanse poison & wither",
                "§7• Damages undead",
                "§7• Grows crops instantly"
        ));
        return stack;
    }

    public static ItemStack createVoidSovereign() {
        ItemStack stack = new ItemStack(Items.NETHERITE_SWORD);
        applyMeta(stack, ID_VOID_SOVEREIGN, "§0§lVoid Sovereign", List.of(
                "§5The absolute convergence of all legends.",
                "",
                "§7Passive: Void Dominion",
                "§7Shift + Right Click: Void Collapse",
                "§7Right Click: Abyssal Rift",
                "§7Shift + Left Click: Sovereign's Erasure"
        ));
        return stack;
    }

    // -------------------------------------------------------
    // Utility methods
    // -------------------------------------------------------

    /**
     * Override attack damage and speed via AttributeModifiers component.
     * damage: netherite sword = 8, netherite axe = 9
     * speed:  sword = -2.4 (1.6/s), axe = -3.0 (1.0/s)
     */
    private static void applyAttackStats(ItemStack stack, double damage, double speed) {
        var builder = AttributeModifiersComponent.builder();
        builder.add(
                EntityAttributes.ATTACK_DAMAGE,
                new EntityAttributeModifier(
                        Identifier.of("shadowblade", "weapon_damage"),
                        damage - 1.0, // base player damage is 1, so subtract 1
                        EntityAttributeModifier.Operation.ADD_VALUE
                ),
                AttributeModifierSlot.MAINHAND
        );
        builder.add(
                EntityAttributes.ATTACK_SPEED,
                new EntityAttributeModifier(
                        Identifier.of("shadowblade", "weapon_speed"),
                        speed,
                        EntityAttributeModifier.Operation.ADD_VALUE
                ),
                AttributeModifierSlot.MAINHAND
        );
        stack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build());
    }


    private static void applyMeta(ItemStack stack, int weaponId, String name, List<String> lore) {
        // Set display name
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));

        // Set lore
        List<Text> loreTexts = lore.stream().map(s -> (Text)Text.literal(s)).toList();
        stack.set(DataComponentTypes.LORE, new LoreComponent(loreTexts));

        // Set custom model data
        stack.set(DataComponentTypes.CUSTOM_MODEL_DATA, new net.minecraft.component.type.CustomModelDataComponent(
                java.util.List.of((float) weaponId),
                java.util.List.of(),
                java.util.List.of(),
                java.util.List.of()
        ));

        // Store weapon ID in custom NBT for reliable detection
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("shadowblade_id", weaponId);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    /**
     * Returns the shadowblade weapon ID of this item, or -1 if none.
     */
    public static int getWeaponId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1;
        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (data == null) return -1;
        NbtCompound nbt = data.copyNbt();
        return nbt.contains("shadowblade_id") ? nbt.getInt("shadowblade_id").orElse(-1) : -1;
    }

    public static boolean isWeapon(ItemStack stack, int id) {
        return getWeaponId(stack) == id;
    }

    public static boolean isLegendary(ItemStack stack) {
        int id = getWeaponId(stack);
        return id >= 1 && id <= 10;
    }
}