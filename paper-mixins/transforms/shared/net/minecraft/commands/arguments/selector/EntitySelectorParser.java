package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelectorParser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before EntitySelectorParser/allowSelectors(S)/call permissions", """
                    // Paper start - Fix EntityArgument permissions
                    if (source instanceof net.minecraft.commands.CommandSourceStack stack) {
                        return stack.bypassSelectorPermissions || stack.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector");
                    }
                    // Paper end - Fix EntityArgument permissions
            """);
        }
        source.replace("before EntitySelectorParser/parseSelector()", "after EntitySelectorParser/parseSelector()/access usesSelectors", """
            // CraftBukkit start
            protected void parseSelector(boolean overridePermissions) throws CommandSyntaxException {
                this.usesSelectors = !overridePermissions;
                // CraftBukkit end
        """);
        source.insert("before EntitySelectorParser/parse()/call getCursor", """
                // CraftBukkit start
                return this.parse(false);
            }

            public EntitySelector parse(boolean overridePermissions) throws CommandSyntaxException {
                // CraftBukkit end
        """);
        source.replace("EntitySelectorParser/parse()/call parseSelector", "            this.parseSelector(overridePermissions); // CraftBukkit\n");
    }
}
