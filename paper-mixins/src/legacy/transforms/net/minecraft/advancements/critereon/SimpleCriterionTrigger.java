package io.papermc.paper.transforms.net.minecraft.advancements.critereon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleCriterionTrigger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SimpleCriterionTrigger", "after SimpleCriterionTrigger/players", """
            // private final Map<PlayerAdvancements, Set<CriterionTrigger.Listener<T>>> players = Maps.newIdentityHashMap(); // Paper - fix AdvancementDataPlayer leak; moved into AdvancementDataPlayer to fix memory leak
        """);
        source.replace("head SimpleCriterionTrigger/addPlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/block", "tail SimpleCriterionTrigger/addPlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)", """
                manager.criterionData.computeIfAbsent(this, managerx -> Sets.newHashSet()).add(conditions);  // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("SimpleCriterionTrigger/removePlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/set", """
                Set<CriterionTrigger.Listener<T>> set = (Set) manager.criterionData.get(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("after SimpleCriterionTrigger/removePlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/call isEmpty", "tail SimpleCriterionTrigger/removePlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/block [3/3]", """
                        manager.criterionData.remove(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("head SimpleCriterionTrigger/removePlayerListeners(PlayerAdvancements)/block", "tail SimpleCriterionTrigger/removePlayerListeners(PlayerAdvancements)", """
                tracker.criterionData.remove(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/set", """
                Set<CriterionTrigger.Listener<T>> set = (Set) playerAdvancements.criterionData.get(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace(
            //? if >= 1.21.3 {
            "SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/lootContext",
            //?} else {
            /*"before SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/lootContext", "before SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/list",
            *///?}
            """
                    LootContext lootContext = null; // EntityPredicate.createContext(player, player); // Paper - Perf: lazily create LootContext for criterions
        """);
        source.replace(
            //? if >= 1.21.3 {
            "SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/call matches",
            //?} else {
            /*"after SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/optional", "before SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/equal_to",
            *///?}
            """
                            if (optional.isEmpty() || optional.get().matches(lootContext = (lootContext == null ? EntityPredicate.createContext(player, player) : lootContext))) { // Paper - Perf: lazily create LootContext for criterions
        """);
    }
}
