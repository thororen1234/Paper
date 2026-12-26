package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineLayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access state", """
        import net.minecraft.world.level.chunk.IChunkAccess;
        """);
        source.replace("after LightEngineLayer/f", "after LightEngineLayer/d", """
            protected final BlockPosition.MutableBlockPosition d = new BlockPosition.MutableBlockPosition(); protected final BlockPosition.MutableBlockPosition pos = d; // Paper
        """);
        source.replace("after LightEngineLayer/g", "after LightEngineLayer/h", """
            private final IChunkAccess[] h = new IChunkAccess[2]; // Paper
        """);
        source.insert("before LightEngineLayer/<init>(ILightAccess, EnumSkyBlock, S)", """
            // Paper start - see fully commented out method below (look for Bedrock)
            // optimized method with less branching for when scenarios arent needed.
            // avoid using mutable version if can
            protected final IBlockData getBlockOptimized(int x, int y, int z, MutableInt mutableint) {
                IChunkAccess iblockaccess = this.a(x >> 4, z >> 4);

                if (iblockaccess == null) {
                    mutableint.setValue(16);
                    return Blocks.BEDROCK.getBlockData();
                } else {
                    this.pos.setValues(x, y, z);
                    IBlockData iblockdata = iblockaccess.getType(x, y, z);
                    mutableint.setValue(iblockdata.b(this.a.getWorld(), this.pos));
                    return iblockdata.l() && iblockdata.e() ? iblockdata : Blocks.AIR.getBlockData();
                }
            }
            protected final IBlockData getBlockOptimized(int x, int y, int z) {
                IChunkAccess iblockaccess = this.a(x >> 4, z >> 4);

                if (iblockaccess == null) {
                    return Blocks.BEDROCK.getBlockData();
                } else {
                    IBlockData iblockdata = iblockaccess.getType(x, y, z);
                    return iblockdata.l() && iblockdata.e() ? iblockdata : Blocks.AIR.getBlockData();
                }
            }
            // Paper end
        """);
        source.replace("head LightEngineLayer/a(int, int)", "after LightEngineLayer/a(int, int)/i", """
            private IChunkAccess a(int i, int j) { // Paper
        """);
        source.replace("LightEngineLayer/a(int, int)/call c", """
                IChunkAccess iblockaccess = (IChunkAccess) this.a.c(i, j); // Paper
        """);
        source.replace("LightEngineLayer/a(long, MutableInt)", """
            // Paper start - comment out, see getBlockOptimized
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
        //                boolean flag = iblockdata.l() && iblockdata.e();
        //
        //                if (mutableint != null) {
        //                    mutableint.setValue(iblockdata.b(this.a.getWorld(), (BlockPosition) this.d));
        //                }
        //
        //                return flag ? iblockdata : Blocks.AIR.getBlockData();
        //            }
        //        }
        //    }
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
