package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootEnchantFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootEnchantFunction/a(ItemStack, Random, LootTableInfo)/i", """
                    // CraftBukkit start - use lootingModifier if set by plugin
                    if (loottableinfo.lootingMod > org.bukkit.loot.LootContext.DEFAULT_LOOT_MODIFIER) {
                        i = loottableinfo.lootingMod;
                    }
                    // CraftBukkit end
        """);
        source.replace("LootEnchantFunction/a(ItemStack, Random, LootTableInfo)/equal_to", """
                    if (i <= 0) { // CraftBukkit - account for possible negative looting values from Bukkit
        """);
    }
}
