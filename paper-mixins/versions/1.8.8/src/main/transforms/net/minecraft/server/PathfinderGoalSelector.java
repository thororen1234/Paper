package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalSelector", """
        import org.bukkit.craftbukkit.util.UnsafeList; // CraftBukkit

        """);
        source.replace("after PathfinderGoalSelector/a", "after PathfinderGoalSelector/c", """
            private List<PathfinderGoalSelector.PathfinderGoalSelectorItem> b = new UnsafeList<PathfinderGoalSelector.PathfinderGoalSelectorItem>();
            private List<PathfinderGoalSelector.PathfinderGoalSelectorItem> c = new UnsafeList<PathfinderGoalSelector.PathfinderGoalSelectorItem>();
        """);
        source.insert("after PathfinderGoalSelector/b(PathfinderGoalSelector.PathfinderGoalSelectorItem)/call a", """
                                ((UnsafeList.Itr) iterator).valid = false; // CraftBukkit - mark iterator for reuse
        """);
        source.insert("after PathfinderGoalSelector/b(PathfinderGoalSelector.PathfinderGoalSelectorItem)/call i", """
                            ((UnsafeList.Itr) iterator).valid = false; // CraftBukkit - mark iterator for reuse
        """);
    }
}
