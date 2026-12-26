package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InsideBlockEffectApplier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("InsideBlockEffectApplier/StepBasedCollector/call noneOf", """
                private final Map<InsideBlockEffectType, Consumer<Entity>> effectsInStep = new java.util.EnumMap<>(InsideBlockEffectType.class); // Paper - track position inside effect was triggered on
        """);
        source.replace("InsideBlockEffectApplier/StepBasedCollector/advanceStep(int)/step", """
                public void advanceStep(final int step, net.minecraft.core.BlockPos pos) { // Paper - track position inside effect was triggered on
                    this.currentBlockPos = pos; // Paper - track position inside effect was triggered on
        """);
        source.replace("before InsideBlockEffectApplier/StepBasedCollector/flushStep()/call remove", "after InsideBlockEffectApplier/StepBasedCollector/flushStep()/call add", """
                        if (this.effectsInStep.remove(type) instanceof final Consumer<Entity> recordedEffect) { // Paper - track position inside effect was triggered on - better than null check to avoid diff.
                            this.finalEffects.add(recordedEffect); // Paper - track position inside effect was triggered on
        """);
        source.replace("InsideBlockEffectApplier/StepBasedCollector/apply(InsideBlockEffectType)/call add", """
                    this.effectsInStep.put(type, recorded(type)); // Paper - track position inside effect was triggered on
        """);
        source.insert("after InsideBlockEffectApplier/StepBasedCollector/runAfter(InsideBlockEffectType, Consumer<Entity>)", """

                // Paper start - track position inside effect was triggered on
                private net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos currentBlockPos = null;

                private Consumer<Entity> recorded(final InsideBlockEffectType type) {
                    return new RecordedEffect(java.util.Objects.requireNonNull(this.currentBlockPos, "Cannot record effect without a current block position set").immutable(), type.effect());
                }

                record RecordedEffect(
                    net.minecraft.core.BlockPos blockPos,
                    InsideBlockEffectType.Applier applier
                ) implements Consumer<Entity> {

                    @Override
                    public void accept(final Entity entity) {
                        this.applier.affect(entity, blockPos);
                    }
                }
                // Paper end - track position inside effect was triggered on
        """);
    }
}
