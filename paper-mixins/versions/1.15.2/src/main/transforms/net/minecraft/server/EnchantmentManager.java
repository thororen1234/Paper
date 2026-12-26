package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnchantmentManager/b(Enchantment, EntityLiving)", """
            // Paper - OBFHELPER
            public static @javax.annotation.Nonnull ItemStack getRandomEquippedItemWithEnchant(Enchantment enchantment, EntityLiving entityliving) {
                Entry<EnumItemSlot, ItemStack> entry = b(enchantment, entityliving);
                return entry != null ? entry.getValue() : ItemStack.NULL_ITEM;
            }
        """);
    }
}
