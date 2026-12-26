package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TraderLlama implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TraderLlama/maybeDespawn()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("TraderLlama/TraderLlamaDefendWanderingTraderGoal/start()/access mob", """
                    this.mob.setTarget(this.ownerLastHurtBy, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_OWNER, true); // CraftBukkit
        """);
    }
}
