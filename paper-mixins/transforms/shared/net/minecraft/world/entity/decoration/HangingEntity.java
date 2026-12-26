package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HangingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HangingEntity/spawnAtLocation(ServerLevel, ItemStack, float)/level", """
            public @org.jspecify.annotations.Nullable ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack itemStack, final float yOffs) { // Paper - mark Nullable like Entity class
        """);
        source.replace("before HangingEntity/spawnAtLocation(ServerLevel, ItemStack, float)/call addFreshEntity", "after HangingEntity/spawnAtLocation(ServerLevel, ItemStack, float)/return", """
                return this.spawnAtLocation(level, entity); // Paper - Call EntityDropItemEvent
        """);
    }
}
