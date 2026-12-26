package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GiveCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/j", """
                final Component displayName = itemstack.getDisplayName(); // Paper - get display name early
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [11/13]", "after GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/return [2/4]",
            //?} else {
            /*"head GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [11/13]", "tail GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [11/13]",
            *///?}
            """
                            return Component.translatable("commands.give.success.single", count, displayName, ((ServerPlayer) targets.iterator().next()).getDisplayName()); // Paper - use cached display name
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [13/13]", "after GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/return [3/4]",
            //?} else {
            /*"head GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [13/13]", "tail GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [13/13]",
            *///?}
            """
                            return Component.translatable("commands.give.success.single", count, displayName, targets.size()); // Paper - use cached display name
        """);
    }
}
