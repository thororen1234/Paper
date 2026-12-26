package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSourceStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandSourceStack", "head CommandSourceStack", """
        public class CommandSourceStack implements SharedSuggestionProvider, com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource { // Paper
        """);
        source.replace("CommandSourceStack/currentCommand", """
            public java.util.Map<Thread, CommandNode> currentCommand = new java.util.concurrent.ConcurrentHashMap<>(); // CraftBukkit // Paper
            public boolean bypassSelectorPermissions = false; // Paper
        """);
        source.insert("before CommandSourceStack/hasPermission(int)", """
            // Paper start
            @Override
            public org.bukkit.entity.Entity getBukkitEntity() {
                return getEntity() != null ? getEntity().getBukkitEntity() : null;
            }

            @Override
            public org.bukkit.World getBukkitWorld() {
                return getLevel() != null ? getLevel().getWorld() : null;
            }

            @Override
            public org.bukkit.Location getBukkitLocation() {
                Vec3 pos = getPosition();
                org.bukkit.World world = getBukkitWorld();
                Vec2 rot = getRotation();
                return world != null && pos != null ? new org.bukkit.Location(world, pos.x, pos.y, pos.z, rot != null ? rot.y : 0, rot != null ? rot.x : 0) : null;
            }
            // Paper end

        """);
        source.replace("before CommandSourceStack/hasPermission(int)/currentCommand", "before CommandSourceStack/hasPermission(int)/if", """
                // Paper start - fix concurrency issue
                CommandNode currentCommand = this.currentCommand.get(Thread.currentThread());
        """);
        source.insert("after CommandSourceStack/hasPermission(int)/call hasPermission", """
                    // Paper end
        """);
        source.insert("head CommandSourceStack/sendFailure(Component)", """
                // Paper start
                this.sendFailure(message, true);
            }
            public void sendFailure(Component message, boolean withStyle) {
                // Paper end
        """);
        source.replace("CommandSourceStack/sendFailure(Component)/call empty", """
                    this.source.sendSystemMessage(withStyle ? Component.empty().append(message).withStyle(ChatFormatting.RED) : message); // Paper
        """);
        source.insert("tail CommandSourceStack", """
            // Paper start - override getSelectedEntities
            @Override
            public Collection<String> getSelectedEntities() {
                if (io.papermc.paper.configuration.GlobalConfiguration.get().commands.fixTargetSelectorTagCompletion && this.source instanceof ServerPlayer player) {
                    double pickDistance = player.gameMode.getGameModeForPlayer().isCreative() ? 5.0F : 4.5F;
                    Vec3 min = player.getEyePosition(1.0F);
                    Vec3 viewVector = player.getViewVector(1.0F);
                    Vec3 max = min.add(viewVector.x * pickDistance, viewVector.y * pickDistance, viewVector.z * pickDistance);
                    net.minecraft.world.phys.AABB aabb = player.getBoundingBox().expandTowards(viewVector.scale(pickDistance)).inflate(1.0D, 1.0D, 1.0D);
                    pickDistance = player.gameMode.getGameModeForPlayer().isCreative() ? 6.0F : pickDistance;
                    net.minecraft.world.phys.EntityHitResult hitResult = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player, min, max, aabb, (e) -> !e.isSpectator() && e.isPickable(), pickDistance);
                    return hitResult != null ? java.util.Collections.singletonList(hitResult.getEntity().getStringUUID()) : SharedSuggestionProvider.super.getSelectedEntities();
                }
                return SharedSuggestionProvider.super.getSelectedEntities();
            }
            // Paper end
        """);
    }
}
