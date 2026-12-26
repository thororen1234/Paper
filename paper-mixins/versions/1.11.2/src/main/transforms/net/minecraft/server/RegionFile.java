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
        source.replace("after RegionFile/a(int, int, byte[], int)/ioexception", "after RegionFile/a(int, int, byte[], int)/call printStackTrace", """
                    org.spigotmc.SneakyThrow.sneaky(ioexception); // Paper - we want the upper try/catch to retry this
        """);
        source.replace("before RegionFile/e(int, int)", "head RegionFile/e(int, int)", """
            private synchronized int e(int i, int j) { // CraftBukkit
        """);
        source.replace("before RegionFile/c(int, int)", "head RegionFile/c(int, int)", """
            public boolean c(int i, int j) { // PAIL chunkExists
        """);
    }
}
