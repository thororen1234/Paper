package io.papermc.paper.transforms.net.minecraft.network.syncher;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SynchedEntityData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SynchedEntityData/isDirty()", """
            // CraftBukkit start - add method from above
            public <T> void markDirty(final EntityDataAccessor<T> accessor) {
                this.getItem(accessor).setDirty(true);
                this.isDirty = true;
            }
            // CraftBukkit end

        """);
        source.insert("before SynchedEntityData/DataItem", """
            // Paper start
            // We need to pack all as we cannot rely on "non default values" or "dirty" ones.
            // Because these values can possibly be desynced on the client.
            public List<SynchedEntityData.DataValue<?>> packAll() {
                final List<SynchedEntityData.DataValue<?>> values = new ArrayList<>(this.itemsById.length);
                for (final DataItem<?> item : this.itemsById) {
                    values.add(item.value());
                }

                return values;
            }
            // Paper end

        """);
    }
}
