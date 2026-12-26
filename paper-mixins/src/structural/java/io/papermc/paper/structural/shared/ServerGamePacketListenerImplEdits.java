package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ServerGamePacketListenerImplEdits {

    private ServerGamePacketListenerImplEdits() {
    }

    public static void checkSurroundingBlocks(final Source source) {
        source.replace("head ServerGamePacketListenerImpl/noBlocksAround(Entity)", "tail ServerGamePacketListenerImpl/noBlocksAround(Entity)", """
                // Paper start - stop using streams, this is already a known fixed problem in Entity#move
                AABB box = entity.getBoundingBox().inflate(0.0625D).expandTowards(0.0D, -0.55D, 0.0D);
                int minX = Mth.floor(box.minX);
                int minY = Mth.floor(box.minY);
                int minZ = Mth.floor(box.minZ);
                int maxX = Mth.floor(box.maxX);
                int maxY = Mth.floor(box.maxY);
                int maxZ = Mth.floor(box.maxZ);

                Level world = entity.level();
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

                for (int y = minY; y <= maxY; ++y) {
                    for (int z = minZ; z <= maxZ; ++z) {
                        for (int x = minX; x <= maxX; ++x) {
                            pos.set(x, y, z);
                            BlockState type = world.getBlockStateIfLoaded(pos);
                            if (type != null && !type.isAir()) {
                                return false;
                            }
                        }
                    }
                }

                return true;
                // Paper end - stop using streams, this is already a known fixed problem in Entity#move
        """);
    }

    public static void checkVehicleCollisions(final Source source) {
        source.replace("ServerGamePacketListenerImpl/handleMoveVehicle(ServerboundMoveVehiclePacket)/use flag", """
                        // Paper start - optimise out extra getCubes
                        boolean teleportBack = flag2; // violating this is always a fail
                        if (!teleportBack) {
                            // note: only call after setLocation, or else getBoundingBox is wrong
                            AABB newBox = entity.getBoundingBox();
                            if (didCollide || !oldBox.equals(newBox)) {
                                teleportBack = this.hasNewCollision(worldserver, entity, oldBox, newBox);
                            } // else: no collision at all detected, why do we care?
                        }
                        if (teleportBack) { // Paper end - optimise out extra getCubes
        """);
    }

    public static void fireJumpEvent(final Source source) {
        source.replace("after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call onGround", "after ServerGamePacketListenerImpl/handleMovePlayer(ServerboundMovePlayerPacket)/call jumpFromGround", """
                                        // Paper start - Add PlayerJumpEvent
                                        Player player = this.getCraftPlayer();
                                        Location from = new Location(player.getWorld(), lastPosX, lastPosY, lastPosZ, lastYaw, lastPitch); // Get the Players previous Event location.
                                        Location to = player.getLocation().clone(); // Start off the To location as the Players current location.

                                        // If the packet contains movement information then we update the To location with the correct XYZ.
                                        if (packet.hasPos) {
                                            to.setX(packet.x);
                                            to.setY(packet.y);
                                            to.setZ(packet.z);
                                        }

                                        // If the packet contains look information then we update the To location with the correct Yaw & Pitch.
                                        if (packet.hasRot) {
                                            to.setYaw(packet.yRot);
                                            to.setPitch(packet.xRot);
                                        }

                                        com.destroystokyo.paper.event.player.PlayerJumpEvent event = new com.destroystokyo.paper.event.player.PlayerJumpEvent(player, from, to);

                                        if (event.callEvent()) {
                                            this.player.jumpFromGround();
                                        } else {
                                            from = event.getFrom();
                                            this.internalTeleport(from.getX(), from.getY(), from.getZ(), from.getYaw(), from.getPitch(), Collections.emptySet());
                                            return;
                                        }
                                        // Paper end - Add PlayerJumpEvent
        """);
    }

    public static void suggestCommandsAsync(final Source source) {
        source.insert("before ServerGamePacketListenerImpl/handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket)/call parse", """
                final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent event = new com.destroystokyo.paper.event.server.AsyncTabCompleteEvent(this.getCraftPlayer(), packet.getCommand(), true, null);
                event.callEvent();
                final List<com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion> completions = event.isCancelled() ? com.google.common.collect.ImmutableList.of() : event.completions();
                // If the event isn't handled, we can assume that we have no completions, and so we'll ask the server
                if (!event.isHandled()) {
                    if (event.isCancelled()) {
                        return;
                    }

                    // This needs to be on main
                    this.server.scheduleOnMain(() -> this.sendServerSuggestions(packet, stringreader));
                } else if (!completions.isEmpty()) {
                    final com.mojang.brigadier.suggestion.SuggestionsBuilder builder0 = new com.mojang.brigadier.suggestion.SuggestionsBuilder(packet.getCommand(), stringreader.getTotalLength());
                    final com.mojang.brigadier.suggestion.SuggestionsBuilder builder = builder0.createOffset(builder0.getInput().lastIndexOf(' ') + 1);
                    for (final com.destroystokyo.paper.event.server.AsyncTabCompleteEvent.Completion completion : completions) {
                        final Integer intSuggestion = com.google.common.primitives.Ints.tryParse(completion.suggestion());
                        if (intSuggestion != null) {
                            builder.suggest(intSuggestion, PaperAdventure.asVanilla(completion.tooltip()));
                        } else {
                            builder.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                        }
                    }
                    // Paper start - Brigadier API
                    com.mojang.brigadier.suggestion.Suggestions suggestions = builder.buildFuture().join();
                    com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent suggestEvent = new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.getCommand());
                    suggestEvent.setCancelled(suggestions.isEmpty());
                    if (suggestEvent.callEvent()) {
                        this.connection.send(new ClientboundCommandSuggestionsPacket(packet.getId(), limitTo(suggestEvent.getSuggestions(), ServerGamePacketListenerImpl.MAX_COMMAND_SUGGESTIONS)));
                    }
                    // Paper end - Brigadier API
                }
            }
            // Paper start - brig API
            private static Suggestions limitTo(final Suggestions suggestions, final int size) {
                return suggestions.getList().size() <= size ? suggestions : new Suggestions(suggestions.getRange(), suggestions.getList().subList(0, size));
            }
            // Paper end - brig API

            private void sendServerSuggestions(final ServerboundCommandSuggestionPacket packet, final StringReader stringreader) {
                // Paper end - AsyncTabCompleteEvent
        """);
    }
}
