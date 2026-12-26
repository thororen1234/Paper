package io.papermc.paper.transforms.net.minecraft.network.syncher;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SynchedEntityData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SynchedEntityData/getItem(EntityDataAccessor<T>)", "head SynchedEntityData/getItem(EntityDataAccessor<T>)", """
            public <T> SynchedEntityData.DataItem<T> getItem(EntityDataAccessor<T> key) { // Paper - public
        """);
        source.insert("after SynchedEntityData/assignValue(SynchedEntityData.DataItem<T>, SynchedEntityData.DataValue<?>)", """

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
