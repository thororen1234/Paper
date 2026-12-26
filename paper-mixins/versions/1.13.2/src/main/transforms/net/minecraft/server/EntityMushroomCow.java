package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.player.PlayerShearEntityEvent;
        // CraftBukkit end
        """);
        source.insert("before EntityMushroomCow/a(EntityHuman, EnumHand)/divide", """
                    // CraftBukkit start
                    PlayerShearEntityEvent event = new PlayerShearEntityEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), this.getBukkitEntity());
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.replace("before EntityMushroomCow/a(EntityHuman, EnumHand)/call die", "after EntityMushroomCow/a(EntityHuman, EnumHand)/entitycow", """
                        // this.die(); // CraftBukkit - moved down
                        EntityCow entitycow = EntityTypes.COW.create(world); // Paper
        """);
        source.replace("EntityMushroomCow/a(EntityHuman, EnumHand)/call addEntity [1/2]", """
                        // CraftBukkit start
                        if (CraftEventFactory.callEntityTransformEvent(this, entitycow, EntityTransformEvent.TransformReason.SHEARED).isCancelled()) {
                            return false;
                        }
                        if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entitycow.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.SHEARED).callEvent()) return false; // Paper
                        this.world.addEntity(entitycow, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SHEARED);

                        this.die(); // CraftBukkit - from above
                        // CraftBukkit end
        """);
        source.replace("head EntityMushroomCow/createChild(EntityAgeable)", "tail EntityMushroomCow/createChild(EntityAgeable)", """
                return EntityTypes.MOOSHROOM.create(world); // Paper
        """);
    }
}
