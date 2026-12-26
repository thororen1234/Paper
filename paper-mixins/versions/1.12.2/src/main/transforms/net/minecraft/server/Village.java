package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Village implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Village/c", "after Village/d", """
            private BlockPosition d; private BlockPosition getCenter() { return d; } // Paper - OBFHELPER
        """);
        source.replace("before Village/<init>()", "head Village/<init>()", """
            private Village() { // Paper - Nothing should call this - world needs to be set.
        """);
        source.insert("head Village/a(int)", """
                // Paper - don't tick village if chunk isn't loaded
                Chunk chunk = this.a.getChunkIfLoaded(getCenter());
                if (chunk == null || !chunk.areNeighborsLoaded(1)) {
                    return;
                }
                // Paper end
        """);
        source.replace("Village/a(int)/call addEntity", """
                        this.a.addEntity(entityirongolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE); // CraftBukkit
        """);
        source.insert("after Village/m()/type_cast", """
                    // Paper start- don't remove doors from unloaded chunks
                    if (!this.a.isLoaded(villagedoor.d())) {
                        villagedoor.a(villagedoor.h() + 1);
                        continue;
                    }
                    // Paper end
        """);
        source.replace("head Village/f(BlockPosition)", "after Village/f(BlockPosition)/iblockdata", """
                // Paper start
                IBlockData iblockdata = this.a.getTypeIfLoaded(blockposition);
                if (iblockdata == null) {
                    return false;
                }
                // Paper end
        """);
    }
}
