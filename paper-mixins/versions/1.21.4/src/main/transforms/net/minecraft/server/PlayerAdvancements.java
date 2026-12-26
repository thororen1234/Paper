package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerAdvancements implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlayerAdvancements/GSON", """
            private static final Gson GSON = new GsonBuilder().create(); // Paper - Remove pretty printing from advancements
        """);
        source.insert("after PlayerAdvancements/codec", """
            public final Map<net.minecraft.advancements.critereon.SimpleCriterionTrigger<?>, Set<CriterionTrigger.Listener<?>>> criterionData = new java.util.IdentityHashMap<>(); // Paper - fix advancement data player leakage
        """);
        source.insert("head PlayerAdvancements/save()", """
                if (org.spigotmc.SpigotConfig.disableAdvancementSaving) return; // Spigot
        """);
        source.insert("before PlayerAdvancements/applyFrom(ServerAdvancementManager, PlayerAdvancements.Data)/call warn", """
                        if (!path.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) return; // CraftBukkit
        """);
        source.insert("before PlayerAdvancements/award(AdvancementHolder, String)/call unregisterListeners", """
                    // Paper start - Add PlayerAdvancementCriterionGrantEvent
                    if (!new com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent(this.player.getBukkitEntity(), advancement.toBukkit(), criterionKey).callEvent()) {
                        orStartProgress.revokeProgress(criterionKey);
                        return false;
                    }
                    // Paper end - Add PlayerAdvancementCriterionGrantEvent
        """);
        source.insert("before PlayerAdvancements/award(AdvancementHolder, String)/call grant", """
                        // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                        final net.kyori.adventure.text.Component message = advancement.value().display().flatMap(info -> {
                            return java.util.Optional.ofNullable(
                                info.shouldAnnounceChat() ? io.papermc.paper.adventure.PaperAdventure.asAdventure(info.getType().createAnnouncement(advancement, this.player)) : null
                            );
                        }).orElse(null);
                        final org.bukkit.event.player.PlayerAdvancementDoneEvent event = new org.bukkit.event.player.PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), advancement.toBukkit(), message);
                        this.player.level().getCraftServer().getPluginManager().callEvent(event); // CraftBukkit
                        // Paper end
        """);
        source.replace("before PlayerAdvancements/award(AdvancementHolder, String)/use GameRules", "after PlayerAdvancements/award(AdvancementHolder, String)/call getType", """
                            // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                            if (event.message() != null && this.player.serverLevel().getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)) {
                                this.playerList.broadcastSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                                // Paper end
        """);
    }
}
