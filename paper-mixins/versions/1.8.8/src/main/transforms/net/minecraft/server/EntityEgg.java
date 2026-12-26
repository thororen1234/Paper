package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.entity.Ageable;
        import org.bukkit.entity.EntityType;
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerEggThrowEvent;
        // CraftBukkit end
        """);
        source.replace("before EntityEgg/a(MovingObjectPosition)/conditional_and", "after EntityEgg/a(MovingObjectPosition)/b0", """
                // CraftBukkit start - Fire PlayerEggThrowEvent
                boolean hatching = !this.world.isClientSide && this.random.nextInt(8) == 0;
                int numHatching = (this.random.nextInt(32) == 0) ? 4 : 1;
                if (!hatching) {
                    numHatching = 0;
                }
        """);
        source.replace("EntityEgg/a(MovingObjectPosition)/if [3/4]", """
                EntityType hatchingType = EntityType.CHICKEN;
        """);
        source.replace("before EntityEgg/a(MovingObjectPosition)/i", "after EntityEgg/a(MovingObjectPosition)/entitychicken", """
                Entity shooter = this.getShooter();
                if (shooter instanceof EntityPlayer) {
                    Player player = (shooter == null) ? null : (Player) shooter.getBukkitEntity();
        """);
        source.replace("before EntityEgg/a(MovingObjectPosition)/call setAgeRaw", "tail EntityEgg/a(MovingObjectPosition)/block [3/7]", """
                    PlayerEggThrowEvent event = new PlayerEggThrowEvent(player, (org.bukkit.entity.Egg) this.getBukkitEntity(), hatching, (byte) numHatching, hatchingType);
                    this.world.getServer().getPluginManager().callEvent(event);

                    hatching = event.isHatching();
                    numHatching = event.getNumHatches();
                    hatchingType = event.getHatchingType();
        """);
        source.insert("after EntityEgg/a(MovingObjectPosition)/if [2/4]", """

                if (hatching) {
                    for (int k = 0; k < numHatching; k++) {
                        Entity entity = world.getWorld().createEntity(new org.bukkit.Location(world.getWorld(), this.locX, this.locY, this.locZ, this.yaw, 0.0F), hatchingType.getEntityClass());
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
