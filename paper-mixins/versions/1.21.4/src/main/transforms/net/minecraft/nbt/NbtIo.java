package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtIo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NbtIo/read(DataInput, NbtAccounter)", """
                // Spigot start
                if (input instanceof io.netty.buffer.ByteBufInputStream byteBufInputStream) {
                    input = new DataInputStream(new org.spigotmc.LimitStream(byteBufInputStream, accounter));
                }
                // Spigot end
        """);
    }
}
