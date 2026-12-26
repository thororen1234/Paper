package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatModifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ChatModifier/hashCode()", "after ChatModifier/hashCode()/i", """
                // CraftBukkit start - fix npe
                int i = b == null ? 0 : this.b.hashCode();
        """);
        source.replace("before ChatModifier/hashCode()/access c", "before ChatModifier/hashCode()/return", """
                i = 31 * i + (c == null ? 0 : this.c.hashCode());
                i = 31 * i + (d == null ? 0 : this.d.hashCode());
                i = 31 * i + (e == null ? 0 : this.e.hashCode());
                i = 31 * i + (f == null ? 0 : this.f.hashCode());
                i = 31 * i + (g == null ? 0 : this.g.hashCode());
                i = 31 * i + (h == null ? 0 : this.h.hashCode());
                i = 31 * i + (this.i == null ? 0 : this.i.hashCode());
                i = 31 * i + (j == null ? 0 : this.j.hashCode());
                // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.11.2 {
            "head ChatModifier/ChatModifierSerializer/serialize(Object, Type, JsonSerializationContext)", "after ChatModifier/ChatModifierSerializer/serialize(Object, Type, JsonSerializationContext)/type",
            //?} else {
            /*"before ChatModifier/ChatModifierSerializer/serialize(Object, Type, JsonSerializationContext)", "head ChatModifier/ChatModifierSerializer/serialize(Object, Type, JsonSerializationContext)",
            *///?}
            """
                public JsonElement serialize(ChatModifier object, Type type, JsonSerializationContext jsonserializationcontext) { // CraftBukkit - fix decompile error
        """);
        source.replace(
            //? if >= 1.11.2 {
            "head ChatModifier/ChatModifierSerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", "after ChatModifier/ChatModifierSerializer/deserialize(JsonElement, Type, JsonDeserializationContext)/type",
            //?} else {
            /*"before ChatModifier/ChatModifierSerializer/deserialize(JsonElement, Type, JsonDeserializationContext)", "head ChatModifier/ChatModifierSerializer/deserialize(JsonElement, Type, JsonDeserializationContext)",
            *///?}
            """
                public ChatModifier deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException { // CraftBukkit - fix decompile error
        """);
    }
}
