package io.papermc.paper.transforms.net.minecraft.util.random;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeightedList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WeightedList/type_parameter", "public class WeightedList<E> { // Paper - non-final\n");
        source.replace("WeightedList/<init>(List<? extends Weighted<E>>)/items", """
            protected WeightedList(final List<? extends Weighted<E>> items) { // Paper - protected
        """);
        source.replace("WeightedList/Builder/call builder", "        protected final ImmutableList.Builder<Weighted<E>> result = ImmutableList.builder();\n");
    }
}
