package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentHelper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EnchantmentHelper/getRandomItemWith(Enchantment, LivingEntity)", "after EnchantmentHelper/getRandomItemWith(Enchantment, LivingEntity)/entity", """
            @Deprecated public static @javax.annotation.Nonnull ItemStack getRandomEquippedItemWithEnchant(Enchantment enchantment, LivingEntity entityliving) {
                Entry<EquipmentSlot, ItemStack> entry = getRandomItemWith(enchantment, entityliving);
                return entry != null ? entry.getValue() : ItemStack.EMPTY;
            } // Paper - OBFHELPER
            @Nullable public static Entry<EquipmentSlot, ItemStack> getRandomItemWith(Enchantment enchantment, LivingEntity entity) {
        """);
    }
}
