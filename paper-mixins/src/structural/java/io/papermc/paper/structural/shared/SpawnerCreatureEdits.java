package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class SpawnerCreatureEdits {

    private SpawnerCreatureEdits() {
    }

    public static void applyWorldSpawnLimits(final Source source) {
        source.insert("before SpawnerCreature/a(WorldServer, boolean, boolean, boolean)/call d", """
                       // CraftBukkit start - Use per-world spawn limits
                        int limit = enumcreaturetype.b();
                        switch (enumcreaturetype) {
                            case MONSTER:
                                limit = worldserver.getWorld().getMonsterSpawnLimit();
                                break;
                            case CREATURE:
                                limit = worldserver.getWorld().getAnimalSpawnLimit();
                                break;
                            case WATER_CREATURE:
                                limit = worldserver.getWorld().getWaterAnimalSpawnLimit();
                                break;
                            case AMBIENT:
                                limit = worldserver.getWorld().getAmbientSpawnLimit();
                                break;
                        }

                        if (limit == 0) {
                            continue;
                        }
                        int mobcnt = 0; // Spigot
                        // CraftBukkit end

        """);
    }
}
