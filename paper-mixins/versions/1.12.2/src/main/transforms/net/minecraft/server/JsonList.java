package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JsonList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Map", """

        """);
        source.replace("after JsonList/c", "after JsonList/d", """
            // Paper - replace HashMap is ConcurrentHashMap
            private final Map<String, V> d = Maps.newConcurrentMap(); private final Map<String, V> getBackingMap() { return this.d; } // Paper - OBFHELPER
        """);
        source.insert("before JsonList/a(boolean)", """
            public void setEnabled(boolean flag) { a(flag); } // Paper - OBFHeLPER
        """);
        source.replace("head JsonList/get(K)", "tail JsonList/get(K)", """
                // Paper start
                // this.h();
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
        source.insert("before JsonList/h()", """
            private void removeStaleEntries() { h(); } // Paper - OBFHELPER
        """);
        source.replace("head JsonList/h()", "after JsonList/h()/arraylist", """
                // Paper start
                /*ArrayList arraylist = Lists.newArrayList();
        """);
        source.replace("after JsonList/h()/call remove", "tail JsonList/h()", """
                }*/
        \s\s\s\s\s\s\s\s
                this.getBackingMap().values().removeIf((v) -> v.hasExpired());
                // Paper end
        """);
        source.insert("head JsonList/save()", """
                this.removeStaleEntries(); // Paper - remove expired values before saving
        \s\s\s\s\s\s\s\s
        """);
        source.insert("after JsonList/load()/access b", """
                    // Spigot Start
                    } catch ( com.google.gson.JsonParseException ex )
                    {
                        org.bukkit.Bukkit.getLogger().log( java.util.logging.Level.WARNING, "Unable to read file " + this.c + ", backing it up to {0}.backup and creating new copy.", ex );
                        File backup = new File( this.c + ".backup" );
                        this.c.renameTo( backup );
                        this.c.delete();
                    // Spigot End
        """);
        source.replace("JsonList/load()/call put", """
                                this.d.put(this.a((K) jsonlistentry.getKey()), (V) jsonlistentry); // CraftBukkit - fix decompile error
        """);
        source.replace("before JsonList/JsonListEntrySerializer/serialize(Object, Type, JsonSerializationContext)", "head JsonList/JsonListEntrySerializer/serialize(Object, Type, JsonSerializationContext)", """
                public JsonElement serialize(JsonListEntry<K> object, Type type, JsonSerializationContext jsonserializationcontext) { // CraftBukkit - fix decompile error
        """);
        source.replace("before JsonList/JsonListEntrySerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", "head JsonList/JsonListEntrySerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", """
                public JsonListEntry<K> deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException { // CraftBukkit - fix decompile error
        """);
    }
}
