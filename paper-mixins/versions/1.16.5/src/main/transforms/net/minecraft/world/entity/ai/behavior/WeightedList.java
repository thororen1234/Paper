package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeightedList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access DynamicOps", "before access Comparator", """

        """);
        source.replace("before WeightedList/parameterized_type", "before WeightedList/b", """
            protected final List<WeightedList.a<U>> list; // Paper - decompile conflict
        """);
        source.insert("after WeightedList/b", """
            private final boolean isUnsafe; // Paper
        """);
        source.replace("before WeightedList/<init>()", "tail WeightedList/<init>()", """
            // Paper start - add useClone option
            public WeightedList() { this(true); }
            public WeightedList(boolean isUnsafe) {
                this(Lists.newArrayList(), isUnsafe);
        """);
        source.replace("before WeightedList/<init>(List<WeightedList.a<U>>)", "head WeightedList/<init>(List<WeightedList.a<U>>)", """
            private WeightedList(List<WeightedList.a<U>> list) { this(list, true); }
            private WeightedList(List<WeightedList.a<U>> list, boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end
        """);
        source.replace("after WeightedList/<init>(List<WeightedList.a<U>>)/new Random", "tail WeightedList/<init>(List<WeightedList.a<U>>)", """
                this.list = Lists.newArrayList(list); // Paper - decompile conflict
        """);
        source.replace("head WeightedList/a(Codec<U>)", "after WeightedList/a(Codec<U>)/use weightedlist", """
                return WeightedList.a.a(codec).listOf().xmap(WeightedList::new, (weightedlist) -> { // Paper - decompile conflict
                    return weightedlist.list; // Paper - decompile conflict
        """);
        source.replace("head WeightedList/a(U, int)", "before WeightedList/a(U, int)/return", """
                this.list.add(new WeightedList.a<>(u0, i)); // Paper - decompile conflict
        """);
        source.replace("head WeightedList/a(Random)", "tail WeightedList/a(Random)", """
                // Paper start - make concurrent safe, work off a clone of the list
                List<WeightedList.a<U>> list = isUnsafe ? new java.util.ArrayList<WeightedList.a<U>>(this.list) : this.list;
                list.forEach((weightedlist_a) -> weightedlist_a.a(random.nextFloat()));
                list.sort(Comparator.comparingDouble(a::c));
                return isUnsafe ? new WeightedList<>(list, isUnsafe) : this;
                // Paper end
        """);
        source.replace("head WeightedList/b()", "tail WeightedList/b()", """
                return this.list.isEmpty(); // Paper - decompile conflict
        """);
        source.replace("head WeightedList/c()", "tail WeightedList/c()", """
                return this.list.stream().map(WeightedList.a::a); // Paper - decompile conflict
        """);
        source.replace("head WeightedList/toString()", "tail WeightedList/toString()", """
                return "WeightedList[" + this.list + "]"; // Paper - decompile conflict
        """);
        source.replace("after WeightedList/a/a(Codec<E>)/anonymous/decode(DynamicOps<T>, T)/dynamic", "after WeightedList/a/a(Codec<E>)/anonymous/decode(DynamicOps<T>, T)/object", """
                            return dynamic.get("data").flatMap(codec::parse).map((object) -> { // Paper - decompile error
        """);
    }
}
