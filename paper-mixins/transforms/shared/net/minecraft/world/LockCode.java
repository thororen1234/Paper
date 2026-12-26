package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LockCode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LockCode/canUnlock(Player)", "    @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - use new variant for event compatibility\n");
        source.replace("LockCode/canUnlock(Player)/call isSpectator", """
                // Paper start - allow overriding key item
                return canUnlock(player, player.getMainHandItem());
            }
            public boolean canUnlock(Player player, final ItemStack item) {
                // Paper end - allow overriding key item
                return player.isSpectator() || this.unlocksWith(item); // Paper - allow overriding key item
        """);
    }
}
