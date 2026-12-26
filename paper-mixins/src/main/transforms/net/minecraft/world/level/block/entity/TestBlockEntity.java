package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TestBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TestBlockEntity/saveAdditional(ValueOutput)/call store", "        super.saveAdditional(output); // Paper - save the PDC\n");
        source.insert("before TestBlockEntity/loadAdditional(ValueInput)/call read", "        super.loadAdditional(input); // Paper - load the PDC\n");
    }
}
