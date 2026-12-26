package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemLeash implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        import org.bukkit.event.hanging.HangingPlaceEvent; // CraftBukkit
        """);
        source.insert("tail ItemLeash/a(EntityHuman, World, BlockPosition)/block [4/4]", """

                            // CraftBukkit start - fire HangingPlaceEvent
                            HangingPlaceEvent event = new HangingPlaceEvent((org.bukkit.entity.Hanging) entityleash.getBukkitEntity(), entityhuman != null ? (org.bukkit.entity.Player) entityhuman.getBukkitEntity() : null, world.getWorld().getBlockAt(i, j, k), org.bukkit.block.BlockFace.SELF);
                            world.getServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                entityleash.die();
                                return EnumInteractionResult.PASS;
                            }
                            // CraftBukkit end
        """);
        source.insert("after ItemLeash/a(EntityHuman, World, BlockPosition)/if [2/2]", """

                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerLeashEntityEvent(entityinsentient, entityleash, entityhuman).isCancelled()) {
                            continue;
                        }
                        // CraftBukkit end
        """);
    }
}
