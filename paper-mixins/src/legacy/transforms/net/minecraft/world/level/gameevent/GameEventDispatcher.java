package io.papermc.paper.transforms.net.minecraft.world.level.gameevent;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameEventDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "GameEventDispatcher/post(Holder<GameEvent>, Vec3, GameEvent.Context)/chunk",
            //?} else {
            /*"after GameEventDispatcher/post(Holder<GameEvent>, Vec3, GameEvent.Context)/i2", "after GameEventDispatcher/post(Holder<GameEvent>, Vec3, GameEvent.Context)/chunk",
            *///?}
            """
                        LevelChunk chunk = (LevelChunk) this.level.getChunkIfLoadedImmediately(l1, i2); // Paper - Use getChunkIfLoadedImmediately
        """);
    }
}
