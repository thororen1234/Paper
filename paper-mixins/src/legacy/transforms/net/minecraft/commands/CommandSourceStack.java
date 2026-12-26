package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSourceStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandSourceStack", "before CommandSourceStack/ERROR_NOT_PLAYER", """
        public class CommandSourceStack implements ExecutionCommandSource<CommandSourceStack>, SharedSuggestionProvider, io.papermc.paper.command.brigadier.PaperCommandSourceStack { // Paper - Brigadier API
        """);
        source.replace("CommandSourceStack/currentCommand", """
            public java.util.Map<Thread, CommandNode> currentCommand = new java.util.concurrent.ConcurrentHashMap<>(); // CraftBukkit // Paper - Thread Safe Vanilla Command permission checking
            public boolean bypassSelectorPermissions = false; // Paper - add bypass for selector permissions
        """);
        source.replace("before CommandSourceStack/hasPermission(int)/currentCommand", "before CommandSourceStack/hasPermission(int)/if", """
                // Paper start - Thread Safe Vanilla Command permission checking
                CommandNode currentCommand = this.currentCommand.get(Thread.currentThread());
        """);
        source.insert("after CommandSourceStack/hasPermission(int)/call hasPermission", """
                    // Paper end - Thread Safe Vanilla Command permission checking
        """);
        source.replace("after CommandSourceStack/hasPermission(int)", "before CommandSourceStack/hasPermission(int, String)", """

            // Paper start - Fix permission levels for command blocks
            private boolean forceRespectPermissionLevel() {
                return this.source == CommandSource.NULL || (this.source instanceof final net.minecraft.world.level.BaseCommandBlock commandBlock && commandBlock.getLevel().paperConfig().commandBlocks.forceFollowPermLevel);
            }
            // Paper end - Fix permission levels for command blocks

            // CraftBukkit start
        """);
        source.replace("head CommandSourceStack/hasPermission(int, String)", "tail CommandSourceStack/hasPermission(int, String)", """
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
        """);
        source.insert("head CommandSourceStack/sendFailure(Component)", """
                // Paper start - Add UnknownCommandEvent
                this.sendFailure(message, true);
            }
            public void sendFailure(Component message, boolean withStyle) {
                // Paper end - Add UnknownCommandEvent
        """);
        source.replace("CommandSourceStack/sendFailure(Component)/call empty", """
                    this.source.sendSystemMessage(withStyle ? Component.empty().append(message).withStyle(ChatFormatting.RED) : message); // Paper - Add UnknownCommandEvent
        """);
        source.replace("after CommandSourceStack/isSilent()", "before CommandSourceStack/getBukkitSender()", """

            // Paper start
            @Override
            public CommandSourceStack getHandle() {
                return this;
            }
            // Paper end
            // CraftBukkit start
        """);
        source.insert("tail CommandSourceStack",
        //? if >= 1.21.1 {
            """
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
        //?} else {
        /*    """
            // Paper start - tell clients to ask server for suggestions for EntityArguments
            @Override
            public Collection<String> getSelectedEntities() {
                if (io.papermc.paper.configuration.GlobalConfiguration.get().commands.fixTargetSelectorTagCompletion && this.source instanceof ServerPlayer player) {
                    final Entity cameraEntity = player.getCamera();
                    final double pickDistance = player.gameMode.getGameModeForPlayer().isCreative() ? 6.0F : 4.5F;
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
        *///?}
    }
}
