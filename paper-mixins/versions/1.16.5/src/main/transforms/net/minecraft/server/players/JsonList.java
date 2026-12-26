package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JsonList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access nio", """
        import java.lang.reflect.ParameterizedType; // Paper
        import java.lang.reflect.Type; // Paper
        """);
        source.replace("after JsonList/c", "after JsonList/d", """
            // Paper - replace HashMap is ConcurrentHashMap
            private final Map<String, V> d = Maps.newConcurrentMap(); private final Map<String, V> getBackingMap() { return this.d; } // Paper - OBFHELPER
            private boolean e = true;
            private static final ParameterizedType f = new ParameterizedType() {
                public Type[] getActualTypeArguments() {
                    return new Type[]{JsonListEntry.class};
                }

                public Type getRawType() {
                    return List.class;
                }

                public Type getOwnerType() {
                    return null;
                }
            };
        """);
        source.replace("after JsonList/get(K)/k0", "tail JsonList/get(K)", """
                // Paper start
                // this.g();
                // return (V) this.d.get(this.a(k0)); // CraftBukkit - fix decompile error
                return (V) this.getBackingMap().computeIfPresent(this.getMappingKey(k0), (k, v) -> {
                    return v.hasExpired() ? null : v;
                });
                // Paper end
        """);
        source.insert("before JsonList/isEmpty()", """
            // CraftBukkit start
            public Collection<V> getValues() {
                return this.d.values();
            }
            // CraftBukkit end

        """);
        source.replace("head JsonList/isEmpty()", "tail JsonList/isEmpty()", """
                // return this.d.size() < 1; // Paper
                return this.getBackingMap().isEmpty(); // Paper - readability is the goal. As an aside, isEmpty() uses only sumCount() and a comparison. size() uses sumCount(), casts, and boolean logic
        """);
        source.insert("before JsonList/a(K)", """
            protected final String getMappingKey(K k0) { return a(k0); } // Paper - OBFHELPER
        """);
        source.insert("before JsonList/g()", """
            private void removeStaleEntries() { g(); } // Paper - OBFHELPER
        """);
        source.replace("head JsonList/g()", "after JsonList/g()/list", """
                /*List<K> list = Lists.newArrayList();
        """);
        source.replace("JsonList/g()/v0", """
                    V v0 = (V) iterator.next(); // CraftBukkit - decompile error
        """);
        source.replace("JsonList/g()/k0", """
                    K k0 = (K) iterator.next(); // CraftBukkit - decompile error
        """);
        source.replace("after JsonList/g()/call a", "after JsonList/g()/block [4/4]", """
                }*/
        """);
        source.insert("tail JsonList/g()", """
                this.getBackingMap().values().removeIf(JsonListEntry::hasExpired);
                // Paper end
        """);
        source.insert("head JsonList/save()", """
                this.removeStaleEntries(); // Paper - remove expired values before saving
        """);
        source.replace("JsonList/save()/return", """
                    return (JsonObject) SystemUtils.a(jsonobject, jsonlistentry::a); // CraftBukkit - decompile error
        """);
        source.insert("after JsonList/load()/jsonarray", """
                        com.google.common.base.Preconditions.checkState(jsonarray != null, "The file \\"" + this.c.getName() + "\\" is either empty or corrupt"); // Paper
        """);
        source.replace("JsonList/load()/call put", """
                                this.d.put(this.a(jsonlistentry.getKey()), (V) jsonlistentry); // CraftBukkit - fix decompile error
        """);
        source.insert("after JsonList/load()/while_loop", """
                    // Spigot Start
                    } catch ( com.google.gson.JsonParseException | NullPointerException ex )
                    {
                        org.bukkit.Bukkit.getLogger().log( java.util.logging.Level.WARNING, "Unable to read file " + this.c + ", backing it up to {0}.backup and creating new copy.", ex );
                        File backup = new File( this.c + ".backup" );
                        this.c.renameTo( backup );
                        this.c.delete();
                    // Spigot End
        """);
    }
}
