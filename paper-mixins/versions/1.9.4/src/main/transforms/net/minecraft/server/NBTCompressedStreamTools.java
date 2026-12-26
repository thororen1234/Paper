package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTCompressedStreamTools implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NBTCompressedStreamTools/a(DataInput, NBTReadLimiter)", """
                // Spigot start
                if ( datainput instanceof io.netty.buffer.ByteBufInputStream )
                {
                    datainput = new DataInputStream(new org.spigotmc.LimitStream((InputStream) datainput, nbtreadlimiter));
                }
                // Spigot end
        """);
    }
}
