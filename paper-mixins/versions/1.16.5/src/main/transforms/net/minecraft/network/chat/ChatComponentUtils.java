package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatComponentUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChatComponentUtils/b(Collection<T>, Function<T, IChatBaseComponent>)/for_loop", "before ChatComponentUtils/b(Collection<T>, Function<T, IChatBaseComponent>)/t0", """
                    for (Iterator<T> iterator = collection.iterator(); iterator.hasNext(); flag = false) { // Paper - decompile fix
        """);
        source.replace("before ChatComponentUtils/a(Message)", "head ChatComponentUtils/a(Message)", """
            public static IChatBaseComponent a(Message message) { return fromMessage(message); } public static IChatBaseComponent fromMessage(final @org.checkerframework.checker.nullness.qual.NonNull Message message) { // Paper - OBFHELPER
        """);
    }
}
