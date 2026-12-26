package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerFunctionLibrary implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.4.1")) {
            source.insert("after ServerFunctionLibrary/<init>(PermissionSet, HolderLookup.Provider, FeatureFlagSet, ParseBox)/use filteredRegistries", """
                            , new CommandSourceStack(net.minecraft.commands.CommandSource.NULL, net.minecraft.world.phys.Vec3.ZERO, net.minecraft.world.phys.Vec2.ZERO, null, functionCompilationPermissions, net.minecraft.network.chat.CommonComponents.EMPTY, null) // Paper - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
            """);
        }
        source.replace("ServerFunctionLibrary/reload(PreparableReloadListener.SharedState, Executor, PreparableReloadListener.PreparationBarrier, Executor)/call getFirst", """
                            this.tags = this.tagsLoader.build((Map<Identifier, List<TagLoader.EntryWithSource>>)data.getFirst(), null); // Paper - command function tags are not implemented yet
        """);
    }
}
