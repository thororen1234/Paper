package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGive implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CommandGive/a(CommandListenerWrapper, ArgumentPredicateItemStack, Collection<EntityPlayer>, int)/call setCount", "before CommandGive/a(CommandListenerWrapper, ArgumentPredicateItemStack, Collection<EntityPlayer>, int)/if [2/4]", """
                            entityitem = entityplayer.drop(itemstack, false, false, true); // Paper - Fix duplicating /give items on item drop cancel
        """);
    }
}
