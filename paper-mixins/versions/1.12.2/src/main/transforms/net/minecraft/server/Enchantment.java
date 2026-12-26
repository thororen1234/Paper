package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enchantment implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Enchantment/getId(Enchantment)", "tail Enchantment/getId(Enchantment)", """
                return Enchantment.enchantments.a(enchantment); // CraftBukkit - fix decompile error
        """);
        source.insert("tail Enchantment/g()", """
                // CraftBukkit start
                for (Object enchantment : Enchantment.enchantments) {
                    org.bukkit.enchantments.Enchantment.registerEnchantment(new org.bukkit.craftbukkit.enchantments.CraftEnchantment((Enchantment) enchantment));
                }
                // CraftBukkit end
        """);
    }
}
