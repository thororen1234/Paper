package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityShulker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.event.entity.EntityTeleportEvent;
        // CraftBukkit end
        """);
        //? if >= 1.13.2 {
        source.replace("after EntityShulker/l()/call q", "before EntityShulker/l()/break",
        //?} else {
        /*source.replace("EntityShulker/a(NBTTagCompound)/call absent", """
                    this.datawatcher.set(EntityShulker.b, Optional.<BlockPosition>absent());
        """);
        source.insert("after EntityShulker/B_()/call getZ", """
                    if (valid) world.entityJoinedWorld(this, false); // CraftBukkit
        """);
        source.replace("after EntityShulker/p()/call d", "before EntityShulker/p()/break",
        *///?}
            """
                                    // CraftBukkit start
                                    EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), this.getBukkitEntity().getLocation(), new Location(this.world.getWorld(), blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()));
                                    this.world.getServer().getPluginManager().callEvent(teleport);
                                    if (!teleport.isCancelled()) {
                                        Location to = teleport.getTo();
                                        blockposition1 = new BlockPosition(to.getX(), to.getY(), to.getZ());

                                        this.datawatcher.set(EntityShulker.a, enumdirection);
                                        flag = true;
                                    }
                                    // CraftBukkit end
        """);
        //? if >= 1.13.2 {
        source.insert("after EntityShulker/a(DataWatcherObject<?>)/call getZ", """
                        if (valid) world.entityJoinedWorld(this, false); // CraftBukkit
        """);
        //?}
    }
}
