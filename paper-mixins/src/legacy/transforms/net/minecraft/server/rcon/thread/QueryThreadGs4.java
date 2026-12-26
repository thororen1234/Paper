package io.papermc.paper.transforms.net.minecraft.server.rcon.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class QueryThreadGs4 implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "QueryThreadGs4/processPacket(DatagramPacket)/access serverName",
            //?} else {
            /*"after QueryThreadGs4/processPacket(DatagramPacket)/call writeBytes", "after QueryThreadGs4/processPacket(DatagramPacket)/access serverName",
            *///?}
            """

                                com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType queryType =
                                    com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType.BASIC;
                                com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse queryResponse = com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.builder()
                                    .motd(this.serverName)
                                    .map(this.worldName)
                                    .currentPlayers(this.serverInterface.getPlayerCount())
                                    .maxPlayers(this.maxPlayers)
                                    .port(this.serverPort)
                                    .hostname(this.hostIp)
                                    .gameVersion(this.serverInterface.getServerVersion())
                                    .serverVersion(org.bukkit.Bukkit.getServer().getName() + " on " + org.bukkit.Bukkit.getServer().getBukkitVersion())
                                    .build();
                                com.destroystokyo.paper.event.server.GS4QueryEvent queryEvent =
                                    new com.destroystokyo.paper.event.server.GS4QueryEvent(queryType, packet.getAddress(), queryResponse);
                                queryEvent.callEvent();
                                queryResponse = queryEvent.getResponse();

                                networkDataOutputStream.writeString(queryResponse.getMotd());
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before QueryThreadGs4/processPacket(DatagramPacket)/access worldName", "after QueryThreadGs4/processPacket(DatagramPacket)/access hostIp",
            //?} else {
            /*"before QueryThreadGs4/processPacket(DatagramPacket)/access worldName", "before QueryThreadGs4/processPacket(DatagramPacket)/call toByteArray",
            *///?}
            """
                                networkDataOutputStream.writeString(queryResponse.getMap());
                                networkDataOutputStream.writeString(Integer.toString(queryResponse.getCurrentPlayers()));
                                networkDataOutputStream.writeString(Integer.toString(queryResponse.getMaxPlayers()));
                                networkDataOutputStream.writeShort((short) queryResponse.getPort());
                                networkDataOutputStream.writeString(queryResponse.getHostname());
                                // Paper end
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before QueryThreadGs4/buildRuleResponse(DatagramPacket)/use this [11/38]",
            //?} else {
            /*"after QueryThreadGs4/buildRuleResponse(DatagramPacket)/call write [3/7]",
            *///?}
            """
                    // Paper start
                    // Pack plugins
                    java.util.List<com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation> plugins = java.util.Collections.emptyList();
                    org.bukkit.plugin.Plugin[] bukkitPlugins;
                    if (((net.minecraft.server.dedicated.DedicatedServer) this.serverInterface).server.getQueryPlugins() && (bukkitPlugins = org.bukkit.Bukkit.getPluginManager().getPlugins()).length > 0) {
                        plugins = java.util.stream.Stream.of(bukkitPlugins)
                            .map(plugin -> com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation.of(plugin.getName(), plugin.getDescription().getVersion()))
                            .collect(java.util.stream.Collectors.toList());
                    }

                    com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse queryResponse = com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.builder()
                        .motd(this.serverName)
                        .map(this.worldName)
                        .currentPlayers(this.serverInterface.getPlayerCount())
                        .maxPlayers(this.maxPlayers)
                        .port(this.serverPort)
                        .hostname(this.hostIp)
                        .plugins(plugins)
                        .players(this.serverInterface.getPlayerNames())
                        .gameVersion(this.serverInterface.getServerVersion())
                        .serverVersion(org.bukkit.Bukkit.getServer().getName() + " on " + org.bukkit.Bukkit.getServer().getBukkitVersion())
                        .build();
                    com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType queryType =
                        com.destroystokyo.paper.event.server.GS4QueryEvent.QueryType.FULL;
                    com.destroystokyo.paper.event.server.GS4QueryEvent queryEvent =
                        new com.destroystokyo.paper.event.server.GS4QueryEvent(queryType, packet.getAddress(), queryResponse);
                    queryEvent.callEvent();
                    queryResponse = queryEvent.getResponse();
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/access serverName", """
                    this.rulesResponse.writeString(queryResponse.getMotd());
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/call getServerVersion", """
                    this.rulesResponse.writeString(queryResponse.getGameVersion());
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/call getPluginNames", """
                    java.lang.StringBuilder pluginsString = new java.lang.StringBuilder();
                    pluginsString.append(queryResponse.getServerVersion());
                    if (!queryResponse.getPlugins().isEmpty()) {
                        pluginsString.append(": ");
                        java.util.Iterator<com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation> iter = queryResponse.getPlugins().iterator();
                        while (iter.hasNext()) {
                            com.destroystokyo.paper.event.server.GS4QueryEvent.QueryResponse.PluginInformation info = iter.next();
                            pluginsString.append(info.getName());
                            if (info.getVersion() != null) {
                                pluginsString.append(' ').append(info.getVersion().replace(";", ","));
                            }
                            if (iter.hasNext()) {
                                pluginsString.append(';').append(' ');
                            }
                        }
                    }
                    this.rulesResponse.writeString(pluginsString.toString());
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/access worldName", """
                    this.rulesResponse.writeString(queryResponse.getMap());
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/call getPlayerCount", """
                    this.rulesResponse.writeString(Integer.toString(queryResponse.getCurrentPlayers()));
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/access maxPlayers", """
                    this.rulesResponse.writeString(Integer.toString(queryResponse.getMaxPlayers()));
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/access serverPort", """
                    this.rulesResponse.writeString(Integer.toString(queryResponse.getPort()));
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/access hostIp", """
                    this.rulesResponse.writeString(queryResponse.getHostname());
        """);
        source.replace("QueryThreadGs4/buildRuleResponse(DatagramPacket)/strings", """
                    String[] strings = queryResponse.getPlayers().toArray(String[]::new);
        """);
    }
}
