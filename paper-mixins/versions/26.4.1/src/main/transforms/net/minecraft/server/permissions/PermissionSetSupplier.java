package io.papermc.paper.transforms.net.minecraft.server.permissions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PermissionSetSupplier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PermissionSetSupplier/permissions()", """

            // Paper start - respect bukkit permissions
            default boolean hasPermission(net.minecraft.server.permissions.@org.jspecify.annotations.Nullable Permission permission, String bukkitPermission) {
                return permission == null || this.permissions().hasPermission(permission);
            }

            default boolean hasBukkitPermission(final String bukkitPermission) {
                return true;
            }
            // Paper end - respect bukkit permissions
            net.minecraft.commands.CommandSourceStack legacyCommandSourceStack(); // Paper - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
        """);
    }
}
