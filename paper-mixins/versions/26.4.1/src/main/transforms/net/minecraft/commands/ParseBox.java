package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ParseBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ParseBox/<init>(CommandDispatcher<ParseContext>)", "after ParseBox/<init>(CommandDispatcher<ParseContext>)/call super", """
            private ParseBox(final CommandDispatcher<ParseContext> dispatcher, final CommandBox.@Nullable NodeConverter<CommandSourceStack, ParseContext> nodeConverter) { // Paper - Brigadier API - incremental node conversion
                super(dispatcher, nodeConverter); // Paper - Brigadier API - incremental node conversion
        """);
        source.replace("ParseBox/fromFullTree(CommandDispatcher<CommandSourceStack>)/call convert", """
                final ParseBox.ParseNodeConverter converter = new ParseBox.ParseNodeConverter(); // Paper - Brigadier API - incremental node conversion
                return new ParseBox(converter.convert(dispatcher), converter); // Paper - Brigadier API - incremental node conversion
        """);
    }
}
