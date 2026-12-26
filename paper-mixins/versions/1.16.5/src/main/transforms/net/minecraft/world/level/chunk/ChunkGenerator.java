package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Codec", """
        import io.papermc.paper.event.world.StructureLocateEvent; // Paper - Add import due to naming conflict.
        """);
        source.insert("after ChunkGenerator/findNearestMapFeature(WorldServer, StructureGenerator<?>, BlockPosition, int, boolean)/i", """
                // Paper start
                org.bukkit.World world = worldserver.getWorld();
                org.bukkit.Location originLocation = new org.bukkit.Location(world, blockposition.getX(), blockposition.getY(), blockposition.getZ());
                StructureLocateEvent event = new StructureLocateEvent(world, originLocation, org.bukkit.StructureType.getStructureTypes().get(structuregenerator.i()), i, flag);
                if(!event.callEvent()) return null;
                // If event call set a final location, skip structure finding and just return set result.
                if(event.getResult() != null) return new BlockPosition(event.getResult().getBlockX(), event.getResult().getBlockY(), event.getResult().getBlockZ());
                // Get origin location (re)defined by event call.
                blockposition = new BlockPosition(event.getOrigin().getBlockX(), event.getOrigin().getBlockY(), event.getOrigin().getBlockZ());
                // Get world (re)defined by event call.
                worldserver = ((org.bukkit.craftbukkit.CraftWorld) event.getOrigin().getWorld()).getHandle();
                // Get radius and whether to find unexplored structures (re)defined by event call.
                i = event.getRadius();
                flag = event.shouldFindUnexplored();
                structuregenerator = StructureGenerator.a.get(event.getType().getName());
                // Paper end
        """);
        source.insert("before ChunkGenerator/findNearestMapFeature(WorldServer, StructureGenerator<?>, BlockPosition, int, boolean)/structuresettingsfeature", """
                    updateStructureSettings(worldserver, structureSettings); // Spigot
        """);
        source.replace("ChunkGenerator/createStructures(IRegistryCustom, StructureManager, IChunkAccess, DefinedStructureManager, long)/call get", """
                    // CraftBukkit start
                    StructureFeature<?, ?> structurefeature = (StructureFeature) supplier.get();
                    if (structurefeature.c == StructureGenerator.STRONGHOLD) {
                        synchronized (structurefeature) {
                            this.a(structurefeature, iregistrycustom, structuremanager, ichunkaccess, definedstructuremanager, i, chunkcoordintpair, biomebase);
                        }
                    } else {
                        this.a(structurefeature, iregistrycustom, structuremanager, ichunkaccess, definedstructuremanager, i, chunkcoordintpair, biomebase);
                    }
                    // CraftBukkit end
        """);
        source.insert("after ChunkGenerator/a(StructureFeature<?, ?>, IRegistryCustom, StructureManager, IChunkAccess, DefinedStructureManager, long, ChunkCoordIntPair, BiomeBase)/j", """
                updateStructureSettings(structuremanager.getWorld(), structureSettings); // Spigot
        """);
        source.insert("after ChunkGenerator/a(StructureFeature<?, ?>, IRegistryCustom, StructureManager, IChunkAccess, DefinedStructureManager, long, ChunkCoordIntPair, BiomeBase)", """

            // Spigot start
            private volatile boolean injected;
            private void updateStructureSettings(net.minecraft.world.level.World world, StructureSettings settings) {
                if (injected) {
                    return;
                }
                synchronized (settings) {
                    if (injected) {
                        return;
                    }
                    java.util.Map<StructureGenerator<?>, StructureSettingsFeature> original = settings.a();
                    java.util.Map<StructureGenerator<?>, StructureSettingsFeature> updated = new java.util.HashMap<>();
                    org.spigotmc.SpigotWorldConfig conf = world.spigotConfig;

                    for (java.util.Map.Entry<StructureGenerator<?>, StructureSettingsFeature> entry : original.entrySet()) {
                        String name = IRegistry.STRUCTURE_FEATURE.getKey(entry.getKey()).getKey();
                        StructureSettingsFeature feature = entry.getValue();
                        int seed = feature.c();

                        switch (name) {
                            case "bastion_remnant":
                                seed = conf.bastionSeed;
                                break;
                            case "desert_pyramid":
                                seed = conf.desertSeed;
                                break;
                            case "endcity":
                                seed = conf.endCitySeed;
                                break;
                            case "fortress":
                                seed = conf.fortressSeed;
                                break;
                            case "igloo":
                                seed = conf.iglooSeed;
                                break;
                            case "jungle_pyramid":
                                seed = conf.jungleSeed;
                                break;
                            case "mansion":
                                seed = conf.mansionSeed;
                                break;
                            case "monument":
                                seed = conf.monumentSeed;
                                break;
                            case "nether_fossil":
                                seed = conf.fossilSeed;
                                break;
                            case "ocean_ruin":
                                seed = conf.oceanSeed;
                                break;
                            case "pillager_outpost":
                                seed = conf.outpostSeed;
                                break;
                            case "ruined_portal":
                                seed = conf.portalSeed;
                                break;
                            case "shipwreck":
                                seed = conf.shipwreckSeed;
                                break;
                            case "swamp_hut":
                                seed = conf.swampSeed;
                                break;
                            case "village":
                                seed = conf.villageSeed;
                                break;
                        }

                        updated.put(entry.getKey(), new StructureSettingsFeature(feature.a(), feature.b(), seed));
                    }

                    original.clear();
                    original.putAll(updated);
                    injected = true;
                }
            }
            // Spigot end
        """);
        source.replace("head ChunkGenerator/block", "before ChunkGenerator/assignment", """
                // CraftBukkit start - decompile errors
                IRegistry.a(IRegistry.CHUNK_GENERATOR, "noise", ChunkGeneratorAbstract.d);
                IRegistry.a(IRegistry.CHUNK_GENERATOR, "flat", ChunkProviderFlat.d);
                IRegistry.a(IRegistry.CHUNK_GENERATOR, "debug", ChunkProviderDebug.d);
                // CraftBukkit end
        """);
    }
}
