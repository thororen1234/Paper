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
        source.replace("EntityShulker/bw", """
            public static final DataWatcherObject<Byte> bw = DataWatcher.a(EntityShulker.class, DataWatcherRegistry.a); // PAIL: protected -> public, rename COLOR
        """);
        source.replace("head EntityShulker/D()", "after EntityShulker/D()/if", """
                if (!this.do_()) {
        """);
        source.replace("head EntityShulker/bW()", "tail EntityShulker/bW()", """
                return this.do_() ? SoundEffects.fH : SoundEffects.fG;
        """);
        source.replace("EntityShulker/a(NBTTagCompound)/call absent", """
                    this.datawatcher.set(EntityShulker.b, Optional.<BlockPosition>absent());
        """);
        source.replace("after EntityShulker/o()/call d", "before EntityShulker/o()/break", """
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
        source.replace("head EntityShulker/damageEntity(DamageSource, float)", "before EntityShulker/damageEntity(DamageSource, float)/entity", """
                if (this.do_()) {
        """);
        source.replace("before EntityShulker/block", "head EntityShulker/block", """
            private boolean do_() {
        """);
    }
}
