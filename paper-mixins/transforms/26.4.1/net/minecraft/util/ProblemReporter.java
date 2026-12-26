package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProblemReporter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ProblemReporter/ScopedCollector/close()/call warn", """
                        this.logger.warn("[{}] Serialization errors:\\n{}", this.logger.getName(), org.apache.commons.lang3.StringUtils.abbreviate(this.getTreeReport(), 4096)); // Paper - limit length
        """);
    }
}
