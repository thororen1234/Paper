package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryDataLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RegistryDataLoader/load(ResourceManager, RegistryAccess, List<RegistryDataLoader.RegistryData<?>>)/call load", """
                    // Paper start
                    if (loader.getFirst().key() == Registries.CHAT_TYPE) {
                        Registry.register((Registry<ChatType>) loader.getFirst(), ChatType.RAW, new ChatType(new net.minecraft.network.chat.ChatTypeDecoration("%s", List.of(net.minecraft.network.chat.ChatTypeDecoration.Parameter.CONTENT), net.minecraft.network.chat.Style.EMPTY), new net.minecraft.network.chat.ChatTypeDecoration("%s", List.of(net.minecraft.network.chat.ChatTypeDecoration.Parameter.CONTENT), net.minecraft.network.chat.Style.EMPTY))); // CraftBukkit
                    }
                    // Paper end
        """);
        source.replace("head RegistryDataLoader/createContext(RegistryAccess, List<Pair<WritableRegistry<?>, RegistryDataLoader.Loader>>)/anonymous/lookup(ResourceKey<? extends Registry<? extends T>>)/block", "tail RegistryDataLoader/createContext(RegistryAccess, List<Pair<WritableRegistry<?>, RegistryDataLoader.Loader>>)/anonymous/lookup(ResourceKey<? extends Registry<? extends T>>)", """
                        return Optional.ofNullable((RegistryOps.RegistryInfo<T>) map.get(registryRef)); // Paper - decompile fix
        """);
    }
}
