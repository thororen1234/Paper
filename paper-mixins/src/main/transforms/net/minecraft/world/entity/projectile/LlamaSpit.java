package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LlamaSpit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LlamaSpit/tick()/call hitTargetOrDeflectSelf", "        this.preHitTargetOrDeflectSelf(hitResult); // CraftBukkit - projectile hit event\n");
        source.replace("LlamaSpit/tick()/call discard [1/2]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LlamaSpit/tick()/call discard [2/2]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LlamaSpit/onHitBlock(BlockHitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
