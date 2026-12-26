package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JsonList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after JsonList/get(K)/call h", "tail JsonList/get(K)", """
                return (V) this.d.get(this.a(k0)); // CraftBukkit - fix decompile error
        """);
        source.insert("after JsonList/getEntries()", """

            // CraftBukkit start
            public Collection<V> getValues() {
                return this.d.values();
            }
            // CraftBukkit end
        """);
        source.insert("after JsonList/load()/call fromJson", """
                // Spigot Start
                } catch ( java.io.FileNotFoundException ex )
                {
                    org.bukkit.Bukkit.getLogger().log( java.util.logging.Level.INFO, "Unable to find file {0}, creating it.", this.c );
                } catch ( com.google.gson.JsonSyntaxException ex )
                {
                    org.bukkit.Bukkit.getLogger().log( java.util.logging.Level.WARNING, "Unable to read file {0}, backing it up to {0}.backup and creating new copy.", this.c );
                    File backup = new File( this.c + ".backup" );
                    this.c.renameTo( backup );
                    this.c.delete();
                // Spigot End
        """);
        source.replace("JsonList/load()/call a", """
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
