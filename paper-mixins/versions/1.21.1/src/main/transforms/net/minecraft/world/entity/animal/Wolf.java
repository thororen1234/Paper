package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Wolf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Wolf/mobInteract(Player, InteractionHand)/call getCollarColor", """
                                    // Paper start - Add EntityDyeEvent and CollarColorable interface
                                    final io.papermc.paper.event.entity.EntityDyeEvent event = new io.papermc.paper.event.entity.EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte) enumcolor.getId()), ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity());
                                    if (!event.callEvent()) {
                                        return InteractionResult.FAIL;
                                    }
                                    enumcolor = DyeColor.byId(event.getColor().getWoolData());
                                    // Paper end - Add EntityDyeEvent and CollarColorable interface

        """);
    }
}
