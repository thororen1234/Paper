package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseContainerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BaseContainerBlockEntity/canOpen(Player)/call canUnlock", """
                return org.bukkit.craftbukkit.event.CraftEventFactory.callBlockLockCheckEvent(this, this.lockKey, this.getDisplayName(), player); // Paper - Call BlockLockCheckEvent
        """);
        source.insert("before BaseContainerBlockEntity/sendChestLockedNotifications(Vec3, Player, Component)/call level", """
                // Paper start - BlockLockCheckEvent
                if (org.bukkit.craftbukkit.event.CraftEventFactory.sendChestLockedNotifications(pos)) {
                    return;
                }
                // Paper end - BlockLockCheckEvent
        """);
        source.replace("BaseContainerBlockEntity/sendChestLockedNotifications(Vec3, Player, Component)/call translatable", """
                player.sendOverlayMessage(Component.translatable("container.isLocked", displayName)); // Paper - diff on change
        """);
        source.replace("BaseContainerBlockEntity/sendChestLockedNotifications(Vec3, Player, Component)/call x", """
                    level.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 1.0F); // Paper - diff on change
        """);
        source.insert("after BaseContainerBlockEntity/getLootContext(ServerLevel)", """

            // CraftBukkit start
            @Override
            public org.bukkit.@Nullable Location getLocation() {
                if (this.level == null) return null;
                return org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.worldPosition, this.level);
            }
            // CraftBukkit end
        """);
    }
}
