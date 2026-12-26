package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MovingObjectPositionEntity", """

        // CraftBukkit start
        import net.minecraft.server.level.EntityPlayer;
        import net.minecraft.world.entity.Entity;
        import org.bukkit.entity.Ageable;
        import org.bukkit.entity.EntityType;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerEggThrowEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityEgg/a(MovingObjectPosition)/logical_complement", "before EntityEgg/a(MovingObjectPosition)/b0", """
                    boolean hatching = this.random.nextInt(8) == 0; // CraftBukkit
                    if (true) {
        """);
        source.replace("before EntityEgg/a(MovingObjectPosition)/i", "after EntityEgg/a(MovingObjectPosition)/entitychicken", """
                        // CraftBukkit start
                        if (!hatching) {
                            b0 = 0;
                        }
                        EntityType hatchingType = EntityType.CHICKEN;
        """);
        source.replace("before EntityEgg/a(MovingObjectPosition)/call setAgeRaw", "after EntityEgg/a(MovingObjectPosition)/call addEntity", """
                        Entity shooter = this.getShooter();
                        if (shooter instanceof EntityPlayer) {
                            PlayerEggThrowEvent event = new PlayerEggThrowEvent((Player) shooter.getBukkitEntity(), (org.bukkit.entity.Egg) this.getBukkitEntity(), hatching, b0, hatchingType);
                            this.world.getServer().getPluginManager().callEvent(event);

                            b0 = event.getNumHatches();
                            hatching = event.isHatching();
                            hatchingType = event.getHatchingType();
        """);
        source.insert("after EntityEgg/a(MovingObjectPosition)/for_loop", """

                        // Paper start
                        com.destroystokyo.paper.event.entity.ThrownEggHatchEvent event = new com.destroystokyo.paper.event.entity.ThrownEggHatchEvent((org.bukkit.entity.Egg) getBukkitEntity(), hatching, b0, hatchingType);
                        event.callEvent();

                        b0 = event.getNumHatches();
                        hatching = event.isHatching();
                        hatchingType = event.getHatchingType();
                        // Paper end


                        if (hatching) {
                            for (int i = 0; i < b0; ++i) {
                                Entity entity = world.getWorld().createEntity(new org.bukkit.Location(world.getWorld(), this.locX(), this.locY(), this.locZ(), this.yaw, 0.0F), hatchingType.getEntityClass());
                                if (entity.getBukkitEntity() instanceof Ageable) {
                                    ((Ageable) entity.getBukkitEntity()).setBaby();
                                }
                                world.getWorld().addEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG);
                            }
                        }
                        // CraftBukkit end
        """);
    }
}
