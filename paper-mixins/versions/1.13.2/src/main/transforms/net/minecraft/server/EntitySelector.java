package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntitySelector/e(CommandListenerWrapper)", "before EntitySelector/e(CommandListenerWrapper)/throw", """
                if (this.m && !commandlistenerwrapper.hasPermission(2, "minecraft.command.selector")) { // CraftBukkit
        """);
        source.replace("EntitySelector/a(List<Entity>, WorldServer, Vec3D, Predicate<Entity>)/use axisalignedbb", """
                    list.addAll(worldserver.a(oclass, axisalignedbb, (java.util.function.Predicate<Entity>) predicate::test)); // CraftBukkit - decompile error
        """);
    }
}
