package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NBTCompressedStreamTools implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("after access ReportedException", """
        import io.netty.buffer.ByteBufInputStream; // Paper
        """);
        source.insert("before NBTCompressedStreamTools/a(InputStream)", """
            public static NBTTagCompound readNBT(InputStream inputstream) throws IOException { return a(inputstream); } // Paper - OBFHELPER
        """);
        source.insert("before NBTCompressedStreamTools/a(NBTTagCompound, OutputStream)", """
            public static void writeNBT(NBTTagCompound nbttagcompound, OutputStream outputstream) throws IOException { a(nbttagcompound, outputstream); } // Paper - OBFHELPER
        """);
        source.insert("before NBTCompressedStreamTools/a(DataInput)", """
            public static NBTTagCompound readNBT(DataInput datainput) throws IOException { return a(datainput); } // Paper - OBFHELPER
        """);
        source.insert("head NBTCompressedStreamTools/a(DataInput, NBTReadLimiter)", """
                // Spigot start
                if ( datainput instanceof ByteBufInputStream) // Paper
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
