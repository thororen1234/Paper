package io.papermc.paper.testing;

import java.util.Collections;
import java.util.Iterator;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record EmptyRegistry() implements Registry<Keyed> {

    @NotNull
    @Override
    public Iterator<Keyed> iterator() {
        return Collections.emptyIterator();
    }

    @Override
    public @Nullable Keyed get(@NotNull final NamespacedKey key) {
        return null;
    }
}
