package io.papermc.paper.transforms.net.minecraft.commands.arguments.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemParser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemParser/registryOps", """
            final boolean allowRemoves; // Paper - support component removals
        """);
        source.insert("head ItemParser/<init>(HolderLookup.Provider)", """
                // Paper start - support component removals
                this(registriesLookup, false);
            }
            public ItemParser(HolderLookup.Provider registriesLookup, boolean allowRemoves) {
                this.allowRemoves = allowRemoves;
                // Paper end - support component removals
        """);
        source.insert("after ItemParser/parse(StringReader)/builder", """
                final net.minecraft.core.component.DataComponentPatch.Builder patchBuilder = net.minecraft.core.component.DataComponentPatch.builder(); // Paper - support component removals
        """);
        source.insert("tail ItemParser/parse(StringReader)/anonymous/visitComponent(DataComponentType<T>, T)", """
                        // Paper start - support component removals
                        patchBuilder.set(type, value);
                    }
                    @Override
                    public <T> void visitComponentRemove(final DataComponentType<T> type) {
                        patchBuilder.remove(type);
                        // Paper end - support component removals
        """);
        source.replace("before ItemParser/parse(StringReader)/return", "tail ItemParser/parse(StringReader)", """
                return new ItemParser.ItemResult(holder, dataComponentMap, this.allowRemoves ? patchBuilder.build() : null); // Paper - support component removals
        """);
        source.replace("before ItemParser/ItemResult", "head ItemParser/ItemResult", """
            public static record ItemResult(Holder<Item> item, DataComponentMap components, @javax.annotation.Nullable net.minecraft.core.component.DataComponentPatch patch) { // Paper
        """);
        source.insert("before ItemParser/State/readComponents()/dataComponentType", """
                        boolean removing = ItemParser.this.allowRemoves && this.reader.canRead() && this.reader.peek() == '!';
                        if (removing) {
                            this.reader.skip();
                            this.visitor.visitSuggestions(builder -> this.suggestComponentAssignment(builder, false));
                        }
        """);
        source.insert("before ItemParser/State/readComponents()/member_reference [2/4]", """
                        // Paper start - support component removals
                        if (removing) {
                            this.visitor.visitComponentRemove(dataComponentType);
                        } else {
                        // Paper end - support component removals
        """);
        source.insert("after ItemParser/State/readComponents()/call readComponent", """
                        } // Paper - support component removals
        """);
        source.insert("head ItemParser/State/suggestComponentAssignment(SuggestionsBuilder)", """
                    // Paper start - support component removals
                    return this.suggestComponentAssignment(builder, true);
                }
                private CompletableFuture<Suggestions> suggestComponentAssignment(SuggestionsBuilder builder, boolean suggestRemove) {
        """);
        source.insert("after ItemParser/State/suggestComponentAssignment(SuggestionsBuilder)/string", """
                    if (suggestRemove && string.isBlank()) builder.suggest("!", Component.literal("Remove a data component"));
                    // Paper end - support component removals
        """);
        source.replace("ItemParser/State/suggestComponentAssignment(SuggestionsBuilder)/plus", """
                            builder.suggest(resourceLocation.toString() + (suggestRemove ? "=" : "")); // Paper - support component removals
        """);
        source.insert("after ItemParser/Visitor/visitComponent(DataComponentType<T>, T)", """
                default <T> void visitComponentRemove(DataComponentType<T> type) {} // Paper
        """);
    }
}
