package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Component implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("Component/use Message", """
            public interface Component extends Message, FormattedText, Iterable<Component> { // CraftBukkit

                // CraftBukkit start
                default java.util.stream.Stream<Component> stream() {
                    return com.google.common.collect.Streams.concat(java.util.stream.Stream.of(this), this.getSiblings().stream().flatMap(Component::stream));
                }

                @Override
                default java.util.Iterator<Component> iterator() {
                    return this.stream().iterator();
                }
                // CraftBukkit end

            """);
        } else {
            source.replace("Component/use Message", "public interface Component extends Message, FormattedText, Iterable<Component> { // CraftBukkit\n");
            source.insert("before Component/getStyle()", """
                // CraftBukkit start
                default java.util.stream.Stream<Component> stream() {
                    return com.google.common.collect.Streams.concat(java.util.stream.Stream.of(this), this.getSiblings().stream().flatMap(Component::stream));
                }

                @Override
                default java.util.Iterator<Component> iterator() {
                    return this.stream().iterator();
                }
                // CraftBukkit end

            """);
        }
    }
}
