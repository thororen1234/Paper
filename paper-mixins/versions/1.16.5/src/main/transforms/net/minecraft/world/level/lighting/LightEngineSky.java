package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineSky implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access state", """
        import net.minecraft.world.level.block.Blocks;
        """);
        source.insert("after LightEngineSky/f", """
            private final MutableInt mutableint = new MutableInt(); // Paper
        """);
        source.replace("before LightEngineSky/b(long, long, int)/mutableint", "head LightEngineSky/b(long, long, int)/block [8/17]", """
                        //MutableInt mutableint = new MutableInt(); // Paper - share mutableint, single threaded
                        // Paper start - use x/y/z and optimized block lookup
                        int jx = (int) (j >> 38);
                        int jy = (int) ((j << 52) >> 52);
                        int jz = (int) ((j << 26) >> 38);
                        IBlockData iblockdata = this.getBlockOptimized(jx, jy, jz, mutableint);
                        int blockedLight = mutableint.getValue();
                        if (blockedLight >= 15) {
                            // Paper end
        """);
        source.replace("before LightEngineSky/b(long, long, int)/l", "after LightEngineSky/b(long, long, int)/l2", """
                            // Paper start - inline math
                            int ix = (int) (i >> 38);
                            int iy = (int) ((i << 52) >> 52);
                            int iz = (int) ((i << 26) >> 38);
                            boolean flag = ix == jx && iz == jz;
                            int j2 = Integer.signum(jx - ix);
                            int k2 = Integer.signum(jy - iy);
                            int l2 = Integer.signum(jz - iz);
                            // Paper end
        """);
        source.replace("LightEngineSky/b(long, long, int)/iblockdata1", """
                            IBlockData iblockdata1 = i == Long.MAX_VALUE ? Blocks.AIR.getBlockData() : this.getBlockOptimized(ix, iy, iz); // Paper
        """);
        source.replace("LightEngineSky/b(long, long, int)/flag1", """
                            boolean flag1 = i == Long.MAX_VALUE || flag && iy > jy; // Paper rename vars to iy > jy
        """);
        source.replace("LightEngineSky/b(long, long, int)/plus", """
                            return flag1 && k == 0 && blockedLight == 0 ? 0 : k + Math.max(1, blockedLight); // Paper
        """);
        source.replace("after LightEngineSky/a(long, int, boolean)/i", "after LightEngineSky/a(long, int, boolean)/j1", """
                // Paper start
                int baseX = (int) (i >> 38);
                int baseY = (int) ((i << 52) >> 52);
                int baseZ = (int) ((i << 26) >> 38);
                long k = SectionPosition.blockPosAsSectionLong(baseX, baseY, baseZ);
                int i1 = baseY & 15;
                int j1 = baseY >> 4;
                // Paper end
        """);
        source.replace("before LightEngineSky/a(long, int, boolean)/i2", "after LightEngineSky/a(long, int, boolean)/j2", """
                int newBaseY = baseY + (-1 - k1 * 16); // Paper
                long i2 = BlockPosition.asLong(baseX, newBaseY, baseZ); // Paper
                long j2 = SectionPosition.blockPosAsSectionLong(baseX, newBaseY, baseZ); // Paper
        """);
        source.replace("before LightEngineSky/a(long, int, boolean)/k2", "after LightEngineSky/a(long, int, boolean)/l2", """
                long k2 = BlockPosition.asLong(baseX, baseY + 1, baseZ); // Paper
                long l2 = SectionPosition.blockPosAsSectionLong(baseX, baseY + 1, baseZ); // Paper
        """);
        source.replace("before LightEngineSky/a(long, int, boolean)/l3", "after LightEngineSky/a(long, int, boolean)/i4", """
                        long l3 = BlockPosition.asLong(baseX + enumdirection.getAdjacentX(), baseY - k3, baseZ + enumdirection.getAdjacentZ()); // Paper
                        long i4 = SectionPosition.blockPosAsSectionLong(baseX + enumdirection.getAdjacentX(), baseY - k3, baseZ + enumdirection.getAdjacentZ()); // Paper
        """);
        source.replace("before LightEngineSky/a(long, long, int)/j1", "after LightEngineSky/a(long, long, int)/nibblearray", """
                // Paper start
                int baseX = (int) (i >> 38);
                int baseY = (int) ((i << 52) >> 52);
                int baseZ = (int) ((i << 26) >> 38);
                long j1 = SectionPosition.blockPosAsSectionLong(baseX, baseY, baseZ);
                NibbleArray nibblearray = this.c.updating.getUpdatingOptimized(j1);
                // Paper end
        """);
        source.replace("before LightEngineSky/a(long, long, int)/i2", "after LightEngineSky/a(long, long, int)/j2", """
                    // Paper start
                    int newX = baseX + enumdirection.getAdjacentX();
                    int newY = baseY + enumdirection.getAdjacentY();
                    int newZ = baseZ + enumdirection.getAdjacentZ();
                    long i2 = BlockPosition.asLong(newX, newY, newZ);
                    long j2 = SectionPosition.blockPosAsSectionLong(newX, newY, newZ);
                    // Paper end
        """);
        source.replace("head LightEngineSky/a(long, long, int)/block [7/18]", "tail LightEngineSky/a(long, long, int)/block [7/18]", """
                        nibblearray1 = ((LightEngineStorageSky) this.c).updating.getUpdatingOptimized(j2); // Paper
        """);
        source.replace("LightEngineSky/a(long, long, int)/k2", """
                            int k2 = this.b(i2, i, this.getNibbleLightInverse(nibblearray1, newX, newY, newZ)); // Paper
        """);
        source.replace("LightEngineSky/a(long, long, int)/nibblearray2", """
                        NibbleArray nibblearray2 = this.c.updating.getUpdatingOptimized(j2); // Paper
        """);
    }
}
