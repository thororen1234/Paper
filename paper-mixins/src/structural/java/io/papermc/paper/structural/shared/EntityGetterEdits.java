package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityGetterEdits {

    private EntityGetterEdits() {
    }

    public static void findNearbyPlayers(final Source source) {
        source.insert("before EntityGetter/getNearestPlayer(Entity, double)", """
            // Paper start
            default List<org.bukkit.entity.HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, boolean notSpectator) {
                return findNearbyBukkitPlayers(x, y, z, radius, notSpectator ? EntitySelector.NO_SPECTATORS : net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR);
            }

            default List<org.bukkit.entity.HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, @Nullable Predicate<Entity> predicate) {
                com.google.common.collect.ImmutableList.Builder<org.bukkit.entity.HumanEntity> builder = com.google.common.collect.ImmutableList.builder();

                for (Player human : this.players()) {
                    if (predicate == null || predicate.test(human)) {
                        double distanceSquared = human.distanceToSqr(x, y, z);

                        if (radius < 0.0D || distanceSquared < radius * radius) {
                            builder.add(human.getBukkitEntity());
                        }
                    }
                }

                return builder.build();
            }
            // Paper end

        """);
    }
}
