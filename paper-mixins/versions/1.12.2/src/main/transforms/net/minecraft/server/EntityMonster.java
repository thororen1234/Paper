package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMonster implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.EntityCombustByEntityEvent; // CraftBukkit
        """);
        source.replace("EntityMonster/B(Entity)/call setOnFire", """
                        // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                        EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), j * 4);
                        org.bukkit.Bukkit.getPluginManager().callEvent(combustEvent);

                        if (!combustEvent.isCancelled()) {
                            entity.setOnFire(combustEvent.getDuration());
                        }
                        // CraftBukkit end
        """);
        source.replace("before EntityMonster/s_()/i", "before EntityMonster/s_()/call X", """
                    //int i = this.world.getLightLevel(blockposition); // Paper
                    boolean passes; // Paper
        """);
        source.replace("EntityMonster/s_()/assignment", """
                        passes = !world.isLightLevel(blockposition, this.random.nextInt(9)); // Paper
        """);
        source.replace("after EntityMonster/s_()/use j", "after EntityMonster/s_()/if [2/2]", """
                    } else { passes = !world.isLightLevel(blockposition, this.random.nextInt(9)); } // Paper
        """);
        source.replace("EntityMonster/s_()/less_than_equal", """
                    return passes; // Paper
        """);
    }
}
