package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerAdvancements implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlayerAdvancements/call create", """
            private static final Gson GSON = new GsonBuilder().create(); // Paper - Remove pretty printing from advancements
        """);
        if (source.version().equals("26.3")) {
            source.insert("before PlayerAdvancements/save()/call asData", "        if (org.spigotmc.SpigotConfig.disableAdvancementSaving) return; // Spigot\n");
        } else {
            source.insert("before PlayerAdvancements/save()/call asData", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().advancements.disableSaving) return; // Spigot
            """);
        }
        source.insert("before PlayerAdvancements/applyFrom(ServerAdvancementManager, PlayerAdvancements.Data)/call warn", """
                        if (!id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) return; // CraftBukkit
        """);
        source.insert("before PlayerAdvancements/award(AdvancementHolder, String)/call unregisterListeners", """
                    // Paper start - Add PlayerAdvancementCriterionGrantEvent
                    if (!new com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent(this.player.getBukkitEntity(), holder.toBukkit(), criterion).callEvent()) {
                        progress.revokeProgress(criterion);
                        return false;
                    }
                    // Paper end - Add PlayerAdvancementCriterionGrantEvent
        """);
        source.insert("before PlayerAdvancements/award(AdvancementHolder, String)/call grant", """
                        // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                        final net.kyori.adventure.text.Component message = holder.value().display()
                            .filter(net.minecraft.advancements.DisplayInfo::announceToChat)
                            .map(display -> io.papermc.paper.adventure.PaperAdventure.asAdventure(display.type().createAnnouncement(holder, this.player)))
                            .orElse(null);
                        final org.bukkit.event.player.PlayerAdvancementDoneEvent event = new org.bukkit.event.player.PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), holder.toBukkit(), message);
                        this.player.level().getCraftServer().getPluginManager().callEvent(event); // CraftBukkit
                        // Paper end
        """);
        source.replace("before PlayerAdvancements/award(AdvancementHolder, String)/call get", "after PlayerAdvancements/award(AdvancementHolder, String)/call type", """
                            // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                            if (event.message() != null && this.player.level().getGameRules().get(GameRules.SHOW_ADVANCEMENT_MESSAGES)) {
                                this.playerList.broadcastSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                                // Paper end
        """);
        source.insert("before PlayerAdvancements/revoke(AdvancementHolder, String)/call revokeProgress", "\n");
        source.insert("before PlayerAdvancements/revoke(AdvancementHolder, String)/call registerListeners", """
                    // Paper start - Add PlayerAdvancementCriterionRevokeEvent
                    if (!new io.papermc.paper.event.player.PlayerAdvancementCriterionRevokeEvent(this.player.getBukkitEntity(), advancement.toBukkit(), criterion).callEvent()) {
                        progress.grantProgress(criterion);
                        return false;
                    }
                    // Paper end - Add PlayerAdvancementCriterionRevokeEvent

        """);
        source.insert("after PlayerAdvancements/revoke(AdvancementHolder, String)/assignment", """
                    if (wasDone && !progress.isDone()) new io.papermc.paper.event.player.PlayerAdvancementRevokeEvent(this.player.getBukkitEntity(), advancement.toBukkit()).callEvent(); // Paper - Add PlayerAdvancementRevokeEvent
        """);
        source.replace("PlayerAdvancements/flushDirty(ServerPlayer, boolean)/added", """
                    Set<AdvancementNode> added = new java.util.TreeSet<>(java.util.Comparator.comparing(node -> node.holder().id().toString())); // Paper - Changed from HashSet to TreeSet ordered alphabetically.
        """);
    }
}
