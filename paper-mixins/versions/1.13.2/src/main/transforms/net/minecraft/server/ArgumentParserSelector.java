package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArgumentParserSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ArgumentParserSelector/a()/function", """
                Function<Vec3D, Vec3D> function; // CraftBukkit - decompile error
        """);
        source.replace("before ArgumentParserSelector/b()", "after ArgumentParserSelector/b()/access T", """
            // CraftBukkit start
            protected void b(boolean overridePermissions) throws CommandSyntaxException {
                this.T = !overridePermissions;
                // CraftBukkit end
        """);
        source.insert("head ArgumentParserSelector/s()", """
                // CraftBukkit start
                return s(false);
            }

            public EntitySelector s(boolean overridePermissions) throws CommandSyntaxException {
                // CraftBukkit end
        """);
        source.replace("ArgumentParserSelector/s()/call b", """
                    this.b(overridePermissions); // CraftBukkit
        """);
    }
}
