package io.papermc.paper.transforms.net.minecraft.util.worldupdate;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldUpgrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail WorldUpgrader/work()/block [16/23]", """
                                    // Paper start
                                } catch (IOException e) {
                                    WorldUpgrader.LOGGER.error("Error upgrading chunk {}", chunkcoordintpair, e);
        """);
        source.insert("after WorldUpgrader/work()/try [1/2]", """
                                // Paper end
        """);
    }
}
