package io.papermc.paper.transforms.net.minecraft.server.permissions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PermissionProviderCheck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("PermissionProviderCheck/test", """
            public record PermissionProviderCheck<T extends PermissionSetSupplier>(PermissionCheck test, java.util.concurrent.atomic.AtomicReference<com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack>> vanillaNode) implements Predicate<T> { // Paper - Vanilla Command permission checking
            """);
            source.insert("before PermissionProviderCheck/test(T)/call check", """
                    // Paper start - Vanilla Command permission checking
                    com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> currentCommand = vanillaNode.get();
                    if (currentCommand != null && t instanceof net.minecraft.commands.CommandSourceStack commandSourceStack && this.test instanceof net.minecraft.server.permissions.PermissionCheck.Require req) {
                        return commandSourceStack.hasPermission(req.permission(), org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(currentCommand));
                    }
                    // Paper end - Vanilla Command permission checking
            """);
            source.insert("after PermissionProviderCheck/test(T)", """

                // Paper start - Vanilla Command permission checking
                public PermissionProviderCheck(final PermissionCheck test) {
                    this(test, new java.util.concurrent.atomic.AtomicReference<>(null));
                }
                // Paper end - Vanilla Command permission checking
            """);
        } else {
            source.replace("PermissionProviderCheck/test", """

            public record PermissionProviderCheck<T extends PermissionSetSupplier>(PermissionCheck test, java.util.concurrent.atomic.AtomicReference<com.mojang.brigadier.tree.@org.jspecify.annotations.Nullable CommandNode<net.minecraft.commands.CommandSourceStack>> vanillaNode) implements Predicate<T> { // Paper - Vanilla Command permission checking
            """);
            source.insert("before PermissionProviderCheck/test(PermissionSetSupplier)/call check", """
                    // Paper start - Vanilla Command permission checking
                    com.mojang.brigadier.tree.CommandNode<net.minecraft.commands.CommandSourceStack> currentCommand = this.vanillaNode().get();
                    if (currentCommand != null) {
                        if (this.test instanceof net.minecraft.server.permissions.PermissionCheck.Require req) {
                            return t.hasPermission(req.permission(), org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(currentCommand));
                        } else if (this.test instanceof net.minecraft.server.permissions.PermissionCheck.AlwaysPass) {
                            return t.hasBukkitPermission(org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(currentCommand));
                        }
                    }
                    // Paper end - Vanilla Command permission checking
            """);
            source.insert("after PermissionProviderCheck/cast()", """

                // Paper start - Vanilla Command permission checking
                public PermissionProviderCheck(final PermissionCheck test) {
                    this(test, new java.util.concurrent.atomic.AtomicReference<>(null));
                }
                // Paper end - Vanilla Command permission checking
            """);
        }
    }
}
