package io.papermc.paper.transforms.net.minecraft.advancements.triggers;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleCriterionTrigger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/call createContext", """
                    LootContext playerContext = null; // EntityPredicate.createContext(player, player); // Paper - Perf: lazily create LootContext for criterions
        """);
        source.replace("SimpleCriterionTrigger/trigger(ServerPlayer, Predicate<T>)/call get", """
                            if (!predicate.isPresent() || predicate.get().value().test(playerContext = (playerContext == null ? EntityPredicate.createContext(player, player) : playerContext))) { // Paper - Perf: lazily create LootContext for criterions
        """);
    }
}
