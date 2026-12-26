package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrittenBookItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/compoundTag", "after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/not_equal_to", """
                if (com.destroystokyo.paper.PaperConfig.resolveSelectorsInBooks && compoundTag != null && !compoundTag.getBoolean("resolved")) { // Paper
        """);
        source.insert("after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/listTag", """
                        // Paper start - backport length limit
                        ListTag newPages = new ListTag();
        """);
        source.replace("after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/i", "after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/call set", """
                            String resolvedPage = resolvePage(commandSource, player, listTag.getString(i));
                            if (resolvedPage.length() > 32767) {
                                return false;
                            }

                            newPages.add(i, StringTag.valueOf(resolvedPage));
        """);
        source.insert("after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/compoundTag2", """
                            CompoundTag newFilteredPages = new CompoundTag();
        """);
        source.replace("after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/string", "after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/call putString", """
                                String resolvedPage = resolvePage(commandSource, player, compoundTag2.getString(string));
                                if (resolvedPage.length() > 32767) {
                                    return false;
                                }

                                newFilteredPages.putString(string, resolvedPage);
        """);
        source.insert("after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/enhanced_for_loop", """

                            compoundTag.put("filtered_pages", newFilteredPages);
        """);
        source.insert("before WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/return [2/3]", """
                        compoundTag.put("pages", newPages);
                        // Paper end
        """);
    }
}
