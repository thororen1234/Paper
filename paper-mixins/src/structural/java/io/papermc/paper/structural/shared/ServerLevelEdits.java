package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ServerLevelEdits {

    private ServerLevelEdits() {
    }

    public static void addSpawnRadius(final Source source) {
        source.insert("before ServerLevel/setDefaultSpawnPos(BlockPos, float)", """
            // Paper start - helper function for configurable spawn radius
            public void addTicketsForSpawn(int radiusInBlocks, BlockPos spawn) {
                // In order to respect vanilla behavior, which is ensuring everything but the spawn border can tick, we add tickets
                // with level 31 for the non-border spawn chunks
                ServerChunkCache chunkproviderserver = this.getChunkSource();
                int tickRadius = radiusInBlocks - 16;

                // add ticking chunks
                for (int x = -tickRadius; x <= tickRadius; x += 16) {
                    for (int z = -tickRadius; z <= tickRadius; z += 16) {
                        // radius of 2 will have the current chunk be level 31
                        chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, z)), 2, Unit.INSTANCE);
                    }
                }

                // add border chunks

                // add border along x axis (including corner chunks)
                for (int x = -radiusInBlocks; x <= radiusInBlocks; x += 16) {
                    // top
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                    // bottom
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, -radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                }

                // add border along z axis (excluding corner chunks)
                for (int z = -radiusInBlocks + 16; z < radiusInBlocks; z += 16) {
                    // right
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                    // left
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(-radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                }
            }
            public void removeTicketsForSpawn(int radiusInBlocks, BlockPos spawn) {
                // In order to respect vanilla behavior, which is ensuring everything but the spawn border can tick, we added tickets
                // with level 31 for the non-border spawn chunks
                ServerChunkCache chunkproviderserver = this.getChunkSource();
                int tickRadius = radiusInBlocks - 16;

                // remove ticking chunks
                for (int x = -tickRadius; x <= tickRadius; x += 16) {
                    for (int z = -tickRadius; z <= tickRadius; z += 16) {
                        // radius of 2 will have the current chunk be level 31
                        chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, z)), 2, Unit.INSTANCE);
                    }
                }

                // remove border chunks

                // remove border along x axis (including corner chunks)
                for (int x = -radiusInBlocks; x <= radiusInBlocks; x += 16) {
                    // top
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                    // bottom
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, -radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                }

                // remove border along z axis (excluding corner chunks)
                for (int z = -radiusInBlocks + 16; z < radiusInBlocks; z += 16) {
                    // right
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                    // left
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(-radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                }
            }
            // Paper end

        """);
    }

    public static void optimizeRandomTicks(final Source source) {
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)", """
            // Paper start - optimise random ticking
            private final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = new ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom(net.minecraft.world.level.levelgen.RandomSupport.generateUniqueSeed());

            private void optimiseRandomTick(final LevelChunk chunk, final int tickSpeed) {
                final LevelChunkSection[] sections = chunk.getSections();
                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection((ServerLevel)(Object)this);
                final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = this.simpleRandom;
                final boolean doubleTickFluids = !ca.spottedleaf.moonrise.common.PlatformHooks.get().configFixMC224294();

                final ChunkPos cpos = chunk.getPos();
                final int offsetX = cpos.x << 4;
                final int offsetZ = cpos.z << 4;

                for (int sectionIndex = 0, sectionsLen = sections.length; sectionIndex < sectionsLen; sectionIndex++) {
                    final int offsetY = (sectionIndex + minSection) << 4;
                    final LevelChunkSection section = sections[sectionIndex];
                    final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> states = section.states;
                    if (!section.isRandomlyTickingBlocks()) {
                        continue;
                    }

                    final ca.spottedleaf.moonrise.common.list.ShortList tickList = ((ca.spottedleaf.moonrise.patches.block_counting.BlockCountingChunkSection)section).moonrise$getTickingBlockList();

                    for (int i = 0; i < tickSpeed; ++i) {
                        final int tickingBlocks = tickList.size();
                        final int index = simpleRandom.nextInt() & ((16 * 16 * 16) - 1);

                        if (index >= tickingBlocks) {
                            // most of the time we fall here
                            continue;
                        }

                        final int location = (int)tickList.getRaw(index) & 0xFFFF;
                        final BlockState state = states.get(location);

                        // do not use a mutable pos, as some random tick implementations store the input without calling immutable()!
                        final BlockPos pos = new BlockPos((location & 15) | offsetX, ((location >>> (4 + 4)) & 15) | offsetY, ((location >>> 4) & 15) | offsetZ);

                        state.randomTick((ServerLevel)(Object)this, pos, simpleRandom);
                        if (doubleTickFluids) {
                            final FluidState fluidState = state.getFluidState();
                            if (fluidState.isRandomlyTicking()) {
                                fluidState.randomTick((ServerLevel)(Object)this, pos, simpleRandom);
                            }
                        }
                    }
                }

                return;
            }
            // Paper end - optimise random ticking

        """);
    }

    public static void trackEntityTicks(final Source source) {
        source.insert("before ServerLevel/tickNonPassenger(Entity)", """
            // Paper start - log detailed entity tick information
            // TODO replace with varhandle
            static final java.util.concurrent.atomic.AtomicReference<Entity> currentlyTickingEntity = new java.util.concurrent.atomic.AtomicReference<>();

            public static List<Entity> getCurrentlyTickingEntities() {
                Entity ticking = currentlyTickingEntity.get();
                List<Entity> ret = java.util.Arrays.asList(ticking == null ? new Entity[0] : new Entity[] { ticking });

                return ret;
            }
            // Paper end - log detailed entity tick information

        """);
    }
}
