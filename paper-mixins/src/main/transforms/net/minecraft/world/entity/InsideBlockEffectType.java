package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InsideBlockEffectType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("InsideBlockEffectType/call canFreeze", "        if (entity.canFreeze() && !entity.freezeLocked) { // Paper - Freeze Tick Lock API\n");
        }
        source.replace("InsideBlockEffectType/LAVA_IGNITE", "    LAVA_IGNITE((entity, pos) -> entity.lavaIgnite(pos)), // Paper - track lava contact\n");
        source.replace("InsideBlockEffectType/effect", "    private final Applier effect; // Paper - track position inside effect was triggered on\n");
        source.insert("before InsideBlockEffectType/<init>(Consumer<Entity>)/use this", """
            // Paper start - track position inside effect was triggered on
                this((entity, block) -> effect.accept(entity));
            }
            InsideBlockEffectType(final Applier effect) {
            // Paper end - track position inside effect was triggered on
        """);
        source.replace("InsideBlockEffectType/effect()/parameterized_type", "    public Applier effect() { // Paper - track position inside effect was triggered on\n");
        source.insert("after InsideBlockEffectType/effect()", """

            // Paper start - track position inside effect was triggered on
            // Use over biconsumer for less fqn spamming.
            @FunctionalInterface
            public interface Applier {
                void affect(final Entity entity, final net.minecraft.core.BlockPos blockPos);
            }
            // Paper end - track position inside effect was triggered on
        """);
    }
}
