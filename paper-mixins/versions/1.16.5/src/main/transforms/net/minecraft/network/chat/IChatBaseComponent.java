package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IChatBaseComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Gson", """
        import io.papermc.paper.adventure.AdventureComponent; // Paper
        """);
        source.replace("before IChatBaseComponent", "head IChatBaseComponent", """
        // CraftBukkit start
        import com.google.common.collect.Streams;
        import java.util.stream.Stream;
        // CraftBukkit end

        public interface IChatBaseComponent extends Message, IChatFormatted, Iterable<IChatBaseComponent> { // CraftBukkit

            // CraftBukkit start
            default Stream<IChatBaseComponent> stream() {
                return Streams.concat(new Stream[]{Stream.of(this), this.getSiblings().stream().flatMap(IChatBaseComponent::stream)});
            }

            @Override
            default Iterator<IChatBaseComponent> iterator() {
                return this.stream().iterator();
            }
            // CraftBukkit end
        """);
        source.insert("after IChatBaseComponent/ChatSerializer/call disableHtmlEscaping", """
                    gsonbuilder.registerTypeAdapter(AdventureComponent.class, new AdventureComponent.Serializer()); // Paper
        """);
        source.insert("head IChatBaseComponent/ChatSerializer/serialize(IChatBaseComponent, Type, JsonSerializationContext)", """
                    if (ichatbasecomponent instanceof AdventureComponent) return jsonserializationcontext.serialize(ichatbasecomponent); // Paper
        """);
        source.insert("before IChatBaseComponent/ChatSerializer/a(IChatBaseComponent)", """
                public static String componentToJson(final IChatBaseComponent component) { return a(component); } // Paper - OBFHELPER
        """);
        source.insert("before IChatBaseComponent/ChatSerializer/b(IChatBaseComponent)", """
                public static JsonElement toJsonTree(final IChatBaseComponent component) { return b(component); } // Paper - OBFHELPER
        """);
        source.insert("before IChatBaseComponent/ChatSerializer/a(String)", """
                @Nullable public static IChatBaseComponent jsonToComponent(String json) { return a(json);} // Paper - OBFHELPER
        """);
        source.insert("before IChatBaseComponent/ChatSerializer/a(JsonElement)", """
                public static @Nullable IChatBaseComponent fromJsonTree(final JsonElement json) { return a(json); } // Paper - OBFHELPER
        """);
    }
}
