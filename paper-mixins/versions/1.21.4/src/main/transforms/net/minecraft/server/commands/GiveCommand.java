package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GiveCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/maxStackSize", """
                final Component displayName = itemStack.getDisplayName(); // Paper - get display name early
        """);
        source.replace("after GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/use flag", "after GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/call drop [1/2]", """
                                ItemEntity itemEntity = serverPlayer.drop(itemStack, false, false, false); // CraftBukkit - SPIGOT-2942: Add boolean to call event
        """);
        source.replace("GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/call next", """
                            () -> Component.translatable("commands.give.success.single", count, displayName, targets.iterator().next().getDisplayName()), // Paper - use cached display name
        """);
        source.replace("head GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [11/11]", "tail GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/block [11/11]", """
                        source.sendSuccess(() -> Component.translatable("commands.give.success.single", count, displayName, targets.size()), true); // Paper - use cached display name
        """);
    }
}
