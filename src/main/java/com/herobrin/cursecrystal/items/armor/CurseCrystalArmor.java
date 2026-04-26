package com.herobrin.cursecrystal.items.armor;

import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class CurseCrystalArmor extends ArmorItem {

    public enum ArmorType { HELMET, CHESTPLATE, LEGGINGS, BOOTS }

    private final ArmorType armorType;

    public CurseCrystalArmor(ArmorType type) {
        super(CurseArmorMaterial.INSTANCE, toEquipmentType(type), new Settings().maxDamage(2000));
        this.armorType = type;
    }

    private static EquipmentType toEquipmentType(ArmorType type) {
        return switch (type) {
            case HELMET -> EquipmentType.HELMET;
            case CHESTPLATE -> EquipmentType.CHESTPLATE;
            case LEGGINGS -> EquipmentType.LEGGINGS;
            case BOOTS -> EquipmentType.BOOTS;
        };
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!(entity instanceof PlayerEntity player) || world.isClient) return;

        switch (armorType) {
            case HELMET -> {
                // Подсветка мобов через блоки (Ночное зрение + Свечение для мобов)
                world.getEntitiesByClass(net.minecraft.entity.LivingEntity.class,
                        player.getBoundingBox().expand(64),
                        e -> e != player && !(e instanceof PlayerEntity))
                        .forEach(e -> e.addStatusEffect(
                                new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, false, false)));
            }
            case CHESTPLATE -> {
                // +2 строки HP = Health Boost 1
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 40, 1, false, false));
            }
            case LEGGINGS -> {
                // Игнор урона от падения
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 40, 0, false, false));
            }
            case BOOTS -> {
                // Скорость 3, невесомость
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 2, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 40, 4, false, false));
                // Ходьба по воде/лаве — игрок не получает урон от лавы
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 40, 0, false, false));
            }
        }

        if (hasFullSet(player)) {
            applyFullSetBonus(player);
        } else {
            // Убираем полёт если снял броню
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().allowFlying = false;
                player.sendAbilitiesUpdate();
            }
        }
    }

    private void applyFullSetBonus(PlayerEntity player) {
        // +8 строк HP, Поглощение 5, Регенерация 10, Огнестойкость
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 40, 7, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 40, 4, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 40, 9, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 40, 0, false, false));

        // Полёт в выживании
        player.getAbilities().allowFlying = true;
        player.sendAbilitiesUpdate();

        // Авточиним меч
        ItemStack mainHand = player.getMainHandStack();
        if (mainHand.getItem() instanceof com.herobrin.cursecrystal.items.CurseCrystalSword && mainHand.isDamaged()) {
            mainHand.setDamage(0);
        }
    }

    public static boolean hasFullSet(PlayerEntity player) {
        return player.getInventory().getArmorStack(3).getItem() instanceof CurseCrystalArmor &&
               player.getInventory().getArmorStack(2).getItem() instanceof CurseCrystalArmor &&
               player.getInventory().getArmorStack(1).getItem() instanceof CurseCrystalArmor &&
               player.getInventory().getArmorStack(0).getItem() instanceof CurseCrystalArmor;
    }
}
