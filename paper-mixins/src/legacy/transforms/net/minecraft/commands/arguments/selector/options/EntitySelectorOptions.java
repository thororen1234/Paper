package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector.options;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelectorOptions implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntitySelectorOptions/ERROR_ENTITY_TYPE_INVALID", """
            // Paper start - tell clients to ask server for suggestions for EntityArguments
            public static final DynamicCommandExceptionType ERROR_ENTITY_TAG_INVALID = new DynamicCommandExceptionType((object) -> {
                return io.papermc.paper.adventure.PaperAdventure
                    .asVanilla(net.kyori.adventure.text.Component
                        .text("Invalid or unknown entity type tag '" + object + "'")
                        .hoverEvent(net.kyori.adventure.text.event.HoverEvent
                            .showText(net.kyori.adventure.text.Component
                                .text("You can disable this error in 'paper.yml'")
                            )
                        )
                    );
            });
            // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
        //? if >= 1.21.4 {
        source.insert("before EntitySelectorOptions/bootStrap()/call is", """
                                    // Paper start - tell clients to ask server for suggestions for EntityArguments; throw error if invalid entity tag (only on suggestions to keep cmd success behavior)
                                    if (parser.parsingEntityArgumentSuggestions && io.papermc.paper.configuration.GlobalConfiguration.get().commands.fixTargetSelectorTagCompletion && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(tagKey).isEmpty()) {
                                        parser.getReader().setCursor(cursor);
                                        throw ERROR_ENTITY_TAG_INVALID.createWithContext(parser.getReader(), tagKey);
                                    }
                                    // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
        //?} else {
        /*source.insert("after EntitySelectorOptions/bootStrap()/tagKey", """
                                    // Paper start - tell clients to ask server for suggestions for EntityArguments; throw error if invalid entity tag (only on suggestions to keep cmd success behavior)
                                    if (reader.parsingEntityArgumentSuggestions && io.papermc.paper.configuration.GlobalConfiguration.get().commands.fixTargetSelectorTagCompletion && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getTag(tagKey).isEmpty()) {
                                        reader.getReader().setCursor(i);
                                        throw ERROR_ENTITY_TAG_INVALID.createWithContext(reader.getReader(), tagKey);
                                    }
                                    // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
        *///?}
    }
}
