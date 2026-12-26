package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enchantment implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Enchantment/byId", """
            // CraftBukkit - update CraftEnchant.getName(i) if this changes
        """);
        source.insert("tail Enchantment/<init>(int, MinecraftKey, int, EnchantmentSlotType)", """

                org.bukkit.enchantments.Enchantment.registerEnchantment(new org.bukkit.craftbukkit.enchantments.CraftEnchantment(this)); // CraftBukkit
        """);
    }
}
