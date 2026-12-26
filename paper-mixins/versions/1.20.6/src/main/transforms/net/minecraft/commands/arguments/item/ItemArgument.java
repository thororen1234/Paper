package io.papermc.paper.transforms.net.minecraft.commands.arguments.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemArgument/<init>(CommandBuildContext)", "tail ItemArgument/<init>(CommandBuildContext)", """
                // Paper start - support component removals
                this(commandRegistryAccess, false);
            }
            public ItemArgument(CommandBuildContext commandRegistryAccess, boolean allowRemovals) {
                this.parser = new ItemParser(commandRegistryAccess, allowRemovals);
                // Paper end - support component removals
        """);
        source.replace("before ItemArgument/parse(StringReader)/return", "tail ItemArgument/parse(StringReader)", """
                return new ItemInput(itemResult.item(), itemResult.components(), itemResult.patch()); // Paper - support component removals
        """);
    }
}
