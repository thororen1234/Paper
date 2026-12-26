package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SummonCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SummonCommand/spawnEntity(CommandSourceStack, ResourceLocation, Vec3, CompoundTag, boolean)/entity1", "tail SummonCommand/spawnEntity(CommandSourceStack, ResourceLocation, Vec3, CompoundTag, boolean)/block [4/9]", """
                    Entity entity1 = EntityType.loadEntityRecursive(nbttagcompound1, worldserver, (loadedEntity) -> { // Paper - remap fix
                        loadedEntity.moveTo(pos.x, pos.y, pos.z, loadedEntity.getYRot(), loadedEntity.getXRot()); // Paper - remap fix
                        return loadedEntity; // Paper - remap fix
        """);
    }
}
