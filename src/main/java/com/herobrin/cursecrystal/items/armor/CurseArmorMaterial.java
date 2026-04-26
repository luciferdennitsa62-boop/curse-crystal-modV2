package com.herobrin.cursecrystal.items.armor;

import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.item.Items;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.item.ItemStack;
import net.minecraft.tag.ItemTags;

import java.util.Map;

public class CurseArmorMaterial {
    public static final RegistryKey<EquipmentAsset> ASSET_KEY = RegistryKey.of(
            RegistryKeys.EQUIPMENT_ASSET,
            Identifier.of("cursecrystal", "curse_armor")
    );

    public static final ArmorMaterial INSTANCE = new ArmorMaterial(
            20,
            Map.of(
                    EquipmentType.HELMET, 4,
                    EquipmentType.CHESTPLATE, 9,
                    EquipmentType.LEGGINGS, 7,
                    EquipmentType.BOOTS, 4
            ),
            30,
            SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
            3.0f,
            0.1f,
            ItemTags.REPAIRS_NETHERITE_ARMOR,
            ASSET_KEY
    );
}
