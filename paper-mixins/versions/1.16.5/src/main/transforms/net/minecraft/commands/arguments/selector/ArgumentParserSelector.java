package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArgumentParserSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ArgumentParserSelector/a()/function", """
                Function<Vec3D, Vec3D> function; // CraftBukkit - decompile error
        """);
        source.replace("before ArgumentParserSelector/parseSelector()", "after ArgumentParserSelector/parseSelector()/access checkPermissions", """
            // CraftBukkit start
            protected void parseSelector(boolean overridePermissions) throws CommandSyntaxException {
                this.checkPermissions = !overridePermissions;
                // CraftBukkit end
        """);
        source.insert("head ArgumentParserSelector/parse()", """
                // CraftBukkit start
                return parse(false);
            }

            public EntitySelector parse(boolean overridePermissions) throws CommandSyntaxException {
                // CraftBukkit end
        """);
        source.replace("after ArgumentParserSelector/parse()/call skip", "after ArgumentParserSelector/parse()/call parseSelector", """
                    this.parseSelector(overridePermissions); // CraftBukkit
        """);
    }
}
