package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IntCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IntCache/a(int)/new_array [1/3]", "before IntCache/a(int)/return [1/5]", """
                        if (c.size() < org.spigotmc.SpigotConfig.intCacheLimit) IntCache.c.add(aint);
        """);
        source.replace("after IntCache/a(int)/minus [1/2]", "before IntCache/a(int)/return [2/5]", """
                        if (c.size() < org.spigotmc.SpigotConfig.intCacheLimit) IntCache.c.add(aint);
        """);
        source.replace("after IntCache/a(int)/new_array [2/3]", "before IntCache/a(int)/return [3/5]", """
                    if (e.size() < org.spigotmc.SpigotConfig.intCacheLimit) IntCache.e.add(aint);
        """);
        source.replace("after IntCache/a(int)/new_array [3/3]", "before IntCache/a(int)/return [4/5]", """
                    if (e.size() < org.spigotmc.SpigotConfig.intCacheLimit) IntCache.e.add(aint);
        """);
        source.replace("after IntCache/a(int)/minus [2/2]", "before IntCache/a(int)/return [5/5]", """
                    if (e.size() < org.spigotmc.SpigotConfig.intCacheLimit) IntCache.e.add(aint);
        """);
    }
}
