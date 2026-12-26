package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerAdvancements implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("PlayerAdvancements/GSON", """
            private static final Gson GSON = (new GsonBuilder()).create(); // Paper - Remove pretty printing from advancements
        """);
        //?}
        source.insert("after PlayerAdvancements/codec", """
            public final Map<net.minecraft.advancements.critereon.SimpleCriterionTrigger<?>, Set<CriterionTrigger.Listener<?>>> criterionData = new java.util.IdentityHashMap<>(); // Paper - fix advancement data player leakage
        """);
        source.insert("after PlayerAdvancements/award(AdvancementHolder, String)/call grantProgress", """
                    // Paper start - Add PlayerAdvancementCriterionGrantEvent
                    if (!new com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent(this.player.getBukkitEntity(), advancement.toBukkit(), criterionName).callEvent()) {
                        advancementprogress.revokeProgress(criterionName);
                        return false;
                    }
                    // Paper end - Add PlayerAdvancementCriterionGrantEvent
        """);
        source.replace("before PlayerAdvancements/award(AdvancementHolder, String)/call toBukkit", "before PlayerAdvancements/award(AdvancementHolder, String)/call grant", """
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
        source.replace("after PlayerAdvancements/award(AdvancementHolder, String)/call display", "after PlayerAdvancements/award(AdvancementHolder, String)/call getType", """
                            // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                            if (event.message() != null && this.player.level().getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)) {
                                this.playerList.broadcastSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.message()), false);
                                // Paper end
        """);
    }
}
