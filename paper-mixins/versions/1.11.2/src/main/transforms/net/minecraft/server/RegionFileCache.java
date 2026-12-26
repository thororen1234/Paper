package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("after access Map", """
        import com.destroystokyo.paper.PaperConfig; // Paper
        import java.util.LinkedHashMap; // Paper
        """);
        source.replace("RegionFileCache/a", """
            public static final Map<File, RegionFile> a = new LinkedHashMap(PaperConfig.regionFileCacheSize, 0.75f, true); // Spigot - private -> public, Paper - HashMap -> LinkedHashMap
        """);
        source.replace("before RegionFileCache/a(File, int, int)/call size", "after RegionFileCache/a(File, int, int)/call a", """
                    if (RegionFileCache.a.size() >= PaperConfig.regionFileCacheSize) { // Paper
                        trimCache(); // Paper
        """);
        source.insert("before RegionFileCache/a()", """
            // Paper Start
            private static synchronized void trimCache() {
                Iterator<Map.Entry<File, RegionFile>> itr = RegionFileCache.a.entrySet().iterator();
                int count = RegionFileCache.a.size() - PaperConfig.regionFileCacheSize;
                while (count-- >= 0 && itr.hasNext()) {
                    try {
                        itr.next().getValue().c();
                    } catch (IOException ioexception) {
                        ioexception.printStackTrace();
                        ServerInternalException.reportInternalException(ioexception);
                    }
                    itr.remove();
                }
            }
            // Paper End

        """);
        source.insert("after RegionFileCache/a()/call printStackTrace", """
                        ServerInternalException.reportInternalException(ioexception); // Paper
        """);
        source.replace("before RegionFileCache/d(File, int, int)", "head RegionFileCache/d(File, int, int)", """
            // CraftBukkit start - call sites hoisted for synchronization
            public static synchronized NBTTagCompound d(File file, int i, int j) throws IOException {
        """);
        source.replace("before RegionFileCache/d(File, int, int)/and", "tail RegionFileCache/d(File, int, int)", """
                DataInputStream datainputstream = regionfile.a(i & 31, j & 31);

                if (datainputstream == null) {
                    return null;
                }

                return NBTCompressedStreamTools.a(datainputstream);
        """);
        source.replace("before RegionFileCache/e(File, int, int)", "head RegionFileCache/e(File, int, int)", """
            public static synchronized void e(File file, int i, int j, NBTTagCompound nbttagcompound) throws IOException {
        """);
        source.replace("before RegionFileCache/e(File, int, int)/and", "tail RegionFileCache/e(File, int, int)", """
                DataOutputStream dataoutputstream = regionfile.b(i & 31, j & 31);
                NBTCompressedStreamTools.a(nbttagcompound, (java.io.DataOutput) dataoutputstream);
                dataoutputstream.close();
        """);
        source.insert("after RegionFileCache/e(File, int, int)", """
            // CraftBukkit end
        """);
        source.replace("before RegionFileCache/f(File, int, int)", "head RegionFileCache/f(File, int, int)", """
            public static synchronized boolean f(File file, int i, int j) { // PAIL chunkExists; CraftBukkit
        """);
    }
}
