package io.papermc.paper.transforms.net.minecraft.util.datafix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStackTheFlatteningFix implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemStackTheFlatteningFix/makeRule()/call createInt", """
                            if (_int != 0) dynamic1 = dynamic1.set("Damage", dynamic1.createInt(_int)); // CraftBukkit
        """);
    }
}
