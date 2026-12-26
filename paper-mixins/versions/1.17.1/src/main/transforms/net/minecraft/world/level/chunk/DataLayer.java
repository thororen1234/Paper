package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataLayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DataLayer/annotation", "after DataLayer/data", """
            protected byte[] data; public final byte[] getDataRaw() { return this.data; } // Paper - provide accessor
            // Paper start
            public static byte[] EMPTY_NIBBLE = new byte[2048];
            private static final int nibbleBucketSizeMultiplier = Integer.getInteger("Paper.nibbleBucketSize", 3072);
            private static final int maxPoolSize = Integer.getInteger("Paper.maxNibblePoolSize", (int) Math.min(6, Math.max(1, Runtime.getRuntime().maxMemory() / 1024 / 1024 / 1024)) * (nibbleBucketSizeMultiplier * 8));
            public static final com.destroystokyo.paper.util.pooled.PooledObjects<byte[]> BYTE_2048 = new com.destroystokyo.paper.util.pooled.PooledObjects<>(() -> new byte[2048], maxPoolSize);
            public static void releaseBytes(byte[] bytes) {
                if (bytes != null && bytes != EMPTY_NIBBLE && bytes.length == 2048) {
                    System.arraycopy(EMPTY_NIBBLE, 0, bytes, 0, 2048);
                    BYTE_2048.release(bytes);
                }
            }
        """);
        source.insert("tail DataLayer/<init>()", """
            public DataLayer markPoolSafe(byte[] bytes) {
                if (bytes != EMPTY_NIBBLE) this.data = bytes;
                return markPoolSafe();
            }
            public DataLayer markPoolSafe() {
                poolSafe = true;
                return this;
            }
            public byte[] getIfSet() {
                return this.data != null ? this.data : EMPTY_NIBBLE;
            }
            public byte[] getCloneIfSet() {
                if (data == null) {
                    return EMPTY_NIBBLE;
                }
                byte[] ret = BYTE_2048.acquire();
                System.arraycopy(getIfSet(), 0, ret, 0, 2048);
                return ret;
            }

            public DataLayer cloneAndSet(byte[] bytes) {
                if (bytes != null && bytes != EMPTY_NIBBLE) {
                    this.data = BYTE_2048.acquire();
                    System.arraycopy(bytes, 0, this.data, 0, 2048);
                }
                return this;
            }
            boolean poolSafe = false;
            public java.lang.Runnable cleaner;
            private void registerCleaner() {
                if (true) return; // Paper - purge cleaner usage
                if (!poolSafe) {
                    cleaner = net.minecraft.server.MCUtil.registerCleaner(this, this.data, DataLayer::releaseBytes);
                } else {
                    cleaner = net.minecraft.server.MCUtil.once(() -> DataLayer.releaseBytes(this.data));
                }
            }
        """);
        source.insert("head DataLayer/<init>(byte[])", """
                // Paper start
                this(bytes, false);
            }
            public DataLayer(byte[] bytes, boolean isSafe) {
        """);
        source.insert("before DataLayer/<init>(byte[])/if", """
                // Paper - purge cleaner usage
                registerCleaner();
                // Paper end
        """);
        source.replace("after DataLayer/set(int, int)/equal_to", "after DataLayer/set(int, int)/new_array", """
                    this.data = BYTE_2048.acquire(); // Paper
                    registerCleaner();// Paper
        """);
        source.insert("after DataLayer/getData()/new_array", """
                } else { // Paper start
                    // Accessor may need this object past garbage collection so need to clone it and return pooled value
                    // If we know its safe for pre GC access, use asBytesPoolSafe(). If you just need read, use getIfSet()
                    Runnable cleaner = this.cleaner;
                    if (cleaner != null) {
                        this.data = this.data.clone();
                        cleaner.run(); // release the previously pooled value
                        this.cleaner = null;
                    }
                }
                // Paper end

                return this.data;
            }

            @javax.annotation.Nonnull
            public byte[] asBytesPoolSafe() {
                if (this.data == null) {
                    this.data = BYTE_2048.acquire(); // Paper
                    registerCleaner(); // Paper
        """);
        source.replace("after DataLayer/getData()", "before DataLayer/copy()", """
            // Paper end
        """);
        source.replace("head DataLayer/copy()", "tail DataLayer/copy()", """
                return this.data == null ? new DataLayer() : new DataLayer(this.data.clone()); // Paper - clone in ctor // Paper - no longer clone in constructor
        """);
    }
}
