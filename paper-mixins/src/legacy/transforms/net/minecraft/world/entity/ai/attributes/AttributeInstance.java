package io.papermc.paper.transforms.net.minecraft.world.entity.ai.attributes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeInstance implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "AttributeInstance/calculateValue()/use attributeModifier",
            //?} else {
            /*"after AttributeInstance/calculateValue()/attributeModifier", "after AttributeInstance/calculateValue()/use attributeModifier",
            *///?}
            """
                    d += attributeModifier.amount(); // Paper - destroy speed API - diff on change
        """);
        source.replace("AttributeInstance/calculateValue()/multiply", """
                    e += d * attributeModifier2.amount(); // Paper - destroy speed API - diff on change
        """);
        source.replace("AttributeInstance/calculateValue()/plus", """
                    e *= 1.0 + attributeModifier3.amount(); // Paper - destroy speed API - diff on change
        """);
        source.replace("before AttributeInstance/calculateValue()/return", "tail AttributeInstance/calculateValue()", """
                return attribute.value().sanitizeValue(e); // Paper - destroy speed API - diff on change
        """);
    }
}
