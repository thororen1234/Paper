package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseContainerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BaseContainerBlockEntity/load(CompoundTag)/int_literal", "after BaseContainerBlockEntity/load(CompoundTag)/call fromJson", """
                    this.name = io.papermc.paper.util.MCUtil.getBaseComponentFromNbt("CustomName", nbt); // Paper - Catch ParseException
        """);
        source.replace("head BaseContainerBlockEntity/canOpen(Player)", "tail BaseContainerBlockEntity/canOpen(Player)", """
                return BaseContainerBlockEntity.canUnlock(player, this.lockKey, this.getDisplayName(), this); // Paper - Add BlockLockCheckEvent
        """);
        source.insert("before BaseContainerBlockEntity/canUnlock(Player, LockCode, Component)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Add BlockLockCheckEvent
        """);
        source.insert("head BaseContainerBlockEntity/canUnlock(Player, LockCode, Component)", """
                // Paper start - Add BlockLockCheckEvent
                return canUnlock(player, lock, containerName, null);
            }
            public static boolean canUnlock(Player player, LockCode lock, Component containerName, @Nullable BlockEntity blockEntity) {
                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && blockEntity != null && blockEntity.getLevel() != null && blockEntity.getLevel().getBlockEntity(blockEntity.getBlockPos()) == blockEntity) {
                    final org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(blockEntity.getLevel(), blockEntity.getBlockPos());
                    net.kyori.adventure.text.Component lockedMessage = net.kyori.adventure.text.Component.translatable("container.isLocked", io.papermc.paper.adventure.PaperAdventure.asAdventure(containerName));
                    net.kyori.adventure.sound.Sound lockedSound = net.kyori.adventure.sound.Sound.sound(org.bukkit.Sound.BLOCK_CHEST_LOCKED, net.kyori.adventure.sound.Sound.Source.BLOCK, 1.0F, 1.0F);
                    final io.papermc.paper.event.block.BlockLockCheckEvent event = new io.papermc.paper.event.block.BlockLockCheckEvent(block, (io.papermc.paper.block.LockableTileState) block.getState(), serverPlayer.getBukkitEntity(), lockedMessage, lockedSound);
                    event.callEvent();
                    if (event.getResult() == org.bukkit.event.Event.Result.ALLOW) {
                        return true;
                    } else if (event.getResult() == org.bukkit.event.Event.Result.DENY || (!player.isSpectator() && !lock.unlocksWith(event.isUsingCustomKeyItemStack() ? org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getKeyItem()) : player.getMainHandItem()))) {
                        if (event.getLockedMessage() != null) {
                            event.getPlayer().sendActionBar(event.getLockedMessage());
                        }
                        if (event.getLockedSound() != null) {
                            event.getPlayer().playSound(event.getLockedSound());
                        }
                        return false;
                    } else {
                        return true;
                    }
                } else { // logic below is replaced by logic above
                // Paper end - Add BlockLockCheckEvent
        """);
        source.replace("after BaseContainerBlockEntity/canUnlock(Player, LockCode, Component)/parenthesized", "after BaseContainerBlockEntity/canUnlock(Player, LockCode, Component)/string_literal", """
                    player.displayClientMessage(Component.translatable("container.isLocked", containerName), true); // Paper - diff on change
        """);
        source.insert("tail BaseContainerBlockEntity/canUnlock(Player, LockCode, Component)", """
                } // Paper - Add BlockLockCheckEvent
        """);
    }
}
