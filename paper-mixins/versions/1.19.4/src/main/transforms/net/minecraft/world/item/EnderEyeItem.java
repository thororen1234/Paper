package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderEyeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EnderEyeItem/useOn(UseOnContext)/iblockdata1", """
                        // Paper start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(context.getPlayer(), blockposition, iblockdata1).isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("EnderEyeItem/useOn(UseOnContext)/player", """
                            for (ServerPlayer player : world.spigotConfig.endPortalSoundRadius > 0 ? ((ServerLevel) world).players() : world.getServer().getPlayerList().players) { // Paper
        """);
    }
}
