package io.papermc.paper.transforms.org.apache.logging.log4j.core.appender;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AsyncAppenderEventDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AsyncAppenderEventDispatcher/THREAD_COUNTER", """
            // Paper start - add explicit flush method
            private static final class FlushEvent extends Log4jLogEvent {

                private final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);

                private void done() {
                    this.latch.countDown();
                }

                private boolean await(final long timeoutMillis) throws InterruptedException {
                    if (timeoutMillis <= 0L) {
                        this.latch.await();
                        return true;
                    }
                    return this.latch.await(timeoutMillis, java.util.concurrent.TimeUnit.MILLISECONDS);
                }
            }
            // Paper end - add explicit flush method

        """);
        source.insert("before AsyncAppenderEventDispatcher/dispatchAll()/call isEmpty", """
                    // Paper start - add explicit flush method
                    if (event instanceof FlushEvent flushEvent) {
                        this.flushAppenderOutputStreams();
                        flushEvent.done();
                        continue;
                    }
                    // Paper end - add explicit flush method
        """);
        source.insert("before AsyncAppenderEventDispatcher/dispatchRemaining()/call isEmpty", """
                    // Paper start - add explicit flush method
                    if (event instanceof FlushEvent flushEvent) {
                        this.flushAppenderOutputStreams();
                        flushEvent.done();
                        continue;
                    }
                    // Paper end - add explicit flush method
        """);
        source.insert("after AsyncAppenderEventDispatcher/dispatchRemaining()", """

            // Paper start - add explicit flush method
            private void flushAppenderOutputStreams() {
                for (int appenderIndex = 0; appenderIndex < appenders.size(); appenderIndex++) {
                    flushAppender(appenders.get(appenderIndex));
                }
                if (errorAppender != null) {
                    flushAppender(errorAppender);
                }
            }

            private void flushAppender(final AppenderControl appenderControl) {
                final Appender appender = appenderControl.getAppender();
                if (appender instanceof AbstractOutputStreamAppender<?> outputStreamAppender) {
                    outputStreamAppender.getManager().flush();
                }
            }
            // Paper end - add explicit flush method
        """);
        source.insert("after AsyncAppenderEventDispatcher/stop(long)", """

            // Paper start - add explicit flush method
            boolean flush(final long timeoutMillis) throws InterruptedException {
                if (stoppedRef.get()) {
                    flushAppenderOutputStreams();
                    return true;
                }

                // If the dispatcher thread has not started yet, fail fast
                if (Thread.State.NEW.equals(getState())) {
                    return false;
                }

                final FlushEvent flushEvent = new FlushEvent();

                final long startNanos = timeoutMillis > 0L ? System.nanoTime() : 0L;
                final boolean enqueued;
                if (timeoutMillis <= 0L) {
                    queue.put(flushEvent);
                    enqueued = true;
                } else {
                    enqueued = queue.offer(flushEvent, timeoutMillis, java.util.concurrent.TimeUnit.MILLISECONDS);
                }

                if (!enqueued) {
                    return false;
                }

                if (timeoutMillis <= 0L) {
                    return flushEvent.await(0L);
                }

                final long elapsedMillis = java.util.concurrent.TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
                final long remainingMillis = timeoutMillis - elapsedMillis;
                if (remainingMillis <= 0L) {
                    return false;
                }
                return flushEvent.await(remainingMillis);
            }
            // Paper end - add explicit flush method
        """);
    }
}
