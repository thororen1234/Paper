package io.papermc.paper.transforms.net.minecraft.server.level.progress;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoggingLevelLoadListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LoggingLevelLoadListener/<init>(boolean)/includePlayerChunks", """
            // Paper start - add level
            private final net.minecraft.server.level.ServerLevel level;
            public LoggingLevelLoadListener(final boolean includePlayerChunks, net.minecraft.server.level.ServerLevel level) {
                this.level = level;
                // Paper end - add level
        """);
        source.replace("LoggingLevelLoadListener/forDedicatedServer()/new LoggingLevelLoadListener", """
                return new LoggingLevelLoadListener(false, null); // Paper
        """);
        source.replace("LoggingLevelLoadListener/forSingleplayer()/new LoggingLevelLoadListener", "        return new LoggingLevelLoadListener(true, null); // Paper\n");
        source.insert("after LoggingLevelLoadListener/start(LevelLoadListener.Stage, int)/use PREPARE_GLOBAL_SPAWN", """
                            // Paper start - log dimension
                            if (this.level != null) {
                                LOGGER.info("Selecting spawn point for level '{}'...", this.level.dimension().identifier());
                            } else {
        """);
        source.insert("before LoggingLevelLoadListener/start(LevelLoadListener.Stage, int)/break [1/2]", "                    }\n");
        source.insert("after LoggingLevelLoadListener/start(LevelLoadListener.Stage, int)/use LOAD_INITIAL_CHUNKS", """
                            if (this.level != null) {
                                LOGGER.info("Loading {} persistent chunks for level '{}'...", totalChunks, this.level.dimension().identifier());
                            } else {
        """);
        source.insert("before LoggingLevelLoadListener/start(LevelLoadListener.Stage, int)/break [2/2]", """
                            }
                            // Paper end - log dimension
        """);
        source.replace("LoggingLevelLoadListener/finish(LevelLoadListener.Stage)/call info", """
                        LOGGER.info("Prepared spawn area in {} ms", Util.getMillis() - this.startTime); // Paper
        """);
    }
}
