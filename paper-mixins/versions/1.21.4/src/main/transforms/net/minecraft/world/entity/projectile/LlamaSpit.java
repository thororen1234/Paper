package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LlamaSpit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LlamaSpit/tick()/use hitResultOnMoveVector", """
                this.preHitTargetOrDeflectSelf(hitResultOnMoveVector); // CraftBukkit - projectile hit event
        """);
        source.replace("after LlamaSpit/tick()/call level", "before LlamaSpit/tick()/call isInWaterOrBubble", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("after LlamaSpit/tick()/call isInWaterOrBubble", "tail LlamaSpit/tick()/block [3/4]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LlamaSpit/onHitBlock(BlockHitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
