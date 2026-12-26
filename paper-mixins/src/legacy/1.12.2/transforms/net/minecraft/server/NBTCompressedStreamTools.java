package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTCompressedStreamTools implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.insert("before NBTCompressedStreamTools/a(InputStream)", """
            public static NBTTagCompound readNBT(InputStream inputstream) throws IOException { return a(inputstream); } // Paper - OBFHELPER
        """);
        source.insert("before NBTCompressedStreamTools/a(NBTTagCompound, OutputStream)", """
            public static void writeNBT(NBTTagCompound nbttagcompound, OutputStream outputstream) throws IOException { a(nbttagcompound, outputstream); } // Paper - OBFHELPER
        """);
        //?}
        source.insert("before NBTCompressedStreamTools/a(DataInputStream)", """
            public static NBTTagCompound readNBT(DataInputStream datainputstream) throws IOException { return a(datainputstream); } // Paper - OBFHELPER
        """);
        source.insert("head NBTCompressedStreamTools/a(DataInput, NBTReadLimiter)", """
                // Spigot start
                if ( datainput instanceof io.netty.buffer.ByteBufInputStream )
                {
                    datainput = new DataInputStream(new org.spigotmc.LimitStream((InputStream) datainput, nbtreadlimiter));
                }
                // Spigot end
        """);
        source.insert("before NBTCompressedStreamTools/a(NBTTagCompound, DataOutput)", """
            public static void writeNBT(NBTTagCompound nbttagcompound, DataOutput dataoutput) throws IOException { a(nbttagcompound, dataoutput); } // Paper - OBFHELPER
        """);
    }
}
