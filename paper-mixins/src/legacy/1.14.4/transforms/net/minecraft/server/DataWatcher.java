package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataWatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DataWatcher/entity", "before DataWatcher/f", """
            private final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<DataWatcher.Item<?>> entries = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(); // Spigot - use better map // PAIL
            // private final ReadWriteLock lock = new ReentrantReadWriteLock(); // Spigot - not required
        """);
        source.insert("before DataWatcher/register(DataWatcherObject<T>, T)", """
            boolean registrationLocked; // Spigot
        """);
        source.insert("head DataWatcher/register(DataWatcherObject<T>, T)", """
                if (this.registrationLocked) throw new IllegalStateException("Registering datawatcher object after entity initialization"); // Spigot
        """);
        source.replace("before DataWatcher/registerObject(DataWatcherObject<T>, T)/call lock", "before DataWatcher/registerObject(DataWatcherObject<T>, T)/call a", """
                // this.lock.writeLock().lock(); // Spigot - not required
        """);
        source.replace("after DataWatcher/registerObject(DataWatcherObject<T>, T)/assignment", "tail DataWatcher/registerObject(DataWatcherObject<T>, T)", """
                // this.lock.writeLock().unlock(); // Spigot - not required
        """);
        source.insert("head DataWatcher/b(DataWatcherObject<T>)", """
                // Spigot start
                /*
        """);
        source.insert("tail DataWatcher/b(DataWatcherObject<T>)", """
                */
                return (DataWatcher.Item) this.entries.get(datawatcherobject.a());
                // Spigot end
        """);
        source.insert("after DataWatcher/set(DataWatcherObject<T>, T)", """

            // CraftBukkit start - add method from above
            public <T> void markDirty(DataWatcherObject<T> datawatcherobject) {
                this.b(datawatcherobject).a(true);
                this.g = true;
            }
            // CraftBukkit end
        """);
        source.replace("DataWatcher/b()/call lock", """
                    // this.lock.readLock().lock(); // Spigot - not required
        """);
        source.replace("DataWatcher/b()/call unlock", """
                    // this.lock.readLock().unlock(); // Spigot - not required
        """);
        //? if < 1.15.2 {
        /*source.replace("head DataWatcher/a(PacketDataSerializer)", "after DataWatcher/a(PacketDataSerializer)/call lock", """
                // this.lock.readLock().lock(); // Spigot - not required
        """);
        source.replace("DataWatcher/a(PacketDataSerializer)/call unlock", """
                // this.lock.readLock().unlock(); // Spigot - not required
        """);
        *///?}
        source.replace("DataWatcher/c()/call lock", """
                // this.lock.readLock().lock(); // Spigot - not required
        """);
        source.replace("before DataWatcher/c()/call unlock", "before DataWatcher/c()/return", """
                // this.lock.readLock().unlock(); // Spigot - not required
        """);
        source.replace("after DataWatcher/e()/assignment", "after DataWatcher/e()/call lock", """
                // this.lock.readLock().lock(); // Spigot - not required
        """);
        source.replace("before DataWatcher/e()/call unlock", "tail DataWatcher/e()", """
                // this.lock.readLock().unlock(); // Spigot - not required
        """);
    }
}
