package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Item implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Item/i", "after Item/a", """
            private final EnumItemRarity a; public final EnumItemRarity getItemRarity() { return a; } // Paper - OBFHELPER
        """);
        source.replace("head Item/getId(Item)", "tail Item/getId(Item)", """
                return item == null ? 0 : IRegistry.ITEM.a(item);  // Paper - Fix Decompiler Issue
        """);
        source.insert("before Item/m()", """
            public String getOrCreateDescriptionId() { return m(); } // Paper - OBFHELPER
        """);
        source.insert("before Item/f(ItemStack)", """
            public String getDescriptionId(ItemStack itemStack) { return f(itemStack); } // Paper - OBFHELPER
        """);
        source.insert("before Item/i(ItemStack)", """
            public EnumItemRarity getItemStackRarity(ItemStack itemStack) { return i(itemStack); } // Paper - OBFHELPER
        """);
        source.insert("before Item/a(ItemStack, ItemStack)", """
            public boolean canRepair(ItemStack toBeRepaired, ItemStack repairMaterial) { return a(toBeRepaired, repairMaterial); } // Paper - OBFHELPER
        """);
        source.insert("before Item/a(EnumItemSlot)", """
            public Multimap<AttributeBase, AttributeModifier> getAttributesForSlot(EnumItemSlot enumItemSlot) { return a(enumItemSlot); } // Paper - OBFHELPER
        """);
    }
}
