package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentHelper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnchantmentHelper/updateEnchantments(ItemStack, Consumer<ItemEnchantments.Mutable>)/call getComponentType", """
            // Paper start - allowing updating enchantments on items without component
                return updateEnchantments(itemStack, consumer, false);
            }

            public static ItemEnchantments updateEnchantments(final ItemStack itemStack, final Consumer<ItemEnchantments.Mutable> consumer, final boolean createComponentIfMissing) {
            // Paper end - allowing updating enchantments on items without component
        """);
        source.replace("EnchantmentHelper/updateEnchantments(ItemStack, Consumer<ItemEnchantments.Mutable>)/call get", """
                ItemEnchantments oldEnchantments = createComponentIfMissing ? itemStack.getOrDefault(componentType, ItemEnchantments.EMPTY) : itemStack.get(componentType); // Paper - allowing updating enchantments on items without component
        """);
    }
}
