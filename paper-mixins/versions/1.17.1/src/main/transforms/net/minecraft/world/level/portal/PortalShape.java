package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access entity", """
        import net.minecraft.world.item.context.UseOnContext;
        """);
        source.replace("before PortalShape/createPortal()", "head PortalShape/createPortal()", """
            // Paper start - ItemActionContext param
            @Deprecated public boolean createPortal() { return this.createPortal(null); }
            public boolean createPortal(UseOnContext itemActionContext) {
                // Paper end
        """);
        source.replace("PortalShape/createPortal()/event", """
                PortalCreateEvent event = new PortalCreateEvent((java.util.List<org.bukkit.block.BlockState>) (java.util.List) blocks.getList(), bworld, itemActionContext == null || itemActionContext.getPlayer() == null ? null : itemActionContext.getPlayer().getBukkitEntity(), PortalCreateEvent.CreateReason.FIRE); // Paper - pass entity param
        """);
    }
}
