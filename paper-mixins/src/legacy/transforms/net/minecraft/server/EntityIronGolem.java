package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityIronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "after EntityIronGolem/D(Entity)/equal_to", "after EntityIronGolem/D(Entity)/type_cast",
            //?} else {
            /*"after EntityIronGolem/C(Entity)/equal_to", "after EntityIronGolem/C(Entity)/type_cast",
            *///?}
            """
                    this.setGoalTarget((EntityLiving) entity, org.bukkit.event.entity.EntityTargetLivingEntityEvent.TargetReason.COLLISION, true); // CraftBukkit - set reason
        """);
    }
}
