package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerAdvancements implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ChatType", """
        import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
        """);
        source.insert("after PlayerAdvancements/isFirstPacket", """

            public final Map<SimpleCriterionTrigger, Set<CriterionTrigger.Listener>> criterionData = Maps.newIdentityHashMap(); // Paper - fix advancement data player leakage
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
                        net.kyori.adventure.text.Component message = announceToChat ? io.papermc.paper.adventure.PaperAdventure.asAdventure(new TranslatableComponent("chat.type.advancement." + advancement.getDisplay().getFrame().getName(), this.player.getDisplayName(), advancement.getChatComponent())) : null;
                        org.bukkit.event.player.PlayerAdvancementDoneEvent event = new org.bukkit.event.player.PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), advancement.bukkit, message);
                        this.player.level.getCraftServer().getPluginManager().callEvent(event);
                        message = event.message();
                        // Paper end
        """);
        source.replace("after PlayerAdvancements/award(Advancement, String)/call grant", "after PlayerAdvancements/award(Advancement, String)/plus", """
                        // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                        if (message != null && this.player.level.getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)) {
                            this.playerList.broadcastMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(message), ChatType.SYSTEM, Util.NIL_UUID);
                            // Paper end
        """);
        source.insert("head PlayerAdvancements/ensureVisibility(Advancement)", """
                // Paper start
                ensureVisibility(advancement, IterationEntryPoint.ROOT);
            }
            private enum IterationEntryPoint {
                ROOT,
                ITERATOR,
                PARENT_OF_ITERATOR
            }
            private void ensureVisibility(Advancement advancement, IterationEntryPoint entryPoint) {
                // Paper end
        """);
        source.replace("after PlayerAdvancements/ensureVisibility(Advancement)/not_equal_to", "tail PlayerAdvancements/ensureVisibility(Advancement)/block [5/6]", """
                    // Paper start - If we're not coming from an iterator consider this to be a root entry, otherwise
                    // market that we're entering from the parent of an iterator.
                    this.ensureVisibility(advancement.getParent(), entryPoint == IterationEntryPoint.ITERATOR ? IterationEntryPoint.PARENT_OF_ITERATOR : IterationEntryPoint.ROOT);
        """);
        source.insert("after PlayerAdvancements/ensureVisibility(Advancement)/if [4/4]", """

                // If this is true, we've went through a child iteration, entered the parent, processed the parent
                // and are about to reprocess the children. Stop processing here to prevent O(N^2) processing.
                if (entryPoint == IterationEntryPoint.PARENT_OF_ITERATOR) {
                    return;
                } // Paper end
        """);
        source.replace("PlayerAdvancements/ensureVisibility(Advancement)/use advancement1", """
                    this.ensureVisibility(advancement1, IterationEntryPoint.ITERATOR); // Paper - Mark this call as being from iteration
        """);
    }
}
