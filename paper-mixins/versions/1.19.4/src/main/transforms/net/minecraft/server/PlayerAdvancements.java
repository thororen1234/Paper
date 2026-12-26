package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerAdvancements implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PlayerAdvancements/isFirstPacket", """
            public final Map<net.minecraft.advancements.critereon.SimpleCriterionTrigger, Set<CriterionTrigger.Listener>> criterionData = new java.util.IdentityHashMap<>(); // Paper - fix advancement data player leakage
        """);
        source.insert("after PlayerAdvancements/award(Advancement, String)/call grantProgress", """
                    // Paper start
                    if (!new com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent(this.player.getBukkitEntity(), advancement.bukkit, criterionName).callEvent()) {
                        advancementprogress.revokeProgress(criterionName);
                        return false;
                    }
                    // Paper end
        """);
        source.replace("before PlayerAdvancements/award(Advancement, String)/call callEvent", "before PlayerAdvancements/award(Advancement, String)/call grant", """
                        // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                        boolean announceToChat = advancement.getDisplay() != null && advancement.getDisplay().shouldAnnounceChat();
                        net.kyori.adventure.text.Component message = announceToChat ? io.papermc.paper.adventure.PaperAdventure.asAdventure(Component.translatable("chat.type.advancement." + advancement.getDisplay().getFrame().getName(), this.player.getDisplayName(), advancement.getChatComponent())) : null;
                        org.bukkit.event.player.PlayerAdvancementDoneEvent event = new org.bukkit.event.player.PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), advancement.bukkit, message);
                        this.player.level.getCraftServer().getPluginManager().callEvent(event);
                        message = event.message();
                        // Paper end
        """);
        source.replace("after PlayerAdvancements/award(Advancement, String)/call grant", "after PlayerAdvancements/award(Advancement, String)/plus", """
                        // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                        if (message != null && this.player.level.getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)) {
                            this.playerList.broadcastSystemMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(message), false);
                            // Paper end
        """);
    }
}
