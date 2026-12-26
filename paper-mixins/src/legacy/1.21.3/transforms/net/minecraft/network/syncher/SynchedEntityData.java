package io.papermc.paper.transforms.net.minecraft.network.syncher;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SynchedEntityData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SynchedEntityData/getItem(EntityDataAccessor<T>)", "after SynchedEntityData/getItem(EntityDataAccessor<T>)/key", """
            public <T> SynchedEntityData.DataItem<T> getItem(EntityDataAccessor<T> key) { // Paper - public
        """);
        //? if >= 1.21.4 {
        source.insert("before SynchedEntityData/isDirty()", """
            // CraftBukkit start - add method from above
            public <T> void markDirty(final EntityDataAccessor<T> entityDataAccessor) {
                this.getItem(entityDataAccessor).setDirty(true);
                this.isDirty = true;
            }
            // CraftBukkit end

        """);
        //?}
        source.insert("before SynchedEntityData/DataItem", """
            // Paper start
            // We need to pack all as we cannot rely on "non default values" or "dirty" ones.
            // Because these values can possibly be desynced on the client.
            @Nullable
            public List<SynchedEntityData.DataValue<?>> packAll() {
                final List<SynchedEntityData.DataValue<?>> list = new ArrayList<>();
                for (final DataItem<?> dataItem : this.itemsById) {
                    list.add(dataItem.value());
                }

                return list;
            }
            // Paper end

        """);
    }
}
