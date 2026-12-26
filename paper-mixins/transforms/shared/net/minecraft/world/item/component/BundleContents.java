package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BundleContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BundleContents/call xmap", """
            public static final Codec<BundleContents> CODEC = ItemStackTemplate.CODEC.sizeLimitedListOf(256).xmap(BundleContents::new, contents -> contents.items); // Paper - limit size
        """);
        source.replace("BundleContents/call list", """
                .apply(ByteBufCodecs.list(256)) // Paper - limit size
                .apply(ByteBufCodecs::increaseDepth) // Paper - Track codec depth
        """);
        source.insert("before BundleContents/<init>(List<ItemStackTemplate>, int)/use items", """
                // Paper start - limit size
                if (items.size() > 256) {
                    throw new IllegalArgumentException("Too many items");
                }
                // Paper end - limit size
        """);
        source.insert("before BundleContents/getNumberOfItemsToShow()", """
            // Paper start - correct bundle inventory action
            public int getMaxAmountToAdd(final ItemStack stack) {
                DataResult<Fraction> weight = this.weight();
                return weight.isError() ? 0 : Mutable.getMaxAmountToAdd(stack, weight.getOrThrow());
            }
            // Paper end - correct bundle inventory action

        """);
        source.insert("before BundleContents/Mutable/tryInsert(ItemStack)", """
                // Paper start - correct bundle inventory action
                // Static overload to easily compute this value without the need for an instance of mutable.
                static int getMaxAmountToAdd(final ItemStack stack, final Fraction weight) {
                    Fraction remainingWeight = Fraction.ONE.subtract(weight);
                    return Math.max(remainingWeight.divideBy(BundleContents.getWeight(stack).getOrThrow()).intValue(), 0);
                }
                // Paper end - correct bundle inventory action

        """);
    }
}
