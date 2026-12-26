package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataWatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DataWatcher/b", "after DataWatcher/d", """
            // Spigot Start
            private static final gnu.trove.map.TObjectIntMap classToId = new gnu.trove.map.hash.TObjectIntHashMap( 10, 0.5f, -1 );
            private final gnu.trove.map.TIntObjectMap dataValues = new gnu.trove.map.hash.TIntObjectHashMap( 10, 0.5f, -1 );
            // These exist as an attempt at backwards compatability for (broken) NMS plugins
            private static final Map<Class<?>, Integer> c = gnu.trove.TDecorators.wrap( classToId );
            private final Map<Integer, DataWatcher.WatchableObject> d = gnu.trove.TDecorators.wrap( dataValues );
            // Spigot End
        """);
        source.replace("head DataWatcher/a(int, T)", "after DataWatcher/a(int, T)/integer", """
                int integer = classToId.get(t0.getClass()); // Spigot
        """);
        source.replace("DataWatcher/a(int, T)/equal_to", """
                if (integer == -1) { // Spigot
        """);
        source.replace("DataWatcher/a(int, T)/call containsKey", """
                } else if (this.dataValues.containsKey(i)) { // Spigot
        """);
        source.replace("DataWatcher/a(int, T)/call intValue", """
                    DataWatcher.WatchableObject datawatcher_watchableobject = new DataWatcher.WatchableObject(integer, i, t0); // Spigot
        """);
        source.replace("after DataWatcher/a(int, T)/call lock", "after DataWatcher/a(int, T)/call put", """
                    this.dataValues.put(i, datawatcher_watchableobject); // Spigot
        """);
        source.replace("after DataWatcher/add(int, int)/call lock", "after DataWatcher/add(int, int)/call put", """
                this.dataValues.put(i, datawatcher_watchableobject); // Spigot
        """);
        source.replace("before DataWatcher/j(int)/call get", "before DataWatcher/j(int)/catch", """
                    datawatcher_watchableobject = (DataWatcher.WatchableObject) this.dataValues.get(i); // Spigot
        """);
        source.replace("after DataWatcher/b()/call lock", "after DataWatcher/b()/iterator", """
                    Iterator iterator = this.dataValues.valueCollection().iterator(); // Spigot
        """);
        source.insert("after DataWatcher/b()/if [3/3]", """

                           // Spigot start - copy ItemStacks to prevent ConcurrentModificationExceptions
                            if ( datawatcher_watchableobject.b() instanceof ItemStack )
                            {
                                datawatcher_watchableobject = new WatchableObject(
                                        datawatcher_watchableobject.c(),
                                        datawatcher_watchableobject.a(),
                                        ( (ItemStack) datawatcher_watchableobject.b() ).cloneItemStack()
                                );
                            }
                            // Spigot end
        """);
        source.replace("after DataWatcher/a(PacketDataSerializer)/call lock", "after DataWatcher/a(PacketDataSerializer)/iterator", """
                Iterator iterator = this.dataValues.valueCollection().iterator(); // Spigot
        """);
        source.replace("head DataWatcher/c()", "after DataWatcher/c()/arraylist", """
                ArrayList arraylist = Lists.newArrayList(); // Spigot
        """);
        source.replace("before DataWatcher/c()/datawatcher_watchableobject", "after DataWatcher/c()/call newArrayList", """
                arraylist.addAll(this.dataValues.valueCollection()); // Spigot
                // Spigot start - copy ItemStacks to prevent ConcurrentModificationExceptions
                for ( int i = 0; i < arraylist.size(); i++ )
                {
                    WatchableObject watchableobject = (WatchableObject) arraylist.get( i );
                    if ( watchableobject.b() instanceof ItemStack )
                    {
                        watchableobject = new WatchableObject(
                                watchableobject.c(),
                                watchableobject.a(),
                                ( (ItemStack) watchableobject.b() ).cloneItemStack()
                        );
                        arraylist.set( i, watchableobject );
        """);
        source.insert("after DataWatcher/c()/for_loop", """
                // Spigot end
        """);
        source.replace("head DataWatcher/block", "tail DataWatcher/block", """
                // Spigot Start - remove valueOf
                classToId.put(Byte.class, 0);
                classToId.put(Short.class, 1);
                classToId.put(Integer.class, 2);
                classToId.put(Float.class, 3);
                classToId.put(String.class, 4);
                classToId.put(ItemStack.class, 5);
                classToId.put(BlockPosition.class, 6);
                classToId.put(Vector3f.class, 7);
                // Spigot End
        """);
    }
}
