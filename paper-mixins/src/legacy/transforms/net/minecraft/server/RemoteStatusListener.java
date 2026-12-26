package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoteStatusListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RemoteStatusListener/i", "after RemoteStatusListener/m",
        //? if >= 1.14.4 {
            """
            private final int j; private int getServerPort() { return this.j; } // Paper - OBFHELPER
            private final int k; private int getMaxPlayers() { return this.k; } // Paper - OBFHELPER
            private final String l; private String getMotd() { return this.l; } // Paper - OBFHELPER
            private final String m; private String getWorldName() { return this.m; } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            private final int j; private int getServerPort() { return j; } // Paper - OBFHELPER
            private final int k; private int getMaxPlayers() { return k; } // Paper - OBFHELPER
            private final String l; private String getMotd() { return l; } // Paper - OBFHELPER
            private final String m; private String getWorldName() { return m; } // Paper - OBFHELPER
        """);
        *///?}
        source.replace("after RemoteStatusListener/q", "after RemoteStatusListener/r",
        //? if >= 1.14.4 {
            """
            private String r; private String getServerHost() { return this.r; } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            private String r; private String getServerHost() { return r; } // Paper - OBFHELPER
        """);
        *///?}
        source.replace("after RemoteStatusListener/u", "after RemoteStatusListener/v",
        //? if >= 1.14.4 {
            """
            private final RemoteStatusReply v; private RemoteStatusReply getCachedFullResponse() { return this.v; } // Paper - OBFHELPER
        """);
        //?} else {
        /*    """
            private final RemoteStatusReply v; private RemoteStatusReply getCachedFullResponse() { return v; } // Paper - OBFHELPER
        """);
        *///?}
        source.insert("before RemoteStatusListener/a(DatagramPacket)/access l", """
                            /* Paper start - GS4 Query event
        """);
        source.insert("after RemoteStatusListener/a(DatagramPacket)/access r", """
                            */
                            com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType queryType =
                                com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType.BASIC;
                            com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse queryResponse = com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.builder()
                                .motd(this.getMotd())
                                .map(this.getWorldName())
                                .currentPlayers(this.getPlayerCount())
                                .maxPlayers(this.getMaxPlayers())
                                .port(this.getServerPort())
                                .hostname(this.getServerHost())
                                .gameVersion(this.getServer().getVersion())
                                .serverVersion(org.bukkit.Bukkit.getServer().getName() + " on " + org.bukkit.Bukkit.getServer().getBukkitVersion())
                                .build();
                            com.destroystokyo.paper.event.server.GS4QueryEvent queryEvent =
                                new com.destroystokyo.paper.event.server.GS4QueryEvent(queryType, datagrampacket.getAddress(), queryResponse);
                            queryEvent.callEvent();
                            queryResponse = queryEvent.getResponse();
                            remotestatusreply.writeString(queryResponse.getMotd());
                            remotestatusreply.writeString("SMP");
                            remotestatusreply.writeString(queryResponse.getMap());
                            remotestatusreply.writeString(Integer.toString(queryResponse.getCurrentPlayers()));
                            remotestatusreply.writeString(Integer.toString(queryResponse.getMaxPlayers()));
                            remotestatusreply.writeShort((short) queryResponse.getPort());
                            remotestatusreply.writeString(queryResponse.getHostname());
                            // Paper end
        """);
        source.insert("after RemoteStatusListener/b(DatagramPacket)/call a [7/34]", """
                    /* Paper start - GS4 Query event
        """);
        source.insert("before RemoteStatusListener/b(DatagramPacket)/return [2/2]", """
                    */
                    // Pack plugins
                    java.util.List<com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation> plugins = java.util.Collections.emptyList();
                    org.bukkit.plugin.Plugin[] bukkitPlugins;
                    if(((DedicatedServer) this.getServer()).server.getQueryPlugins() && (bukkitPlugins = org.bukkit.Bukkit.getPluginManager().getPlugins()).length > 0) {
                        plugins = java.util.stream.Stream.of(bukkitPlugins)
                            .map(plugin -> com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation.of(plugin.getName(), plugin.getDescription().getVersion()))
                            .collect(java.util.stream.Collectors.toList());
                    }

                    com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse queryResponse = com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.builder()
                        .motd(this.getMotd())
                        .map(this.getWorldName())
                        .currentPlayers(this.getPlayerCount())
                        .maxPlayers(this.getMaxPlayers())
                        .port(this.getServerPort())
                        .hostname(this.getServerHost())
                        .plugins(plugins)
                        .players(this.getServer().getPlayers())
                        .gameVersion(this.getServer().getVersion())
                        .serverVersion(org.bukkit.Bukkit.getServer().getName() + " on " + org.bukkit.Bukkit.getServer().getBukkitVersion())
                        .build();
                    com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType queryType =
                        com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType.FULL;
                    com.destroystokyo.paper.event.server.GS4QueryEvent queryEvent =
                        new com.destroystokyo.paper.event.server.GS4QueryEvent(queryType, datagrampacket.getAddress(), queryResponse);
                    queryEvent.callEvent();
                    queryResponse = queryEvent.getResponse();
                    this.getCachedFullResponse().writeString("hostname");
                    this.getCachedFullResponse().writeString(queryResponse.getMotd());
                    this.getCachedFullResponse().writeString("gametype");
                    this.getCachedFullResponse().writeString("SMP");
                    this.getCachedFullResponse().writeString("game_id");
                    this.getCachedFullResponse().writeString("MINECRAFT");
                    this.getCachedFullResponse().writeString("version");
                    this.getCachedFullResponse().writeString(queryResponse.getGameVersion());
                    this.getCachedFullResponse().writeString("plugins");
                    java.lang.StringBuilder pluginsString = new java.lang.StringBuilder();
                    pluginsString.append(queryResponse.getServerVersion());
                    if(!queryResponse.getPlugins().isEmpty()) {
                        pluginsString.append(": ");
                        Iterator<com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation> iter = queryResponse.getPlugins().iterator();
                        while(iter.hasNext()) {
                            com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation info = iter.next();
                            pluginsString.append(info.getName());
                            if (info.getVersion() != null) {
                                pluginsString.append(' ').append(info.getVersion().replaceAll(";", ","));
                            }
                            if (iter.hasNext()) {
                                pluginsString.append(';').append(' ');
                            }
                        }
                    }
                    this.getCachedFullResponse().writeString(pluginsString.toString());
                    this.getCachedFullResponse().writeString("map");
                    this.getCachedFullResponse().writeString(queryResponse.getMap());
                    this.getCachedFullResponse().writeString("numplayers");
                    this.getCachedFullResponse().writeString(Integer.toString(queryResponse.getCurrentPlayers()));
                    this.getCachedFullResponse().writeString("maxplayers");
                    this.getCachedFullResponse().writeString(Integer.toString(queryResponse.getMaxPlayers()));
                    this.getCachedFullResponse().writeString("hostport");
                    this.getCachedFullResponse().writeString(Integer.toString(queryResponse.getPort()));
                    this.getCachedFullResponse().writeString("hostip");
                    this.getCachedFullResponse().writeString(queryResponse.getHostname());
                    // The "meaningless data" start, copied from above
                    this.getCachedFullResponse().writeInt(0);
                    this.getCachedFullResponse().writeInt(1);
                    this.getCachedFullResponse().writeString("player_");
                    this.getCachedFullResponse().writeInt(0);
                    // "Meaningless data" end
                    queryResponse.getPlayers().forEach(this.getCachedFullResponse()::writeStringUnchecked);
                    this.getCachedFullResponse().writeInt(0);
                    // Paper end
        """);
    }
}
