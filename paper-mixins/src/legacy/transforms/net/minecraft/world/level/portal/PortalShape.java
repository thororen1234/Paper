package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.19.4 {
            "before access LevelAccessor",
            //?} else {
            /*"after access entity",
            *///?}
            """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.replace("before PortalShape/createPortalBlocks()", "head PortalShape/createPortalBlocks()", """
            // Paper start - ItemActionContext param
            @Deprecated public boolean createPortalBlocks() { return this.createPortalBlocks(null); }
            public boolean createPortalBlocks(UseOnContext itemActionContext) {
                // Paper end
        """);
        source.replace("PortalShape/createPortalBlocks()/event", """
                PortalCreateEvent event = new PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blocks.getList(), bworld, itemActionContext == null || itemActionContext.getPlayer() == null ? null : itemActionContext.getPlayer().getBukkitEntity(), PortalCreateEvent.CreateReason.FIRE); // Paper - pass entity param
        """);
    }
}
