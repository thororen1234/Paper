package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArgumentEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ArgumentEntity/parse(StringReader)", """
                // CraftBukkit start
                return parse(stringreader, false);
            }

            public EntitySelector parse(StringReader stringreader, boolean overridePermissions) throws CommandSyntaxException {
                // CraftBukkit end
        """);
        //? if >= 1.14.4 {
        source.replace("ArgumentEntity/parse(StringReader)/call parse", """
                EntitySelector entityselector = argumentparserselector.parse(overridePermissions); // CraftBukkit
        """);
        //?} else {
        /*source.replace("ArgumentEntity/parse(StringReader)/call s", """
                EntitySelector entityselector = argumentparserselector.s(overridePermissions); // CraftBukkit
        """);
        *///?}
    }
}
