package com.iroplisk.project3.inventory;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public enum Project3ArmorMaterials implements ArmorMaterial {
    ESSENTIA("essentia", new int[]{5, 8, 10, 5}, 20, 4.0f, 0.15f),
    KINETIC("kinetic", new int[]{6, 9, 11, 6}, 25, 5.0f, 0.2f),
    TEMPORAL("temporal", new int[]{8, 11, 13, 8}, 30, 6.0f, 0.4f);

    private final String name;
    private final int[] protection;
    private final int enchantability;
    private final float toughness;
    private final float knockbackResistance;

    Project3ArmorMaterials(String name, int[] protection, int enchantability, float toughness, float knockbackResistance) {
        this.name = name;
        this.protection = protection;
        this.enchantability = enchantability;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
    }

    private static int index(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> 0;
            case LEGGINGS -> 1;
            case CHESTPLATE -> 2;
            case HELMET -> 3;
        };
    }

    @Override public int getDurability(ArmorItem.Type type) { return 0; }   // 0 = indestructible
    @Override public int getProtection(ArmorItem.Type type) { return protection[index(type)]; }
    @Override public int getEnchantability() { return enchantability; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockbackResistance; }
}
