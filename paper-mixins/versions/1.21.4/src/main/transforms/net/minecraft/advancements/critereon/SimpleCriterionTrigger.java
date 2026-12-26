package io.papermc.paper.transforms.net.minecraft.advancements.critereon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleCriterionTrigger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SimpleCriterionTrigger", "after SimpleCriterionTrigger/players", """
            // private final Map<PlayerAdvancements, Set<CriterionTrigger.Listener<T>>> players = Maps.newIdentityHashMap(); // Paper - fix PlayerAdvancements leak; moved into PlayerAdvancements to fix memory leak
        """);
        source.replace("head SimpleCriterionTrigger/addPlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/block", "tail SimpleCriterionTrigger/addPlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)", """
                playerAdvancements.criterionData.computeIfAbsent(this, managerx -> Sets.newHashSet()).add(listener); // Paper - fix PlayerAdvancements leak
        """);
        source.replace("SimpleCriterionTrigger/removePlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/set", """
                Set<CriterionTrigger.Listener<T>> set = (Set) playerAdvancements.criterionData.get(this); // Paper - fix PlayerAdvancements leak
        """);
        source.replace("after SimpleCriterionTrigger/removePlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/call isEmpty", "tail SimpleCriterionTrigger/removePlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/block [3/3]", """
                        playerAdvancements.criterionData.remove(this); // Paper - fix PlayerAdvancements leak
        """);
        source.replace("head SimpleCriterionTrigger/removePlayerListeners(PlayerAdvancements)/block", "tail SimpleCriterionTrigger/removePlayerListeners(PlayerAdvancements)", """
                playerAdvancements.criterionData.remove(this); // Paper - fix PlayerAdvancements leak
        """);
        source.replace("SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/set", """
                Set<CriterionTrigger.Listener<T>> set = (Set) advancements.criterionData.get(this); // Paper - fix PlayerAdvancements leak
        """);
        source.replace("SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/lootContext", """
                    LootContext lootContext = null; // EntityPredicate.createContext(player, player); // Paper - Perf: lazily create LootContext for criterions
        """);
        source.replace("SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/call matches", """
                            if (optional.isEmpty() || optional.get().matches(lootContext = (lootContext == null ? EntityPredicate.createContext(player, player) : lootContext))) { // Paper - Perf: lazily create LootContext for criterions
        """);
    }
}
