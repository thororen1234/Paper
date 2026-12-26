package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnbtGrammar implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SnbtGrammar/createParser(DynamicOps<T>)/call named [24/27]", """
                rules.put(mapLiteral, Term.sequence(StringReaderTerms.character('{'), Scope.increaseDepth(), rules.named(mapEntries), Scope.decreaseDepth(), StringReaderTerms.character('}')), scope -> { // Paper - track depth
        """);
        source.insert("before SnbtGrammar/createParser(DynamicOps<T>)/call alternative [15/17]", "                Scope.increaseDepth(), // Paper - track depth\n");
        source.insert("before SnbtGrammar/createParser(DynamicOps<T>)/call character [39/41]", "                Scope.decreaseDepth(), // Paper - track depth\n");
    }
}
