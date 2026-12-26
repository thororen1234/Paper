package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerSpawnFinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlayerSpawnFinder/coprime", """
            private final int candidateArea; // Paper - Sample respawn candidates from the whole square (MC-302446)
        """);
        source.replace("before PlayerSpawnFinder/<init>(ServerLevel, BlockPos, int)/call min", "after PlayerSpawnFinder/<init>(ServerLevel, BlockPos, int)/call nextInt", """
                // Paper start - Sample respawn candidates from the whole square (MC-302446); only the number of attempts is capped
                this.candidateArea = (int)Math.min(Integer.MAX_VALUE, squareSide * squareSide);
                this.candidateCount = Math.min(ABSOLUTE_MAX_ATTEMPTS, this.candidateArea);
                this.coprime = getCoprime(this.candidateArea);
                this.offset = RandomSource.createThreadLocalInstance().nextInt(this.candidateArea);
                // Paper end - Sample respawn candidates from the whole square (MC-302446)
        """);
        if (source.version().equals("26.3")) {
            source.replace("PlayerSpawnFinder/findSpawn(ServerLevel, BlockPos)/call getServer", """
                    if (level.serverLevelData.getGameType() == GameType.ADVENTURE) { // CraftBukkit
            """);
        } else {
            source.replace("PlayerSpawnFinder/findSpawn(ServerLevel, BlockPos)/access SPECTATOR", """
                    if (level.serverLevelData.getGameType() == GameType.SPECTATOR) { // Paper
            """);
            source.replace("PlayerSpawnFinder/findSpawn(ServerLevel, BlockPos)/access ADVENTURE", """
                    if (level.serverLevelData.getGameType() == GameType.ADVENTURE) { // CraftBukkit
            """);
        }
        source.replace("PlayerSpawnFinder/scheduleNext()/value", """
                    int value = (int)((this.offset + (long)this.coprime * candidateIndex) % this.candidateArea); // Paper - Sample respawn candidates from the whole square (MC-302446)
        """);
        source.replace("PlayerSpawnFinder/getCoprime(int)/minus", """
                // Paper start - Sample respawn candidates from the whole square (MC-302446); 17 divides some areas, e.g. 51 * 51
                if (possibleOrigins <= 16) {
                    return possibleOrigins - 1;
                }
                int coprime = 17;
                while (com.google.common.math.IntMath.gcd(coprime, possibleOrigins) != 1) {
                    coprime++;
                }
                return coprime;
                // Paper end - Sample respawn candidates from the whole square (MC-302446)
        """);
        source.replace("PlayerSpawnFinder/scheduleCandidate(int, int, int, Supplier<Optional<Vec3>>)/call addTicketAndLoadWithRadius", """
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level) // Paper - rewrite chunk system
                        .moonrise$getChunkTaskScheduler().chunkHolderManager // Paper - rewrite chunk system
                        .addTicketAndLoadWithRadius(TicketType.SPAWN_SEARCH, new ChunkPos(chunkX, chunkZ), 0, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, ca.spottedleaf.concurrentutil.util.Priority.HIGH) // Paper - rewrite chunk system
        """);
        source.replace("PlayerSpawnFinder/scheduleCandidate(int, int, int, Supplier<Optional<Vec3>>)/call getServer", """
                        }, this.level.getChunkSource().mainThreadProcessor); // Paper - rewrite chunk system
        """);
    }
}
