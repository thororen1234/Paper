package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StoredUserList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access nio", """
        import java.lang.reflect.ParameterizedType; // Paper
        import java.lang.reflect.Type; // Paper
        """);
        source.replace("after StoredUserList/file", "after StoredUserList/map", """
            // Paper - replace HashMap is ConcurrentHashMap
            private final Map<String, V> map = Maps.newConcurrentMap();
            private boolean e = true;
            private static final ParameterizedType f = new ParameterizedType() {
                public Type[] getActualTypeArguments() {
                    return new Type[]{StoredUserEntry.class};
                }

                public Type getRawType() {
                    return List.class;
                }

                public Type getOwnerType() {
                    return null;
                }
            };
        """);
        source.replace("after StoredUserList/get(K)/key", "tail StoredUserList/get(K)", """
                // Paper start
                // this.g();
                // return (V) this.d.get(this.a(k0)); // CraftBukkit - fix decompile error
                return (V) this.map.computeIfPresent(this.getKeyForUser(key), (k, v) -> {
                    return v.hasExpired() ? null : v;
                });
                // Paper end
        """);
        source.replace("head StoredUserList/isEmpty()", "tail StoredUserList/isEmpty()", """
                // return this.d.size() < 1; // Paper
                return this.map.isEmpty(); // Paper - readability is the goal. As an aside, isEmpty() uses only sumCount() and a comparison. size() uses sumCount(), casts, and boolean logic
        """);
        source.replace("head StoredUserList/removeExpired()", "after StoredUserList/removeExpired()/iterator", """
                /*List<K> list = Lists.newArrayList();
                Iterator iterator = this.d.values().iterator();
        """);
        source.replace("StoredUserList/removeExpired()/call add", """
                        list.add(v0.getKey());
        """);
        source.replace("before StoredUserList/removeExpired()/call remove", "after StoredUserList/removeExpired()/block [4/4]", """
                    this.d.remove(this.a(k0));
                }*/
        """);
        source.insert("tail StoredUserList/removeExpired()", """
                this.map.values().removeIf(StoredUserEntry::hasExpired);
                // Paper end
        """);
        source.insert("head StoredUserList/save()", """
                this.removeExpired(); // Paper - remove expired values before saving
        """);
        source.insert("after StoredUserList/load()/jsonarray", """
                        com.google.common.base.Preconditions.checkState(jsonarray != null, "The file \\"" + this.file.getName() + "\\" is either empty or corrupt"); // Paper
        """);
    }
}
