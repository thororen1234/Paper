package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SignBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openTextEdit", """
                            this.openTextEdit(player, sign, textSlot, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.INTERACT); // Paper - Add PlayerOpenSignEvent
        """);
        source.insert("before SignBlock/openTextEdit(Player, SignBlockEntity, SignTextSlot)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Add PlayerOpenSignEvent
        """);
        source.insert("before SignBlock/openTextEdit(Player, SignBlockEntity, SignTextSlot)/call getUUID", """
                // Paper start - Add PlayerOpenSignEvent
                this.openTextEdit(player, sign, slot, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.UNKNOWN);
            }

            public void openTextEdit(Player player, SignBlockEntity sign, SignTextSlot slot, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause cause) {
                org.bukkit.entity.Player bukkitPlayer = (org.bukkit.entity.Player) player.getBukkitEntity();
                org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(sign.getLevel(), sign.getBlockPos());
                org.bukkit.craftbukkit.block.CraftSign<?> bukkitSign = (org.bukkit.craftbukkit.block.CraftSign<?>) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(bukkitBlock);
                io.papermc.paper.event.player.PlayerOpenSignEvent event = new io.papermc.paper.event.player.PlayerOpenSignEvent(
                    bukkitPlayer,
                    bukkitSign,
                    org.bukkit.craftbukkit.block.sign.CraftSignSide.fromVanilla(slot),
                    cause);
                if (!event.callEvent()) return;
                if (org.bukkit.event.player.PlayerSignOpenEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    final org.bukkit.event.player.PlayerSignOpenEvent.Cause legacyCause = switch (cause) {
                        case PLACE -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.PLACE;
                        case PLUGIN -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.PLUGIN;
                        case INTERACT -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.INTERACT;
                        case UNKNOWN -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.UNKNOWN;
                    };
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerSignOpenEvent(player, sign, slot, legacyCause)) {
                // Paper end - Add PlayerOpenSignEvent
                    return;
                }
                } // Paper - Add PlayerOpenSignEvent
        """);
        source.replace("SignBlock/getTicker(Level, BlockState, BlockEntityType<T>)/call createTickerHelper", """
                return null; // CraftBukkit - remove unnecessary sign ticking
        """);
        source.replace("SignBlock/setPlacedBy(Level, BlockPos, BlockState, LivingEntity, ItemStack)/call openTextEdit", """
                    // sign.openTextEdit(player, signEntity, SignTextSlot.FRONT, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.PLACE); // Paper - Add PlayerOpenSignEvent - call later in ItemStack#useOn
        """);
    }
}
