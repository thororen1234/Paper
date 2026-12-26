package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkullBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/profile", "before SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/profilex", """
                        Util.PROFILE_EXECUTOR.execute(() -> { // Paper - not a good idea to use BLOCKING OPERATIONS on the worldgen executor
        """);
    }
}
