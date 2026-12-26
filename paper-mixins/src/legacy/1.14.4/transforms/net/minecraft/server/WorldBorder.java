package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldBorder/i", """
            public WorldServer world; // CraftBukkit
        """);
        source.insert("before WorldBorder/a(BlockPosition)", """
            public final boolean isInBounds(BlockPosition blockposition) { return this.a(blockposition); } // Paper - OBFHELPER
        """);
        source.insert("after WorldBorder/a(BlockPosition)", """

            // Paper start
            private final BlockPosition.MutableBlockPosition mutPos = new BlockPosition.MutableBlockPosition();
            public boolean isBlockInBounds(int chunkX, int chunkZ) {
                this.mutPos.setValues(chunkX, 64, chunkZ);
                return this.isInBounds(this.mutPos);
            }
            public boolean isChunkInBounds(int chunkX, int chunkZ) {
                this.mutPos.setValues(((chunkX << 4) + 15), 64, (chunkZ << 4) + 15);
                return this.isInBounds(this.mutPos);
            }
            // Paper end
        """);
        //? if >= 1.15.2 {
        source.insert("before WorldBorder/a(AxisAlignedBB)", """
            public final boolean isInBounds(AxisAlignedBB aabb) { return this.a(aabb); } // Paper - OBFHELPER
        """);
        source.insert("after WorldBorder/a(Entity)", """

            public final VoxelShape asVoxelShape(){ return a();} // Paper - OBFHELPER
        """);
        //?}
        source.insert("head WorldBorder/a(IWorldBorderListener)", """
                if (a.contains(iworldborderlistener)) return; // CraftBukkit
        """);
    }
}
