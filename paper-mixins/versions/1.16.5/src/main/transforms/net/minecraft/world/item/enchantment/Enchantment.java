package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Enchantment implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Enchantment/a", """
            private final EnumItemSlot[] a; public final EnumItemSlot[] getSlots() { return this.a; } // Paper - OBFHELPER
        """);
        source.insert("before Enchantment/d()", """
            public Enchantment.Rarity getRarity() { return d(); } // Paper - OBFHELPER
        """);
        source.insert("before Enchantment/a(int, EnumMonsterType)", """
            public float getDamageIncrease(int level, EnumMonsterType enumMonsterType) { return a(level, enumMonsterType); } // Paper - OBFHELPER
        """);
        source.insert("before Enchantment/d(int)", """
            public final IChatBaseComponent getTranslationComponentForLevel(int level) { return this.d(level); } // Paper - OBFHELPER
        """);
        source.insert("before Enchantment/c()", """
            public boolean isCursed() { return c(); } // Paper - OBFHELPER
        """);
        source.insert("before Enchantment/h()", """
            public boolean isTradeable() { return h(); } // Paper - OBFHELPER
        """);
        source.insert("before Enchantment/i()", """
            public boolean isDiscoverable() { return i(); } // Paper - OBFHELPER
        """);
    }
}
