package com.herobrin.cursecrystal;

import com.herobrin.cursecrystal.items.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CurseCrystalMod implements ModInitializer {
    public static final String MOD_ID = "cursecrystal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        LOGGER.info("Curse Crystal Mod загружен!");
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
