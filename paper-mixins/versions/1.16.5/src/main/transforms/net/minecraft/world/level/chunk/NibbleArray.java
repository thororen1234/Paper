package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NibbleArray implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("before use javax", """
        import com.destroystokyo.paper.util.pooled.PooledObjects; // Paper

        import javax.annotation.Nonnull;
        """);
        source.insert("after access SystemUtils", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("NibbleArray/a", """
            // Paper start
            public static final NibbleArray EMPTY_NIBBLE_ARRAY = new NibbleArray() {
                @Override
                public byte[] asBytes() {
                    throw new IllegalStateException();
                }
            };
            public long lightCacheKey = Long.MIN_VALUE;
            public static byte[] EMPTY_NIBBLE = new byte[2048];
            private static final int nibbleBucketSizeMultiplier = Integer.getInteger("Paper.nibbleBucketSize", 3072);
            private static final int maxPoolSize = Integer.getInteger("Paper.maxNibblePoolSize", (int) Math.min(6, Math.max(1, Runtime.getRuntime().maxMemory() / 1024 / 1024 / 1024)) * (nibbleBucketSizeMultiplier * 8));
            public static final PooledObjects<byte[]> BYTE_2048 = new PooledObjects<>(() -> new byte[2048], maxPoolSize);
            public static void releaseBytes(byte[] bytes) {
                if (bytes != null && bytes != EMPTY_NIBBLE && bytes.length == 2048) {
                    System.arraycopy(EMPTY_NIBBLE, 0, bytes, 0, 2048);
                    BYTE_2048.release(bytes);
                }
            }

            public NibbleArray markPoolSafe(byte[] bytes) {
                if (bytes != EMPTY_NIBBLE) this.a = bytes;
                return markPoolSafe();
            }
            public NibbleArray markPoolSafe() {
                poolSafe = true;
                return this;
            }
            public byte[] getIfSet() {
                return this.a != null ? this.a : EMPTY_NIBBLE;
            }
            public byte[] getCloneIfSet() {
                if (a == null) {
                    return EMPTY_NIBBLE;
                }
                byte[] ret = BYTE_2048.acquire();
                System.arraycopy(getIfSet(), 0, ret, 0, 2048);
                return ret;
            }

            public NibbleArray cloneAndSet(byte[] bytes) {
                if (bytes != null && bytes != EMPTY_NIBBLE) {
                    this.a = BYTE_2048.acquire();
                    System.arraycopy(bytes, 0, this.a, 0, 2048);
                }
                return this;
            }
            boolean poolSafe = false;
            public java.lang.Runnable cleaner;
            private void registerCleaner() {
                if (!poolSafe) {
                    cleaner = MCUtil.registerCleaner(this, this.a, NibbleArray::releaseBytes);
                } else {
                    cleaner = MCUtil.once(() -> NibbleArray.releaseBytes(this.a));
                }
            }
            // Paper end
            @Nullable protected byte[] a;

        """);
        source.insert("head NibbleArray/<init>(byte[])", """
                // Paper start
                this(abyte, false);
            }
            public NibbleArray(byte[] abyte, boolean isSafe) {
        """);
        source.insert("before NibbleArray/<init>(byte[])/if", """
                if (!isSafe) this.a = getCloneIfSet(); // Paper - clone for safety
                registerCleaner();
                // Paper end
        """);
        source.replace("before NibbleArray/b(int)", "head NibbleArray/b(int)", """
            public int b(int i) { // PAIL: private -> public
        """);
        source.replace("NibbleArray/b(int)/and", """
                    return this.a[j] >> ((i & 1) << 2) & 15; // Spigot
        """);
        source.replace("before NibbleArray/a(int, int)", "head NibbleArray/a(int, int)", """
            public void a(int i, int j) { // PAIL: private -> public
        """);
        source.replace("after NibbleArray/a(int, int)/equal_to", "after NibbleArray/a(int, int)/new_array", """
                    this.a = BYTE_2048.acquire(); // Paper
                    registerCleaner();// Paper
        """);
        source.replace("before NibbleArray/a(int, int)/call c", "tail NibbleArray/a(int, int)", """
                // Spigot start
                int shift = (i & 1) << 2;
                this.a[k] = (byte) (this.a[k] & ~(15 << shift) | (j & 15) << shift);
                // Spigot end
        """);
        source.insert("after NibbleArray/asBytes()/new_array", """
                } else { // Paper start
                    // Accessor may need this object past garbage collection so need to clone it and return pooled value
                    // If we know its safe for pre GC access, use asBytesPoolSafe(). If you just need read, use getIfSet()
                    Runnable cleaner = this.cleaner;
                    if (cleaner != null) {
                        this.a = this.a.clone();
                        cleaner.run(); // release the previously pooled value
                        this.cleaner = null;
                    }
        """);
        source.insert("after NibbleArray/asBytes()/if", """
                // Paper end
        """);
        source.insert("before NibbleArray/b()", """
            @Nonnull
            public byte[] asBytesPoolSafe() {
                if (this.a == null) {
                    this.a = BYTE_2048.acquire(); // Paper
                    registerCleaner(); // Paper
                }

                //noinspection ConstantConditions
                return this.a;
            }
            // Paper end

            public NibbleArray copy() { return this.b(); } // Paper - OBFHELPER
        """);
        source.replace("head NibbleArray/b()", "tail NibbleArray/b()", """
                return this.a == null ? new NibbleArray() : new NibbleArray(this.a); // Paper - clone in ctor
        """);
    }
}
