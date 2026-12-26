package io.papermc.paper.transforms.net.minecraft.network.protocol.common.custom;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DiscardedPayload implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DiscardedPayload", "after DiscardedPayload/id", """
        public record DiscardedPayload(ResourceLocation id, io.netty.buffer.ByteBuf data) implements CustomPacketPayload { // CraftBukkit - store data
        """);
        source.replace("head DiscardedPayload/codec(ResourceLocation, int)", "after DiscardedPayload/codec(ResourceLocation, int)/value", """
                return CustomPacketPayload.codec((value, output) -> {
                    output.writeBytes(value.data); // CraftBukkit - serialize
                }, buffer -> {
        """);
        source.replace("before DiscardedPayload/codec(ResourceLocation, int)/call skipBytes", "after DiscardedPayload/codec(ResourceLocation, int)/use id", """
                        return new DiscardedPayload(id, buffer.readBytes(i)); // CraftBukkit
        """);
    }
}
