package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PortalShape/createPortalBlocks()", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper
        """);
        source.insert("head PortalShape/createPortalBlocks()",
        //? if >= 1.20.6 {
            """
                // Paper start - UseOnContext param
                return this.createPortalBlocks(null);
            }

            public boolean createPortalBlocks(@Nullable net.minecraft.world.item.context.UseOnContext useOnContext) {
                // Paper end - UseOnContext param
        """);
        //?} else {
        /*    """
                // Paper start - UseOnContext param
                return this.createPortalBlocks(null);
            }

            public boolean createPortalBlocks(net.minecraft.world.item.context.UseOnContext useOnContext) {
                // Paper end - UseOnContext param
        """);
        *///?}
        source.replace("PortalShape/createPortalBlocks()/event", """
                PortalCreateEvent event = new PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blocks.getList(), bworld, useOnContext == null || useOnContext.getPlayer() == null ? null : useOnContext.getPlayer().getBukkitEntity(), PortalCreateEvent.CreateReason.FIRE); // Paper - pass entity param
        """);
    }
}
