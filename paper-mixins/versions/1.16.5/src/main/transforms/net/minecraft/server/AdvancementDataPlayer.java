package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDataPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ChatMessage", """
        import net.minecraft.advancements.critereon.CriterionTriggerAbstract;
        """);
        source.insert("after access Logger", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after AdvancementDataPlayer/m", """

            // Paper start - fix advancement data player leakage
            public final Map<CriterionTriggerAbstract, Set<CriterionTrigger.a>> criterionData = Maps.newIdentityHashMap();
            // Paper end - fix advancement data player leakage
        """);
        source.insert("before AdvancementDataPlayer/a(AdvancementDataWorld)", """
            public final void reload(AdvancementDataWorld advancementDataWorld) { this.a(advancementDataWorld); } // Paper - OBFHELPER
        """);
        source.replace("AdvancementDataPlayer/d(AdvancementDataWorld)/call warn", """
                                    // CraftBukkit start
                                    if (entry.getKey().getNamespace().equals("minecraft")) {
                                        AdvancementDataPlayer.LOGGER.warn("Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", entry.getKey(), this.f);
                                    }
                                    // CraftBukkit end
        """);
        source.insert("head AdvancementDataPlayer/b()", """
                if (org.spigotmc.SpigotConfig.disableAdvancementSaving) return; // Spigot
        """);
        source.insert("after AdvancementDataPlayer/grantCriteria(Advancement, String)/use s", """
                    // Paper start
                    if (!new com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent(this.player.getBukkitEntity(), advancement.bukkit, s).callEvent()) {
                        advancementprogress.b(s);
                        return false;
                    }
                    // Paper end
        """);
        source.insert("after AdvancementDataPlayer/grantCriteria(Advancement, String)/logical_complement", """
                        // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                        boolean announceToChat = advancement.getAdvancementDisplay() != null && advancement.getAdvancementDisplay().shouldAnnounceToChat();
                        net.kyori.adventure.text.Component message = announceToChat ? PaperAdventure.asAdventure(new ChatMessage("chat.type.advancement." + advancement.getAdvancementDisplay().getFrameType().getId(), this.player.getScoreboardDisplayName(), advancement.getChatComponent())) : null;
                        org.bukkit.event.player.PlayerAdvancementDoneEvent event = new org.bukkit.event.player.PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), advancement.bukkit, message);
                        this.player.world.getServer().getPluginManager().callEvent(event);
                        message = event.message();
                        // Paper end
        """);
        source.replace("before AdvancementDataPlayer/grantCriteria(Advancement, String)/call i", "after AdvancementDataPlayer/grantCriteria(Advancement, String)/plus", """
                        // Paper start - Add Adventure message to PlayerAdvancementDoneEvent
                        if (message != null && this.player.world.getGameRules().getBoolean(GameRules.ANNOUNCE_ADVANCEMENTS)) {
                            this.e.sendMessage(PaperAdventure.asVanilla(message), ChatMessageType.SYSTEM, SystemUtils.getNullUUID());
                            // Paper end
        """);
        source.insert("before AdvancementDataPlayer/b(EntityPlayer)", """
            public final void sendUpdateIfNeeded(EntityPlayer entityPlayer) { this.b(entityPlayer); } // Paper - OBFHELPER
        """);
        source.insert("head AdvancementDataPlayer/e(Advancement)", """
                // Paper start
                e(advancement, IterationEntryPoint.ROOT);
            }
            private enum IterationEntryPoint {
                ROOT,
                ITERATOR,
                PARENT_OF_ITERATOR
            }
            private void e(Advancement advancement, IterationEntryPoint entryPoint) {
                // Paper end
        """);
        source.replace("after AdvancementDataPlayer/e(Advancement)/not_equal_to", "tail AdvancementDataPlayer/e(Advancement)/block [5/6]", """
                    // Paper start - If we're not coming from an iterator consider this to be a root entry, otherwise
                    // market that we're entering from the parent of an iterator.
                    this.e(advancement.b(), entryPoint == IterationEntryPoint.ITERATOR ? IterationEntryPoint.PARENT_OF_ITERATOR : IterationEntryPoint.ROOT);
        """);
        source.insert("after AdvancementDataPlayer/e(Advancement)/if [4/4]", """

                // If this is true, we've went through a child iteration, entered the parent, processed the parent
                // and are about to reprocess the children. Stop processing here to prevent O(N^2) processing.
                if (entryPoint == IterationEntryPoint.PARENT_OF_ITERATOR) {
                    return;
                } // Paper end
        """);
        source.replace("AdvancementDataPlayer/e(Advancement)/use advancement1", """
                    this.e(advancement1, IterationEntryPoint.ITERATOR); // Paper - Mark this call as being from iteration
        """);
    }
}
