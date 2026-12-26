package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnchantmentManager/b(Enchantment, EntityLiving)", """
            public static ItemStack getRandomEquippedItemWithEnchant(Enchantment enchantment, EntityLiving entityliving) { return b(enchantment, entityliving); } // Paper - OBFHELPER
        """);
    }
}
