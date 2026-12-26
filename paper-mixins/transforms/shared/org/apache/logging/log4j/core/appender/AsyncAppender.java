package io.papermc.paper.transforms.org.apache.logging.log4j.core.appender;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AsyncAppender implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AsyncAppender/getAppenders()", """

            // Paper start - add explicit flush method
            public boolean flush(final long timeout, final TimeUnit timeUnit) {
                if (!isStarted() || dispatcher == null) {
                    return true;
                }

                final long timeoutMillis = timeout <= 0L ? 0L : timeUnit.toMillis(timeout);
                try {
                    return dispatcher.flush(timeoutMillis);
                } catch (final InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                    LOGGER.warn("Interrupted while flushing AsyncAppender {}", getName());
                    return false;
                }
            }
            // Paper end - add explicit flush method
        """);
    }
}
