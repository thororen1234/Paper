package io.papermc.paper.transforms.net.minecraft.advancements.critereon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleCriterionTrigger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SimpleCriterionTrigger", "after SimpleCriterionTrigger/players", """
            //private final Map<PlayerAdvancements, Set<CriterionTrigger.Listener<T>>> players = Maps.newIdentityHashMap(); // Paper - moved into AdvancementDataPlayer to fix memory leak

            public SimpleCriterionTrigger() {}
        """);
        source.replace("after SimpleCriterionTrigger/addPlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/manager", "before SimpleCriterionTrigger/addPlayerListener(PlayerAdvancements, CriterionTrigger.Listener<T>)/return", """
                manager.criterionData.computeIfAbsent(this, (managerx) -> { // Paper - fix AdvancementDataPlayer leak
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
    }
}
