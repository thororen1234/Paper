package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScoreboardServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ScoreboardServer/handleScoreChanged(ScoreboardScore)/parenthesized", "after ScoreboardServer/handleScoreChanged(ScoreboardScore)/call sendAll", """
                    this.sendAll(new PacketPlayOutScoreboardScore(scoreboardscore));
        """);
        source.replace("before ScoreboardServer/handlePlayerRemoved(String)/call sendAll", "before ScoreboardServer/handlePlayerRemoved(String)/call b", """
                this.sendAll(new PacketPlayOutScoreboardScore(s));
        """);
        source.replace("after ScoreboardServer/a(String, ScoreboardObjective)/call a", "before ScoreboardServer/a(String, ScoreboardObjective)/call b", """
                this.sendAll(new PacketPlayOutScoreboardScore(s, scoreboardobjective));
        """);
        source.replace("after ScoreboardServer/setDisplaySlot(int, ScoreboardObjective)/call h", "tail ScoreboardServer/setDisplaySlot(int, ScoreboardObjective)/block [3/7]", """
                        this.sendAll(new PacketPlayOutScoreboardDisplayObjective(i, scoreboardobjective));
        """);
        source.replace("after ScoreboardServer/setDisplaySlot(int, ScoreboardObjective)/call contains", "tail ScoreboardServer/setDisplaySlot(int, ScoreboardObjective)/block [6/7]", """
                        this.sendAll(new PacketPlayOutScoreboardDisplayObjective(i, scoreboardobjective));
        """);
        source.replace("before ScoreboardServer/addPlayerToTeam(String, String)/new_array", "before ScoreboardServer/addPlayerToTeam(String, String)/call b", """
                    this.sendAll(new PacketPlayOutScoreboardTeam(scoreboardteam, Arrays.asList(new String[] { s}), 3));
        """);
        source.replace("before ScoreboardServer/removePlayerFromTeam(String, ScoreboardTeam)/new_array", "before ScoreboardServer/removePlayerFromTeam(String, ScoreboardTeam)/call b", """
                this.sendAll(new PacketPlayOutScoreboardTeam(scoreboardteam, Arrays.asList(new String[] { s}), 4));
        """);
        source.replace("ScoreboardServer/handleObjectiveChanged(ScoreboardObjective)/int_literal", """
                    this.sendAll(new PacketPlayOutScoreboardObjective(scoreboardobjective, 2));
        """);
        source.replace("before ScoreboardServer/handleTeamAdded(ScoreboardTeam)/int_literal", "before ScoreboardServer/handleTeamAdded(ScoreboardTeam)/call b", """
                this.sendAll(new PacketPlayOutScoreboardTeam(scoreboardteam, 0));
        """);
        source.replace("before ScoreboardServer/handleTeamChanged(ScoreboardTeam)/int_literal", "before ScoreboardServer/handleTeamChanged(ScoreboardTeam)/call b", """
                this.sendAll(new PacketPlayOutScoreboardTeam(scoreboardteam, 2));
        """);
        source.replace("before ScoreboardServer/handleTeamRemoved(ScoreboardTeam)/int_literal", "before ScoreboardServer/handleTeamRemoved(ScoreboardTeam)/call b", """
                this.sendAll(new PacketPlayOutScoreboardTeam(scoreboardteam, 1));
        """);
        source.insert("before ScoreboardServer/e(ScoreboardObjective)/iterator1", """
                    if (entityplayer.getBukkitEntity().getScoreboard().getHandle() != this) continue; // CraftBukkit - Only players on this board
        """);
        source.insert("before ScoreboardServer/g(ScoreboardObjective)/iterator1", """
                    if (entityplayer.getBukkitEntity().getScoreboard().getHandle() != this) continue; // CraftBukkit - Only players on this board
        """);
        source.insert("tail ScoreboardServer", """

            // CraftBukkit start - Send to players
            private void sendAll(Packet packet) {
                for (EntityPlayer entityplayer : (List<EntityPlayer>) this.a.getPlayerList().players) {
                    if (entityplayer.getBukkitEntity().getScoreboard().getHandle() == this) {
                        entityplayer.playerConnection.sendPacket(packet);
                    }
                }
            }
            // CraftBukkit end
        """);
    }
}
