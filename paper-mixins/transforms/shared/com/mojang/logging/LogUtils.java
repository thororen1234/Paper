package io.papermc.paper.transforms.com.mojang.logging;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LogUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LogUtils/getLogger()", """

            // Paper start
            public static Logger getClassLogger() {
                return LoggerFactory.getLogger(STACK_WALKER.getCallerClass().getSimpleName());
            }
            // Paper end
        """);
    }
}
