package io.papermc.paper.transforms.net.minecraft.world.entity.ai.attributes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeInstance implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AttributeInstance/calculateValue()/call amount [1/3]", "            base += modifier.amount(); // Paper - destroy speed API - diff on change\n");
        source.replace("AttributeInstance/calculateValue()/multiply", "            result += base * modifier.amount(); // Paper - destroy speed API - diff on change\n");
        source.replace("AttributeInstance/calculateValue()/plus", "            result *= 1.0 + modifier.amount(); // Paper - destroy speed API - diff on change\n");
        source.replace("AttributeInstance/calculateValue()/call value", """
                return this.attribute.value().sanitizeValue(result); // Paper - destroy speed API - diff on change
        """);
    }
}
