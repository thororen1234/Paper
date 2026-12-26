package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TestInstanceBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TestInstanceBlockEntity/loadAdditional(ValueInput)/call ifPresent", "        super.loadAdditional(input); // Paper - load the PDC\n");
        source.insert("before TestInstanceBlockEntity/saveAdditional(ValueOutput)/access Data", "        super.saveAdditional(output); // Paper - save the PDC\n");
        source.replace("TestInstanceBlockEntity/removeEntities()/call filter", """
                this.level.getEntities(null, this.getTestBounds()).stream().filter(entity -> !(entity instanceof Player)).forEach((entity) -> entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD)); // Paper
        """);
    }
}
