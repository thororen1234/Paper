package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use org", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityMushroomCow/a(EntityHuman, EnumHand)/access SHEARS", """
                        // CraftBukkit start
                        if (!CraftEventFactory.handlePlayerShearEntityEvent(entityhuman, this, itemstack, enumhand)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityMushroomCow/a(EntityHuman, EnumHand)/call die", """
                            // this.die(); // CraftBukkit - moved down
        """);
        source.replace("after EntityMushroomCow/a(EntityHuman, EnumHand)/call isInvulnerable", "after EntityMushroomCow/a(EntityHuman, EnumHand)/call addEntity [1/2]", """
                            // CraftBukkit start
                            if (CraftEventFactory.callEntityTransformEvent(this, entitycow, EntityTransformEvent.TransformReason.SHEARED).isCancelled()) {
                                return false;
                            }
                            if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entitycow.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.SHEARED).callEvent()) return false; // Paper
                            this.world.addEntity(entitycow, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SHEARED);

                            this.die(); // CraftBukkit - from above
                            // CraftBukkit end
        """);
    }
}
