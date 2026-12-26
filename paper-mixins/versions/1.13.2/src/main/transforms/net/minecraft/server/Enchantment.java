package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enchantment implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail Enchantment/h()", """
                // CraftBukkit start
                for (Object enchantment : IRegistry.ENCHANTMENT) {
                    org.bukkit.enchantments.Enchantment.registerEnchantment(new org.bukkit.craftbukkit.enchantments.CraftEnchantment((Enchantment) enchantment));
                }
                // CraftBukkit end
        """);
        source.replace("head Enchantment/a(String, Enchantment)", "tail Enchantment/a(String, Enchantment)", """
                IRegistry.ENCHANTMENT.a(new MinecraftKey(s), enchantment); // CraftBukkit - decompile error
        """);
    }
}
