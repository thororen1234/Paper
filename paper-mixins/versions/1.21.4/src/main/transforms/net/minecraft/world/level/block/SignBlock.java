package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SignBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openTextEdit", """
                        this.openTextEdit(player, signBlockEntity, isFacingFrontText, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.INTERACT); // Paper - Add PlayerOpenSignEvent
        """);
        source.insert("before SignBlock/openTextEdit(Player, SignBlockEntity, boolean)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - Add PlayerOpenSignEvent
        """);
        source.insert("head SignBlock/openTextEdit(Player, SignBlockEntity, boolean)", """
                // Paper start - Add PlayerOpenSignEvent
                this.openTextEdit(player, signEntity, isFrontText, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.UNKNOWN);
            }
            public void openTextEdit(Player player, SignBlockEntity signEntity, boolean isFrontText, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause cause) {
                org.bukkit.entity.Player bukkitPlayer = (org.bukkit.entity.Player) player.getBukkitEntity();
                org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(signEntity.getLevel(), signEntity.getBlockPos());
                org.bukkit.craftbukkit.block.CraftSign<?> bukkitSign = (org.bukkit.craftbukkit.block.CraftSign<?>) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(bukkitBlock);
                io.papermc.paper.event.player.PlayerOpenSignEvent event = new io.papermc.paper.event.player.PlayerOpenSignEvent(
                    bukkitPlayer,
                    bukkitSign,
                    isFrontText ? org.bukkit.block.sign.Side.FRONT : org.bukkit.block.sign.Side.BACK,
                    cause);
                if (!event.callEvent()) return;
                if (org.bukkit.event.player.PlayerSignOpenEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    final org.bukkit.event.player.PlayerSignOpenEvent.Cause legacyCause = switch (cause) {
                        case PLACE -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.PLACE;
                        case PLUGIN -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.PLUGIN;
                        case INTERACT -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.INTERACT;
                        case UNKNOWN -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.UNKNOWN;
                    };
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerSignOpenEvent(player, signEntity, isFrontText, legacyCause)) {
                // Paper end - Add PlayerOpenSignEvent
                    return;
                }
                } // Paper - Add PlayerOpenSignEvent
        """);
        source.replace("head SignBlock/getTicker(Level, BlockState, BlockEntityType<T>)/block", "tail SignBlock/getTicker(Level, BlockState, BlockEntityType<T>)", """
                return null; // CraftBukkit - remove unnecessary sign ticking
        """);
    }
}
