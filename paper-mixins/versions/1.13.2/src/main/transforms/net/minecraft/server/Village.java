package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Village implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Village/a", """
            private World a; private World getWorld() { return a; } // Paper - OBFHELPER
        """);
        source.replace("after Village/c", "after Village/d", """
            private BlockPosition d;private BlockPosition getCenter() { return d; } // Paper - OBFHELPER
        """);
        source.replace("before Village/<init>()", "head Village/<init>()", """
            private Village() { // Paper - Nothing should call this - world needs to be set.
        """);
        source.insert("head Village/a(int)", """
                // Paper - don't tick village if chunk isn't loaded
                Chunk chunk = getWorld().getChunkIfLoaded(getCenter());
                if (chunk == null || !chunk.areNeighborsLoaded(1)) {
                    return;
                }
                // Paper end
        """);
        source.replace("after Village/f(BlockPosition)/conditional_and", "after Village/f(BlockPosition)/call addEntity", """
                                this.a.addEntity(entityirongolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE); // CraftBukkit
        """);
        source.insert("after Village/m()/type_cast", """
                    // Paper start - don't remove doors from unloaded chunks
                    if (!getWorld().isLoaded(villagedoor.getPosition())) {
                        villagedoor.setLastSeen(villagedoor.getLastSeen() + 1);
                        continue;
                    }
                    // Paper end
        """);
        source.replace("head Village/g(BlockPosition)", "after Village/g(BlockPosition)/iblockdata", """
                IBlockData iblockdata = this.a.paperConfig.villagesLoadChunks ? this.a.getType(blockposition) : this.a.getTypeIfLoaded(blockposition); // Paper
                if (iblockdata == null) return false; // Paper

        """);
    }
}
