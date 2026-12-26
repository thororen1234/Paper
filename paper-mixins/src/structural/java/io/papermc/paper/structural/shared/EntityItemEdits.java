package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityItemEdits {

    private EntityItemEdits() {
    }

    public static void fireLegacyPickupEvent(final Source source) {
        source.insert("before EntityItem/d(EntityHuman)/minus", """
                    // CraftBukkit start - fire PlayerPickupItemEvent
                    int canHold = entityhuman.inventory.canHold(itemstack);
                    int remaining = i - canHold;
                    boolean flyAtPlayer = false; // Paper

                    // Paper start
                    if (this.pickupDelay <= 0) {
                        PlayerAttemptPickupItemEvent attemptEvent = new PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        this.world.getServer().getPluginManager().callEvent(attemptEvent);

                        flyAtPlayer = attemptEvent.getFlyAtPlayer();
                        if (attemptEvent.isCancelled()) {
                            if (flyAtPlayer) {
                                entityhuman.receive(this, i);
                            }

                            return;
                        }
                    }
                    // Paper end

                    if (this.pickupDelay <= 0 && canHold > 0) {
                        itemstack.setCount(canHold);
                        // Call legacy event
                        PlayerPickupItemEvent playerEvent = new PlayerPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        playerEvent.setCancelled(!entityhuman.canPickUpLoot);
                        this.world.getServer().getPluginManager().callEvent(playerEvent);
                        flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
                        if (playerEvent.isCancelled()) {
                            // Paper Start
                            if (flyAtPlayer) {
                                entityhuman.receive(this, i);
                            }
                            // Paper End
                            return;
                        }

                        // Call newer event afterwards
                        EntityPickupItemEvent entityEvent = new EntityPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        entityEvent.setCancelled(!entityhuman.canPickUpLoot);
                        this.world.getServer().getPluginManager().callEvent(entityEvent);
                        if (entityEvent.isCancelled()) {
                            return;
                        }

                        itemstack.setCount(canHold + remaining);

                        // Possibly < 0; fix here so we do not have to modify code below
                        this.pickupDelay = 0;
                    }
                    // CraftBukkit end

        """);
    }

    public static void firePickupEvent(final Source source, final String location) {
        source.insert(location, """
                    // CraftBukkit start - fire PlayerPickupItemEvent
                    int canHold = entityhuman.inventory.canHold(itemstack);
                    int remaining = i - canHold;
                    boolean flyAtPlayer = false; // Paper

                    // Paper start
                    if (this.pickupDelay <= 0) {
                        PlayerAttemptPickupItemEvent attemptEvent = new PlayerAttemptPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        this.world.getServer().getPluginManager().callEvent(attemptEvent);

                        flyAtPlayer = attemptEvent.getFlyAtPlayer();
                        if (attemptEvent.isCancelled()) {
                            if (flyAtPlayer) {
                                entityhuman.receive(this, i);
                            }

                            return;
                        }
                    }
                    // Paper end

                    if (this.pickupDelay <= 0 && canHold > 0) {
                        itemstack.setCount(canHold);
                        // Call legacy event
                        PlayerPickupItemEvent playerEvent = new PlayerPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        playerEvent.setCancelled(!entityhuman.canPickUpLoot);
                        this.world.getServer().getPluginManager().callEvent(playerEvent);
                        flyAtPlayer = playerEvent.getFlyAtPlayer(); // Paper
                        if (playerEvent.isCancelled()) {
                            itemstack.setCount(i); // SPIGOT-5294 - restore count
                            // Paper Start
                            if (flyAtPlayer) {
                                entityhuman.receive(this, i);
                            }
                            // Paper End
                            return;
                        }

                        // Call newer event afterwards
                        EntityPickupItemEvent entityEvent = new EntityPickupItemEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), (org.bukkit.entity.Item) this.getBukkitEntity(), remaining);
                        entityEvent.setCancelled(!entityhuman.canPickUpLoot);
                        this.world.getServer().getPluginManager().callEvent(entityEvent);
                        if (entityEvent.isCancelled()) {
                            itemstack.setCount(i); // SPIGOT-5294 - restore count
                            return;
                        }

                        itemstack.setCount(canHold + remaining); // = i

                        // Possibly < 0; fix here so we do not have to modify code below
                        this.pickupDelay = 0;
                    } else if (this.pickupDelay == 0) {
                        // ensure that the code below isn't triggered if canHold says we can't pick the items up
                        this.pickupDelay = -1;
                    }
                    // CraftBukkit end

        """);
    }
}
