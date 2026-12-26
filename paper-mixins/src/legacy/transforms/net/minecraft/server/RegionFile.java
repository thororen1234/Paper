package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before access File", """
        import java.io.EOFException;
        """);
        source.insert("before access List", """
        import java.nio.ByteBuffer;
        import java.nio.IntBuffer;
        """);
        //? if < 1.10.2 {
        /*source.replace("RegionFile/a", """
            private static final byte[] a = new byte[4096]; // Spigot - note: if this ever changes to not be 4096 bytes, update constructor! // PAIL: empty 4k block
        """);
        source.replace("head RegionFile/<init>(File)/block [4/12]", "before RegionFile/<init>(File)/plus_assignment", """
                        // Spigot - more effecient chunk zero'ing
                        this.c.write(RegionFile.a); // Spigot
                        this.c.write(RegionFile.a); // Spigot
        """);
        *///?}
        source.insert("before RegionFile/<init>(File)/block [8/12]", """
                    // Paper Start
                    ByteBuffer header = ByteBuffer.allocate(8192);
                    while (header.hasRemaining())  {
                        if (this.c.getChannel().read(header) == -1) throw new EOFException();
                    }
                    header.clear();
                    IntBuffer headerAsInts = header.asIntBuffer();
                    // Paper End
        """);
        source.replace("head RegionFile/<init>(File)/block [8/12]", "before RegionFile/<init>(File)/access d", """
                        k = headerAsInts.get(); // Paper
        """);
        source.replace("head RegionFile/<init>(File)/block [11/12]", "before RegionFile/<init>(File)/access e", """
                        k = headerAsInts.get(); // Paper
        """);
        source.insert("after RegionFile/<init>(File)/call printStackTrace", """
                    ServerInternalException.reportInternalException(ioexception); // Paper
        """);
        source.insert("after RegionFile/<init>(File)", """

            // CraftBukkit start - This is a copy (sort of) of the method below it, make sure they stay in sync
            public synchronized boolean chunkExists(int i, int j) {
                if (this.d(i, j)) {
                    return false;
                } else {
                    try {
                        int k = this.e(i, j);

                        if (k == 0) {
                            return false;
                        } else {
                            int l = k >> 8;
                            int i1 = k & 255;

                            if (l + i1 > this.f.size()) {
                                return false;
                            }

                            this.c.seek((long) (l * 4096));
                            int j1 = this.c.readInt();

                            if (j1 > 4096 * i1 || j1 <= 0) {
                                return false;
                            }

                            byte b0 = this.c.readByte();
                            if (b0 == 1 || b0 == 2) {
                                return true;
                            }
                        }
                    } catch (IOException ioexception) {
                        return false;
                    }
                }

                return false;
            }
            // CraftBukkit end
        """);
        source.replace("after RegionFile/a(int, int, byte[], int)/ioexception", "after RegionFile/a(int, int, byte[], int)/call printStackTrace", """
                    org.spigotmc.SneakyThrow.sneaky(ioexception); // Paper - we want the upper try/catch to retry this
        """);
    }
}
