package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineLayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LightEngineLayer/f", "after LightEngineLayer/d", """
            protected final BlockPosition.MutableBlockPosition d = new BlockPosition.MutableBlockPosition(); protected final BlockPosition.MutableBlockPosition pos = d; // Paper
        """);
        source.replace("after LightEngineLayer/g", "after LightEngineLayer/h", """
            private final IChunkAccess[] h = new IChunkAccess[2]; // Paper
        """);
        source.replace("head LightEngineLayer/a(int, int)", "after LightEngineLayer/a(int, int)/i", """
            private IChunkAccess a(int i, int j) { // Paper
        """);
        source.replace("LightEngineLayer/a(int, int)/call c", """
                IChunkAccess iblockaccess = (IChunkAccess) this.a.c(i, j); // Paper
        """);
        source.replace("before LightEngineLayer/a(long, MutableInt)", "after LightEngineLayer/a(long, MutableInt)/if [2/5]", """
            // Paper start - unused, optimized versions below, comment out to detect changes
        //    protected IBlockData a(long i, @Nullable MutableInt mutableint) {
        //        if (i == Long.MAX_VALUE) {
        //            if (mutableint != null) {
        //                mutableint.setValue(0);
        //            }
        //
        //            return Blocks.AIR.getBlockData();
        //        } else {
        //            int j = SectionPosition.a(BlockPosition.b(i));
        //            int k = SectionPosition.a(BlockPosition.d(i));
        //            IBlockAccess iblockaccess = this.a(j, k);
        //
        //            if (iblockaccess == null) {
        //                if (mutableint != null) {
        //                    mutableint.setValue(16);
        //                }
        //
        //                return Blocks.BEDROCK.getBlockData();
        //            } else {
        //                this.d.g(i);
        //                IBlockData iblockdata = iblockaccess.getType(this.d);
        //                boolean flag = iblockdata.o() && iblockdata.g();
        //
        //                if (mutableint != null) {
        //                    mutableint.setValue(iblockdata.b(this.a.getWorld(), (BlockPosition) this.d));
        //                }
        //
        //                return flag ? iblockdata : Blocks.AIR.getBlockData();
        //            }
        //        }
        //    }
            // optimized method with less branching for when scenarios arent needed.
            // avoid using mutable version if can
            protected final IBlockData getBlockOptimized(int x, int y, int z, MutableInt mutableint) {
                IChunkAccess iblockaccess = this.a(x >> 4, z >> 4);
        """);
        source.replace("before LightEngineLayer/a(long, MutableInt)/return [1/3]", "tail LightEngineLayer/a(long, MutableInt)/block [2/8]", """
                if (iblockaccess == null) {
                    mutableint.setValue(16);
                    return Blocks.BEDROCK.getBlockData();
        """);
        source.replace("before LightEngineLayer/a(long, MutableInt)/j", "after LightEngineLayer/a(long, MutableInt)/if [3/5]", """
                    this.pos.setValues(x, y, z);
                    IBlockData iblockdata = iblockaccess.getType(x, y, z);
                    mutableint.setValue(iblockdata.b(this.a.getWorld(), this.pos));
                    return iblockdata.o() && iblockdata.g() ? iblockdata : Blocks.AIR.getBlockData();
        """);
        source.insert("after LightEngineLayer/a(long, MutableInt)", """
            protected final IBlockData getBlockOptimized(int x, int y, int z) {
                IChunkAccess iblockaccess = this.a(x >> 4, z >> 4);

                if (iblockaccess == null) {
                    return Blocks.BEDROCK.getBlockData();
                } else {
                    IBlockData iblockdata = iblockaccess.getType(x, y, z);
                    return iblockdata.o() && iblockdata.g() ? iblockdata : Blocks.AIR.getBlockData();
                }
            }
            // Paper end
        """);
        source.insert("before LightEngineLayer/a(NibbleArray, long)", """
            protected int getNibbleLightInverse(NibbleArray nibblearray, int x, int y, int z) { return 15 - nibblearray.a(x & 15, y & 15, z & 15); } // Paper - x/y/z version of below
        """);
        source.replace("head LightEngineLayer/a(NibbleArray, long)", "tail LightEngineLayer/a(NibbleArray, long)", """
                return 15 - nibblearray.a((int) (i >> 38) & 15, (int) ((i << 52) >> 52) & 15, (int) ((i << 26) >> 38) & 15); // Paper
        """);
    }
}
