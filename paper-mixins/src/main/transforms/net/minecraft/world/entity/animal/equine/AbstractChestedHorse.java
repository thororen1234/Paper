package io.papermc.paper.transforms.net.minecraft.world.entity.animal.equine;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractChestedHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractChestedHorse/dropEquipment(ServerLevel)/call setChest", """
                    this.postDeathEventTasks.add(() -> this.setChest(false)); // Paper
        """);
    }
}
