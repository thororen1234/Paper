package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.20.6 {
        source.replace("after SignBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call mayBuild", "after SignBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call openTextEdit", """
                        this.openTextEdit(player, tileentitysign, flag, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.INTERACT); // Paper - Add PlayerOpenSignEvent
        """);
        //?} else {
        /*source.replace("SignBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call openTextEdit", """
                            this.openTextEdit(player, tileentitysign, flag1, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.INTERACT); // Paper - Add PlayerOpenSignEvent
        """);
        *///?}
        source.insert("before SignBlock/openTextEdit(Player, SignBlockEntity, boolean)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - Add PlayerOpenSignEvent
        """);
        source.replace("head SignBlock/openTextEdit(Player, SignBlockEntity, boolean)", "tail SignBlock/openTextEdit(Player, SignBlockEntity, boolean)", """
                // Paper start - Add PlayerOpenSignEvent
                this.openTextEdit(player, blockEntity, front, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause.UNKNOWN);
        """);
        source.replace("after SignBlock/openTextEdit(Player, SignBlockEntity, boolean)", "before SignBlock/openTextEdit(Player, SignBlockEntity, boolean, org.bukkit.event.player.PlayerSignOpenEvent.Cause)/return", """
            public void openTextEdit(Player entityhuman, SignBlockEntity tileentitysign, boolean flag, io.papermc.paper.event.player.PlayerOpenSignEvent.Cause cause) {
                org.bukkit.entity.Player bukkitPlayer = (org.bukkit.entity.Player) entityhuman.getBukkitEntity();
                org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(tileentitysign.getLevel(), tileentitysign.getBlockPos());
                org.bukkit.craftbukkit.block.CraftSign<?> bukkitSign = (org.bukkit.craftbukkit.block.CraftSign<?>) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(bukkitBlock);
                io.papermc.paper.event.player.PlayerOpenSignEvent event = new io.papermc.paper.event.player.PlayerOpenSignEvent(
                    bukkitPlayer,
                    bukkitSign,
                    flag ? org.bukkit.block.sign.Side.FRONT : org.bukkit.block.sign.Side.BACK,
                    cause);
                if (!event.callEvent()) return;
                if (org.bukkit.event.player.PlayerSignOpenEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    final org.bukkit.event.player.PlayerSignOpenEvent.Cause legacyCause = switch (cause) {
                        case PLACE -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.PLACE;
                        case PLUGIN -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.PLUGIN;
                        case INTERACT -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.INTERACT;
                        case UNKNOWN -> org.bukkit.event.player.PlayerSignOpenEvent.Cause.UNKNOWN;
                    };
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerSignOpenEvent(entityhuman, tileentitysign, flag, legacyCause)) {
                // Paper end - Add PlayerOpenSignEvent
        """);
        source.replace("after SignBlock/openTextEdit(Player, SignBlockEntity, boolean, org.bukkit.event.player.PlayerSignOpenEvent.Cause)/if", "before SignBlock/openTextEdit(Player, SignBlockEntity, boolean, org.bukkit.event.player.PlayerSignOpenEvent.Cause)/call getUUID", """
                } // Paper - Add PlayerOpenSignEvent
        """);
    }
}
