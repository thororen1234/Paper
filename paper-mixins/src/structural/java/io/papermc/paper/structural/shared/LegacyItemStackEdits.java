package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class LegacyItemStackEdits {

    private LegacyItemStackEdits() {
    }

    public static void filterItemData(final Source source) {
        source.insert("head ItemStack/setData(int)", """
                // CraftBukkit start - Filter out data for items that shouldn't have it
                // The crafting system uses this value for a special purpose so we have to allow it
                if (i == 32767) {
                    this.damage = i;
                    return;
                }

                // Is this a block?
                if (CraftMagicNumbers.getBlock(CraftMagicNumbers.getId(this.getItem())) != Blocks.AIR) {
                    // If vanilla doesn't use data on it don't allow any
                    if (!(this.usesData() || this.getItem().usesDurability())) {
                        i = 0;
                    }
                }

                // Filter invalid plant data
                if (CraftMagicNumbers.getBlock(CraftMagicNumbers.getId(this.getItem())) == Blocks.DOUBLE_PLANT && (i > 5 || i < 0)) {
                    i = 0;
                }
                // CraftBukkit end
        """);
    }
}
