package io.papermc.paper.transforms.net.minecraft.world.level.gameevent;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameEvent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head GameEvent/register(String, int)", "tail GameEvent/register(String, int)", """
                return io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerForHolderWithListeners(BuiltInRegistries.GAME_EVENT, ResourceLocation.withDefaultNamespace(name), new GameEvent(notificationRadius)); // Paper - run with listeners
        """);
    }
}
