package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DispenseBehavior/dispense(Iterable<DispenseBehavior>, BlockSource, ItemStack)", """
            // Paper start - Dispense events
            interface DispenseBehaviourLookup {
                Iterable<DispenseBehavior> lookup(final ItemStack stack);

                default @org.jspecify.annotations.Nullable DispenseBehavior peek(final ItemStack stack) {
                    final java.util.Iterator<DispenseBehavior> iterator = lookup(stack).iterator();
                    return iterator.hasNext() ? iterator.next() : null;
                }

                default boolean changedDispenseBehaviour(final ItemStack current, final ItemStack newStack) {
                    return !java.util.Objects.equals(lookup(current), lookup(newStack));
                }
            }
            // Paper end - Dispense events
        """);
        source.insert("before DispenseBehavior/dispense(Iterable<DispenseBehavior>, BlockSource, ItemStack)/call shouldStop", """
                    // Paper start - BlockDispenseEvent
                    if (result instanceof DispenseResult.Redispense(final ItemStack newStack)) {
                        dispense(source.behaviourLookup().lookup(newStack), source, newStack);
                        return dispensed; // If the item changed, we do not shrink anymore. Just keep the item the same.
                    }
                    // Paper end - BlockDispenseEvent
        """);
        source.insert("before DispenseBehavior/DispenseResult/access Failure", """
                DispenseBehavior.DispenseResult.Redispense, // Paper start - dispenser events
        """);
        source.insert("after DispenseBehavior/DispenseResult/Success", """

                // Paper start - dispenser events
                static Redispense redispense(final ItemStack itemStack) {
                    return new Redispense(itemStack);
                }
                record Redispense(ItemStack newStack) implements DispenseBehavior.DispenseResult {
                    @Override
                    public boolean shouldStop() {
                        return true;
                    }
                }
                // Paper end - dispenser events
        """);
    }
}
