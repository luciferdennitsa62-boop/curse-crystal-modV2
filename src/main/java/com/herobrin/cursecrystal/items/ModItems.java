package com.herobrin.cursecrystal.items;

import com.herobrin.cursecrystal.CurseCrystalMod;
import com.herobrin.cursecrystal.items.armor.CurseCrystalArmor;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final CurseCrystalSword CURSE_CRYSTAL_SWORD = new CurseCrystalSword();
    public static final Item CURSE_CRYSTAL_GEM = new Item(new Item.Settings().maxCount(64));
    public static final CurseCrystalArmor CURSE_HELMET = new CurseCrystalArmor(CurseCrystalArmor.ArmorType.HELMET);
    public static final CurseCrystalArmor CURSE_CHESTPLATE = new CurseCrystalArmor(CurseCrystalArmor.ArmorType.CHESTPLATE);
    public static final CurseCrystalArmor CURSE_LEGGINGS = new CurseCrystalArmor(CurseCrystalArmor.ArmorType.LEGGINGS);
    public static final CurseCrystalArmor CURSE_BOOTS = new CurseCrystalArmor(CurseCrystalArmor.ArmorType.BOOTS);

    public static void register() {
        reg("curse_crystal_sword", CURSE_CRYSTAL_SWORD);
        reg("curse_crystal_gem", CURSE_CRYSTAL_GEM);
        reg("curse_helmet", CURSE_HELMET);
        reg("curse_chestplate", CURSE_CHESTPLATE);
        reg("curse_leggings", CURSE_LEGGINGS);
        reg("curse_boots", CURSE_BOOTS);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(CURSE_CRYSTAL_SWORD);
            e.add(CURSE_CRYSTAL_GEM);
            e.add(CURSE_HELMET);
            e.add(CURSE_CHESTPLATE);
            e.add(CURSE_LEGGINGS);
            e.add(CURSE_BOOTS);
        });
    }

    private static void reg(String name, Item item) {
        Registry.register(Registries.ITEM, Identifier.of(CurseCrystalMod.MOD_ID, name), item);
    }
}
