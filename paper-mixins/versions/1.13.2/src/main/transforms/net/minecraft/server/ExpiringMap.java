package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExpiringMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Long2ObjectOpenHashMap", """
        import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
        """);
        source.replace("access Entry", """
        import it.unimi.dsi.fastutil.objects.ObjectCollection;
        """);
        source.insert("after use java", """
        import java.util.function.BiFunction;
        import java.util.function.Function;
        import java.util.function.LongFunction;
        """);
        source.replace("before ExpiringMap", "before ExpiringMap/a", """
        public class ExpiringMap<T> extends Long2ObjectMaps.SynchronizedMap<T> { // paper - synchronize accesss
        """);
        source.replace("after ExpiringMap/a", "after ExpiringMap/b", """
            private final Long2LongMap ttl = new Long2LongLinkedOpenHashMap(); // Paper
            private static final boolean DEBUG_EXPIRING_MAP = Boolean.getBoolean("debug.expiringmap");
        """);
        source.replace("head ExpiringMap/<init>(int, int)", "after ExpiringMap/<init>(int, int)/call super", """
                super(new Long2ObjectOpenHashMap<>(i)); // Paper
        """);
        source.insert("before ExpiringMap/a(long)", """
            // Paper start
            private void setAccess(long i) { a(i); } // Paper - OBFHELPER
        """);
        source.replace("head ExpiringMap/a(long)", "tail ExpiringMap/a(long)/block [4/4]", """
                synchronized (this.sync) {
                    long j = System.currentTimeMillis(); // Paper
                    this.ttl.put(i, j);
                    if (!registered) {
                        registered = true;
                        MinecraftServer.getServer().expiringMaps.add(this);
        """);
        source.replace("after ExpiringMap/a(long)/while_loop", "tail ExpiringMap/a(long)", "");
        source.replace("before ExpiringMap/a(T)", "head ExpiringMap/a(T)", """
            @Override
            public T compute(long l, BiFunction<? super Long, ? super T, ? extends T> biFunction) {
                setAccess(l);
                return super.compute(l, biFunction);
            }

            @Override
            public T putIfAbsent(long l, T t) {
                setAccess(l);
                return super.putIfAbsent(l, t);
            }

            @Override
            public T computeIfPresent(long l, BiFunction<? super Long, ? super T, ? extends T> biFunction) {
                setAccess(l);
                return super.computeIfPresent(l, biFunction);
            }

            @Override
            public T computeIfAbsent(long l, LongFunction<? extends T> longFunction) {
                setAccess(l);
                return super.computeIfAbsent(l, longFunction);
            }


            @Override
            public boolean replace(long l, T t, T v1) {
                setAccess(l);
                return super.replace(l, t, v1);
            }

            @Override
            public T replace(long l, T t) {
                setAccess(l);
                return super.replace(l, t);
            }

            @Override
            public T putIfAbsent(Long aLong, T t) {
                setAccess(aLong);
                return super.putIfAbsent(aLong, t);
            }

            @Override
            public boolean replace(Long aLong, T t, T v1) {
                setAccess(aLong);
                return super.replace(aLong, t, v1);
            }

            @Override
            public T replace(Long aLong, T t) {
                setAccess(aLong);
                return super.replace(aLong, t);
            }

            @Override
            public T computeIfAbsent(Long aLong, Function<? super Long, ? extends T> function) {
                setAccess(aLong);
                return super.computeIfAbsent(aLong, function);
            }

            @Override
            public T computeIfPresent(Long aLong, BiFunction<? super Long, ? super T, ? extends T> biFunction) {
                setAccess(aLong);
                return super.computeIfPresent(aLong, biFunction);
            }

            @Override
            public T compute(Long aLong, BiFunction<? super Long, ? super T, ? extends T> biFunction) {
                setAccess(aLong);
                return super.compute(aLong, biFunction);
            }

            @Override
            public void clear() {
                synchronized (this.sync) {
                    ttl.clear();
                    super.clear();
                }
            }

            private boolean registered = false;

            // Break clean to its own method to be ticked
            boolean clean() {
                synchronized (this.sync) {
                    long now = System.currentTimeMillis();
                    ObjectIterator<Long2LongMap.Entry> objectiterator = this.ttl.long2LongEntrySet().iterator(); // Paper

                    while (objectiterator.hasNext()) {
                        Long2LongMap.Entry entry = objectiterator.next(); // Paper
                        T object = super.get(entry.getLongKey()); // Paper
                        if (now - entry.getLongValue() <= (long) this.a) {
                            break;
                        }

                        if (object != null && this.a(object)) {
                            super.remove(entry.getLongKey());
                            objectiterator.remove();
                        }
                    }
                    int ttlSize = this.ttl.size();
                    int thisSize = this.size();
                    if (ttlSize < thisSize) {
                        if (DEBUG_EXPIRING_MAP) {
                            MinecraftServer.LOGGER.warn("WARNING: ExpiringMap desync (ttl:" + ttlSize + " < actual:" + thisSize + ")");
                        }
                        try {
                            for (Entry<T> entry : this.long2ObjectEntrySet()) {
                                ttl.putIfAbsent(entry.getLongKey(), now);
                            }
                        } catch (Exception ignored) {
                        } // Ignore any como's
                    } else if (ttlSize > this.size()) {
                        if (DEBUG_EXPIRING_MAP) {
                            MinecraftServer.LOGGER.warn("WARNING: ExpiringMap desync (ttl:" + ttlSize + " > actual:" + thisSize + ")");
                        }
                        try {
                            this.ttl.long2LongEntrySet().removeIf(entry -> !this.containsKey(entry.getLongKey()));
                        } catch (Exception ignored) {
                        } // Ignore any como's
                    }
                    if (isEmpty()) {
                        registered = false;
                        return true;
                    }
                    return false;
                }
                // Paper end
            }

            protected boolean a(T var1) {
        """);
        source.replace("before ExpiringMap/put(long, T)", "head ExpiringMap/put(long, T)", """
            public T put(long i, T object) {
        """);
        source.replace("after ExpiringMap/put(long, T)/call a", "tail ExpiringMap/put(long, T)", """
                return (T)super.put(i, object);
        """);
        source.replace("before ExpiringMap/put(Long, T)", "head ExpiringMap/put(Long, T)", """
            public T put(Long olong, T object) {
        """);
        source.replace("after ExpiringMap/put(Long, T)/call a", "tail ExpiringMap/put(Long, T)", """
                return (T)super.put(olong, object);
        """);
        source.replace("head ExpiringMap/get(long)", "tail ExpiringMap/get(long)", """
                // Paper start - don't setAccess unless a hit
                T t = super.get(i);
                if (t != null) {
                    this.setAccess(i);
                }
                return t;
                // Paper end
        """);
        source.replace("before ExpiringMap/putAll(Map<? extends Long, ? extends T>)", "head ExpiringMap/putAll(Map<? extends Long, ? extends T>)", """
            public void putAll(Map<? extends Long, ? extends T> var1) {
        """);
        source.replace("before ExpiringMap/remove(long)", "head ExpiringMap/remove(long)", """
            public T remove(long var1) {
        """);
        source.replace("before ExpiringMap/remove(Object)", "head ExpiringMap/remove(Object)", """
            public T remove(Object var1) {
        """);
        source.insert("tail ExpiringMap", """

            // Paper start
            /*
            // CraftBukkit start
            @Override
            public T computeIfAbsent(long l, LongFunction<? extends T> lf) {
                this.ttl.put(l, SystemUtils.getMonotonicMillis()); // Paper
                return super.computeIfAbsent(l, lf);
            }

            @Override
            public ObjectCollection<T> values() {
                cleanup();
                return super.values();
            }
            // CraftBukkit end
            */ // Paper end
        """);
    }
}
