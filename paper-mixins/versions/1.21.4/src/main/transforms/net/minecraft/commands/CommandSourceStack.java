package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSourceStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandSourceStack", "after CommandSourceStack/parameterized_type", """
        public class CommandSourceStack implements ExecutionCommandSource<CommandSourceStack>, SharedSuggestionProvider, io.papermc.paper.command.brigadier.PaperCommandSourceStack { // Paper - Brigadier API
        """);
        source.insert("after CommandSourceStack/use TaskChainer", """
            public java.util.Map<Thread, com.mojang.brigadier.tree.CommandNode> currentCommand = new java.util.concurrent.ConcurrentHashMap<>(); // CraftBukkit // Paper - Thread Safe Vanilla Command permission checking
            public boolean bypassSelectorPermissions = false; // Paper - add bypass for selector permissions
        """);
        source.insert("head CommandSourceStack/hasPermission(int)/block", """
                // CraftBukkit start
                // Paper start - Thread Safe Vanilla Command permission checking
                com.mojang.brigadier.tree.CommandNode currentCommand = this.currentCommand.get(Thread.currentThread());
                if (currentCommand != null) {
                    return this.hasPermission(level, org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(currentCommand));
                    // Paper end - Thread Safe Vanilla Command permission checking
                }
                // CraftBukkit end

        """);
        source.insert("before CommandSourceStack/getPosition()", """
            // Paper start - Fix permission levels for command blocks
            private boolean forceRespectPermissionLevel() {
                return this.source == CommandSource.NULL || (this.source instanceof final net.minecraft.world.level.BaseCommandBlock commandBlock && commandBlock.getLevel().paperConfig().commandBlocks.forceFollowPermLevel);
            }
            // Paper end - Fix permission levels for command blocks

            // CraftBukkit start
            public boolean hasPermission(int i, String bukkitPermission) {
                // Paper start - Fix permission levels for command blocks
                final java.util.function.BooleanSupplier hasBukkitPerm = () -> this.source == CommandSource.NULL /*treat NULL as having all bukkit perms*/ || this.getBukkitSender().hasPermission(bukkitPermission); // lazily check bukkit perms to the benefit of custom permission setups
                // if the server is null, we must check the vanilla perm level system
                // if ignoreVanillaPermissions is true, we can skip vanilla perms and just run the bukkit perm check
                //noinspection ConstantValue
                if (this.getServer() == null || !this.getServer().server.ignoreVanillaPermissions) { // server & level are null for command function loading
                    final boolean hasPermLevel = this.permissionLevel >= i;
                    if (this.forceRespectPermissionLevel()) { // NULL CommandSource and command blocks (if setting is enabled) should always pass the vanilla perm check
                        return hasPermLevel && hasBukkitPerm.getAsBoolean();
                    } else { // otherwise check vanilla perm first then bukkit perm, matching upstream behavior
                        return hasPermLevel || hasBukkitPerm.getAsBoolean();
                    }
                }
                return hasBukkitPerm.getAsBoolean();
                // Paper end - Fix permission levels for command blocks
            }
            // CraftBukkit end

        """);
        source.replace("CommandSourceStack/broadcastToAdmins(Component)/call isOp", """
                        if (serverPlayer.commandSource() != this.source && serverPlayer.getBukkitEntity().hasPermission("minecraft.admin.command_feedback")) { // CraftBukkit
        """);
        source.replace("CommandSourceStack/broadcastToAdmins(Component)/access RULE_LOGADMINCOMMANDS", """
                if (this.source != this.server && this.server.getGameRules().getBoolean(GameRules.RULE_LOGADMINCOMMANDS) && !org.spigotmc.SpigotConfig.silentCommandBlocks) { // Spigot
        """);
        source.insert("head CommandSourceStack/sendFailure(Component)", """
                // Paper start - Add UnknownCommandEvent
                this.sendFailure(message, true);
            }
            public void sendFailure(Component message, boolean withStyle) {
                // Paper end - Add UnknownCommandEvent
        """);
        source.replace("CommandSourceStack/sendFailure(Component)/access RED", """
                    this.source.sendSystemMessage(withStyle ? Component.empty().append(message).withStyle(ChatFormatting.RED) : message); // Paper - Add UnknownCommandEvent
        """);
        source.insert("tail CommandSourceStack", """

            // Paper start
            @Override
            public CommandSourceStack getHandle() {
                return this;
            }
            // Paper end
            // CraftBukkit start
            public org.bukkit.command.CommandSender getBukkitSender() {
                return this.source.getBukkitSender(this);
            }
            // CraftBukkit end
            // Paper start - tell clients to ask server for suggestions for EntityArguments
            @Override
            public Collection<String> getSelectedEntities() {
                if (io.papermc.paper.configuration.GlobalConfiguration.get().commands.fixTargetSelectorTagCompletion && this.source instanceof ServerPlayer player) {
                    final Entity cameraEntity = player.getCamera();
                    final double pickDistance = player.entityInteractionRange();
                    final Vec3 min = cameraEntity.getEyePosition(1.0F);
                    final Vec3 viewVector = cameraEntity.getViewVector(1.0F);
                    final Vec3 max = min.add(viewVector.x * pickDistance, viewVector.y * pickDistance, viewVector.z * pickDistance);
                    final net.minecraft.world.phys.AABB aabb = cameraEntity.getBoundingBox().expandTowards(viewVector.scale(pickDistance)).inflate(1.0D, 1.0D, 1.0D);
                    final net.minecraft.world.phys.EntityHitResult hitResult = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(cameraEntity, min, max, aabb, (e) -> !e.isSpectator() && e.isPickable(), pickDistance * pickDistance);
                    return hitResult != null ? java.util.Collections.singletonList(hitResult.getEntity().getStringUUID()) : SharedSuggestionProvider.super.getSelectedEntities();
                }
                return SharedSuggestionProvider.super.getSelectedEntities();
            }
            // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
    }
}
