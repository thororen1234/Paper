package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Component implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Lists", """
        import io.papermc.paper.adventure.AdventureComponent; // Paper
        """);
        source.insert("after Component/Serializer/call disableHtmlEscaping", """
                    gsonbuilder.registerTypeAdapter(AdventureComponent.class, new AdventureComponent.Serializer()); // Paper
        """);
        source.insert("head Component/Serializer/serialize(Component, Type, JsonSerializationContext)", """
                    if (ichatbasecomponent instanceof AdventureComponent) return jsonserializationcontext.serialize(ichatbasecomponent); // Paper
        """);
    }
}
