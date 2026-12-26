package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundPlayerInfoUpdatePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundPlayerInfoUpdatePacket/<init>(ClientboundPlayerInfoUpdatePacket.Action, ServerPlayer)", """
            // Paper start - Add Listing API for Player
            public ClientboundPlayerInfoUpdatePacket(EnumSet<ClientboundPlayerInfoUpdatePacket.Action> actions, List<ClientboundPlayerInfoUpdatePacket.Entry> entries) {
                this.actions = actions;
                this.entries = entries;
            }

            public ClientboundPlayerInfoUpdatePacket(EnumSet<ClientboundPlayerInfoUpdatePacket.Action> actions, ClientboundPlayerInfoUpdatePacket.Entry entry) {
                this.actions = actions;
                this.entries = List.of(entry);
            }
            // Paper end - Add Listing API for Player
        """);
        source.insert("after ClientboundPlayerInfoUpdatePacket/createPlayerInitializing(Collection<ServerPlayer>)", """
            // Paper start - Add Listing API for Player
            public static ClientboundPlayerInfoUpdatePacket createPlayerInitializing(Collection<ServerPlayer> players, ServerPlayer forPlayer) {
                final EnumSet<ClientboundPlayerInfoUpdatePacket.Action> enumSet = EnumSet.of(
                    ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
                    ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_HAT,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LIST_ORDER
                );
                final List<ClientboundPlayerInfoUpdatePacket.Entry> entries = new java.util.ArrayList<>(players.size());
                final org.bukkit.craftbukkit.entity.CraftPlayer bukkitEntity = forPlayer.getBukkitEntity();
                for (final ServerPlayer player : players) {
                    entries.add(new ClientboundPlayerInfoUpdatePacket.Entry(player, bukkitEntity.isListed(player.getBukkitEntity())));
                }
                return new ClientboundPlayerInfoUpdatePacket(enumSet, entries);
            }

            public static ClientboundPlayerInfoUpdatePacket createSinglePlayerInitializing(ServerPlayer player, boolean listed) {
                final EnumSet<ClientboundPlayerInfoUpdatePacket.Action> enumSet = EnumSet.of(
                    ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
                    ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_HAT,
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LIST_ORDER
                );
                final List<ClientboundPlayerInfoUpdatePacket.Entry> entries = List.of(new Entry(player, listed));
                return new ClientboundPlayerInfoUpdatePacket(enumSet, entries);
            }

            public static ClientboundPlayerInfoUpdatePacket updateListed(UUID playerInfoId, boolean listed) {
                EnumSet<ClientboundPlayerInfoUpdatePacket.Action> enumSet = EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED);
                return new ClientboundPlayerInfoUpdatePacket(enumSet, new ClientboundPlayerInfoUpdatePacket.Entry(playerInfoId, listed));
            }
            // Paper end - Add Listing API for Player
        """);
        source.replace("ClientboundPlayerInfoUpdatePacket/Action/entry [2/8]", """
                    // Paper start - Prevent causing expired keys from impacting new joins
                    (buffer, entry) -> {
                        RemoteChatSession.Data chatSession = entry.chatSession;
                        if (chatSession != null && chatSession.profilePublicKey().hasExpired()) {
                            chatSession = null;
                        }
                        buffer.writeNullable(chatSession, RemoteChatSession.Data::write);
                    }
                    // Paper end - Prevent causing expired keys from impacting new joins
        """);
        source.insert("head ClientboundPlayerInfoUpdatePacket/Entry/<init>(ServerPlayer)", """
                // Paper start - Add Listing API for Player
                    this(player, true);
                }
                Entry(ServerPlayer player, boolean listed) {
        """);
        source.insert("before ClientboundPlayerInfoUpdatePacket/Entry/<init>(ServerPlayer)/call getUUID", """
                // Paper end - Add Listing API for Player
        """);
        source.replace("ClientboundPlayerInfoUpdatePacket/Entry/<init>(ServerPlayer)/boolean_literal", """
                        listed, // Paper - Add Listing API for Player
        """);
        source.insert("tail ClientboundPlayerInfoUpdatePacket/Entry", """
                // Paper start - Add Listing API for Player
                Entry(UUID profileId, boolean listed) {
                    this(profileId, null, listed, 0, GameType.DEFAULT_MODE, null, true, 0, null);
                }
                // Paper end - Add Listing API for Player
        """);
    }
}
