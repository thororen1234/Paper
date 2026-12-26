package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enchantments implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Enchantments/a(String, Enchantment)", """
            // CraftBukkit start
            static {
                for (Object enchantment : IRegistry.ENCHANTMENT) {
                    org.bukkit.enchantments.Enchantment.registerEnchantment(new org.bukkit.craftbukkit.enchantments.CraftEnchantment((Enchantment) enchantment));
                }
            }
            // CraftBukkit end

        """);
        source.replace("head Enchantments/a(String, Enchantment)", "tail Enchantments/a(String, Enchantment)", """
                return (Enchantment) IRegistry.a(IRegistry.ENCHANTMENT, s, enchantment); // CraftBukkit - decompile error
        """);
    }
}
