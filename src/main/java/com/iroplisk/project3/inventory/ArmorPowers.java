package com.iroplisk.project3.inventory;

import com.iroplisk.project3.inventory.Project3ArmorMaterials;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.Map;

public class ArmorPowers {
    private record Power(StatusEffect effect, int amplifier) {}

    private static Power p(StatusEffect effect, int amplifier) {
        return new Power(effect, amplifier);
    }

    private static final Map<Project3ArmorMaterials, Map<EquipmentSlot, List<Power>>> PIECE_POWERS = Map.of(
            Project3ArmorMaterials.ESSENTIA, Map.of(
                    EquipmentSlot.HEAD, List.of(p(StatusEffects.WATER_BREATHING, 0)),
                    EquipmentSlot.CHEST, List.of(p(StatusEffects.RESISTANCE, 0)),
                    EquipmentSlot.LEGS, List.of(),
                    EquipmentSlot.FEET, List.of()),
            Project3ArmorMaterials.KINETIC, Map.of(
                    EquipmentSlot.HEAD, List.of(p(StatusEffects.NIGHT_VISION, 0)),
                    EquipmentSlot.CHEST, List.of(p(StatusEffects.REGENERATION, 0)),
                    EquipmentSlot.LEGS, List.of(p(StatusEffects.SPEED, 1)),
                    EquipmentSlot.FEET, List.of(p(StatusEffects.JUMP_BOOST, 1))),
            Project3ArmorMaterials.TEMPORAL, Map.of(
                    EquipmentSlot.HEAD, List.of(p(StatusEffects.NIGHT_VISION, 0)),
                    EquipmentSlot.CHEST, List.of(p(StatusEffects.REGENERATION, 1)),
                    EquipmentSlot.LEGS, List.of(p(StatusEffects.SPEED, 2)),
                    EquipmentSlot.FEET, List.of(p(StatusEffects.JUMP_BOOST, 2), p(StatusEffects.SLOW_FALLING, 0))));


    private static final Map<Project3ArmorMaterials, List<Power>> SET_POWERS = Map.of(
            Project3ArmorMaterials.ESSENTIA, List.of(p(StatusEffects.HASTE, 0)),
            Project3ArmorMaterials.KINETIC, List.of(p(StatusEffects.HASTE, 1), p(StatusEffects.STRENGTH, 0)),
            Project3ArmorMaterials.TEMPORAL, List.of(p(StatusEffects.HASTE, 2), p(StatusEffects.STRENGTH, 1), p(StatusEffects.RESISTANCE, 3)));

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};


    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                applyPowers(player);
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof PlayerEntity player)) return true;

            if (source.isOf(DamageTypes.DROWN) && wearing(player, EquipmentSlot.HEAD, Project3ArmorMaterials.ESSENTIA)) return false;
            if (source.isOf(DamageTypes.FALL) && wearing(player, EquipmentSlot.FEET, Project3ArmorMaterials.KINETIC)) return false;
            if (source.isIn(DamageTypeTags.IS_FIRE) && fullSet(player, Project3ArmorMaterials.TEMPORAL)) return false;
            return true;
        });
    }

    private static void applyPowers(PlayerEntity player) {
        for (Project3ArmorMaterials tier : Project3ArmorMaterials.values()) {
            for (EquipmentSlot slot : SLOTS) {
                if (wearing(player, slot, tier)) {
                    for (Power power : PIECE_POWERS.get(tier).get(slot)) apply(player, power);
                }
            }
            if (fullSet(player, tier)) {
                for (Power power : SET_POWERS.get(tier)) apply(player, power);
            }
        }
    }

    private static void apply(PlayerEntity player, Power power) {
        int duration = power.effect() == StatusEffects.NIGHT_VISION ? 240 : 40;
        player.addStatusEffect(new StatusEffectInstance(power.effect(), duration, power.amplifier(), true, false, true));
    }

    private static boolean wearing(PlayerEntity player, EquipmentSlot slot, Project3ArmorMaterials tier) {
        ItemStack stack = player.getEquippedStack(slot);
        return stack.getItem() instanceof ArmorItem armor && armor.getMaterial() == tier;
    }

    private static boolean fullSet(PlayerEntity player, Project3ArmorMaterials tier) {
        for (EquipmentSlot slot : SLOTS) {
            if (!wearing(player, slot, tier)) return false;
        }
        return true;
    }
}