package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LightEngineBlock/f", """
            private final MutableInt mutableint = new MutableInt(); // Paper
        """);
        source.replace("head LightEngineBlock/d(long)", "after LightEngineBlock/d(long)/l", """
                // Paper start - inline math
                int j = (int) (i >> 38);
                int k = (int) ((i << 52) >> 52);
                int l = (int) ((i << 26) >> 38);
                // Paper end
        """);
        source.replace("before LightEngineBlock/b(long, long, int)/l", "after LightEngineBlock/b(long, long, int)/j1", """
                    // Paper start - reuse math - credit to JellySquid for idea
                    int jx = (int) (j >> 38);
                    int jy = (int) ((j << 52) >> 52);
                    int jz = (int) ((j << 26) >> 38);
                    int ix = (int) (i >> 38);
                    int iy = (int) ((i << 52) >> 52);
                    int iz = (int) ((i << 26) >> 38);
                    int l = Integer.signum(jx - ix);
                    int i1 = Integer.signum(jy - iy);
                    int j1 = Integer.signum(jz - iz);
                    // Paper end
        """);
        source.replace("before LightEngineBlock/b(long, long, int)/mutableint", "head LightEngineBlock/b(long, long, int)/block [8/9]", """
                        //MutableInt mutableint = new MutableInt(); // Paper - share mutableint, single threaded
                        IBlockData iblockdata = this.getBlockOptimized(jx, jy, jz, mutableint); // Paper
                        int blockedLight = mutableint.getValue(); // Paper
                        if (blockedLight >= 15) { // Paper
        """);
        source.replace("LightEngineBlock/b(long, long, int)/type_cast", """
                            IBlockData iblockdata1 = this.getBlockOptimized(ix, iy, iz); // Paper
        """);
        source.replace("LightEngineBlock/b(long, long, int)/call max", """
                            return VoxelShapes.b(voxelshape, voxelshape1) ? 15 : k + Math.max(1, blockedLight); // Paper
        """);
        source.replace("after LightEngineBlock/a(long, int, boolean)/i", "after LightEngineBlock/a(long, int, boolean)/k", """
                // Paper start - reuse unpacking, credit to JellySquid (Didn't do full optimization though)
                int x = (int) (i >> 38);
                int y = (int) ((i << 52) >> 52);
                int z = (int) ((i << 26) >> 38);
                long k = SectionPosition.blockPosAsSectionLong(x, y, z);
                // Paper end
        """);
        source.replace("before LightEngineBlock/a(long, int, boolean)/j1", "after LightEngineBlock/a(long, int, boolean)/k1", """
                    long j1 = BlockPosition.getAdjacent(x, y, z, enumdirection); // Paper
                    long k1 = SectionPosition.getAdjacentFromBlockPos(x, y, z, enumdirection); // Paper
        """);
        source.replace("before LightEngineBlock/a(long, long, int)/j1", "after LightEngineBlock/a(long, long, int)/nibblearray", """
                // Paper start
                int baseX = (int) (i >> 38);
                int baseY = (int) ((i << 52) >> 52);
                int baseZ = (int) ((i << 26) >> 38);
                long j1 = SectionPosition.blockPosAsSectionLong(baseX, baseY, baseZ);
                NibbleArray nibblearray = this.c.updating.getUpdatingOptimized(j1);
                // Paper end
        """);
        source.replace("LightEngineBlock/a(long, long, int)/i2", """
                    // Paper start
                    int newX = baseX + enumdirection.getAdjacentX();
                    int newY = baseY + enumdirection.getAdjacentY();
                    int newZ = baseZ + enumdirection.getAdjacentZ();
                    long i2 = BlockPosition.asLong(newX, newY, newZ);
        """);
        source.replace("LightEngineBlock/a(long, long, int)/j2", """
                        long j2 = SectionPosition.blockPosAsSectionLong(newX, newY, newZ);
                        // Paper end
        """);
        source.replace("head LightEngineBlock/a(long, long, int)/block [8/11]", "tail LightEngineBlock/a(long, long, int)/block [8/11]", """
                            nibblearray1 = ((LightEngineStorageBlock) this.c).updating.getUpdatingOptimized(j2); // Paper
        """);
        source.replace("LightEngineBlock/a(long, long, int)/k2", """
                            int k2 = this.b(i2, i, this.getNibbleLightInverse(nibblearray1, newX, newY, newZ)); // Paper
        """);
    }
}
