package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CriterionTriggerAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CriterionTriggerAbstract/a", """
            //private final Map<AdvancementDataPlayer, Set<CriterionTrigger.a<T>>> a = Maps.newIdentityHashMap(); // Paper - moved into AdvancementDataPlayer to fix memory leak
        """);
        source.replace("after CriterionTriggerAbstract/a(AdvancementDataPlayer, CriterionTrigger.a<T>)/modifiers", "before CriterionTriggerAbstract/a(AdvancementDataPlayer, CriterionTrigger.a<T>)/return", """
                (advancementdataplayer.criterionData.computeIfAbsent(this, (advancementdataplayer1) -> { // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("CriterionTriggerAbstract/b(AdvancementDataPlayer, CriterionTrigger.a<T>)/set", """
                Set<CriterionTrigger.a<T>> set = (Set) advancementdataplayer.criterionData.get(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("after CriterionTriggerAbstract/b(AdvancementDataPlayer, CriterionTrigger.a<T>)/call isEmpty", "tail CriterionTriggerAbstract/b(AdvancementDataPlayer, CriterionTrigger.a<T>)/block [3/3]", """
                        advancementdataplayer.criterionData.remove(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("head CriterionTriggerAbstract/a(AdvancementDataPlayer)/block", "tail CriterionTriggerAbstract/a(AdvancementDataPlayer)", """
                advancementdataplayer.criterionData.remove(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("head CriterionTriggerAbstract/a(AdvancementDataPlayer, Predicate<T>)", "after CriterionTriggerAbstract/a(AdvancementDataPlayer, Predicate<T>)/set", """
                Set<CriterionTrigger.a<T>> set = (Set) advancementdataplayer.criterionData.get(this); // Paper - fix AdvancementDataPlayer leak
        """);
        source.replace("CriterionTriggerAbstract/a(AdvancementDataPlayer, Predicate<T>)/call test", """
                        if (predicate.test((T) criteriontrigger_a.a())) { // Paper - decompile fix
        """);
        source.replace("head CriterionTriggerAbstract/b(AdvancementDataPlayer)", "after CriterionTriggerAbstract/b(AdvancementDataPlayer)/set", """
                Set<CriterionTrigger.a<T>> set = (Set) advancementdataplayer.criterionData.get(this); // Paper - fix AdvancementDataPlayer leak
        """);
    }
}
