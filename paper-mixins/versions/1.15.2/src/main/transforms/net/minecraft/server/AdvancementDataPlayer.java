package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDataPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AdvancementDataPlayer/l", """

            // Paper start - fix advancement data player leakage
            final Map<CriterionTriggerAbstract, Set<CriterionTrigger.a>> criterionData = Maps.newIdentityHashMap();
            // Paper end - fix advancement data player leakage
        """);
        source.replace("AdvancementDataPlayer/g()/call warn", """
                                    // CraftBukkit start
                                    if (entry.getKey().getNamespace().equals("minecraft")) {
                                        AdvancementDataPlayer.LOGGER.warn("Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", entry.getKey(), this.e);
                                    }
                                    // CraftBukkit end
        """);
        source.insert("head AdvancementDataPlayer/c()", """
                if (org.spigotmc.SpigotConfig.disableAdvancementSaving) return;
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
                        this.player.world.getServer().getPluginManager().callEvent(new org.bukkit.event.player.PlayerAdvancementDoneEvent(this.player.getBukkitEntity(), advancement.bukkit)); // CraftBukkit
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
