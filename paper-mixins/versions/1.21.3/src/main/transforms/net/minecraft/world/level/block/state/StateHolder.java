package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StateHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before StateHolder", "after StateHolder/type_parameter", """
        public abstract class StateHolder<O, S> implements ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccessStateHolder { // Paper - optimise blockstate property access
        """);
        source.replace("StateHolder/values", """
            private Reference2ObjectArrayMap<Property<?>, Comparable<?>> values; // Paper - optimise blockstate property access - remove final
        """);
        source.insert("before StateHolder/<init>(O, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<S>)", """
            // Paper start - optimise blockstate property access
            protected ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util.ZeroCollidingReferenceStateTable<O, S> optimisedTable;
            protected final long tableIndex;

            @Override
            public final long moonrise$getTableIndex() {
                return this.tableIndex;
            }
            // Paper end - optimise blockstate property access

        """);
        source.insert("tail StateHolder/<init>(O, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<S>)", """
                // Paper start - optimise blockstate property access
                this.optimisedTable = new ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util.ZeroCollidingReferenceStateTable<>(this.values.keySet());
                this.tableIndex = this.optimisedTable.getIndex((StateHolder<O, S>)(Object)this);
                // Paper end - optimise blockstate property access
        """);
        source.replace("head StateHolder/getProperties()", "tail StateHolder/getProperties()", """
                return this.optimisedTable.getProperties(); // Paper - optimise blockstate property access
        """);
        source.replace("head StateHolder/hasProperty(Property<T>)", "tail StateHolder/hasProperty(Property<T>)", """
                return property != null && this.optimisedTable.hasProperty(property); // Paper - optimise blockstate property access
        """);
        source.replace("head StateHolder/getValue(Property<T>)", "after StateHolder/getValue(Property<T>)/return", """
                // Paper start - optimise blockstate property access
                final T ret = this.optimisedTable.get(this.tableIndex, property);
                if (ret != null) {
                    return ret;
        """);
        source.insert("tail StateHolder/getValue(Property<T>)", """
                throw new IllegalArgumentException("Cannot get property " + property + " as it does not exist in " + this.owner);
                // Paper end - optimise blockstate property access
        """);
        source.replace("head StateHolder/getNullableValue(Property<T>)/block", "tail StateHolder/getNullableValue(Property<T>)", """
                return property == null ? null : this.optimisedTable.get(this.tableIndex, property); // Paper - optimise blockstate property access
        """);
        source.replace("head StateHolder/setValue(Property<T>, V)", "after StateHolder/setValue(Property<T>, V)/return", """
                // Paper start - optimise blockstate property access
                final S ret = this.optimisedTable.set(this.tableIndex, property, value);
                if (ret != null) {
                    return ret;
        """);
        source.insert("tail StateHolder/setValue(Property<T>, V)", """
                throw new IllegalArgumentException("Cannot set property " + property + " to " + value + " on " + this.owner);
                // Paper end - optimise blockstate property access
        """);
        source.replace("head StateHolder/trySetValue(Property<T>, V)", "tail StateHolder/trySetValue(Property<T>, V)", """
                // Paper start - optimise blockstate property access
                if (property == null) {
                    return (S)(StateHolder<O, S>)(Object)this;
                }
                final S ret = this.optimisedTable.trySet(this.tableIndex, property, value, (S)(StateHolder<O, S>)(Object)this);
                if (ret != null) {
                    return ret;
                }
                throw new IllegalArgumentException("Cannot set property " + property + " to " + value + " on " + this.owner);
                // Paper end - optimise blockstate property access
        """);
        source.replace("head StateHolder/populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S>)", "after StateHolder/populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S>)/map", """
                // Paper start - optimise blockstate property access
                final Map<Map<Property<?>, Comparable<?>>, S> map = states;
                if (this.optimisedTable.isLoaded()) {
                    return;
                }
                this.optimisedTable.loadInTable(map);
        """);
        source.replace("before StateHolder/populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S>)/entry", "after StateHolder/populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S>)/enhanced_for_loop", """
                // de-duplicate the tables
                for (final Map.Entry<Map<Property<?>, Comparable<?>>, S> entry : map.entrySet()) {
                    final S value = entry.getValue();
                    ((StateHolder<O, S>)value).optimisedTable = this.optimisedTable;
                }
        """);
        source.replace("StateHolder/populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S>)/assignment", """
                // remove values arrays
                for (final Map.Entry<Map<Property<?>, Comparable<?>>, S> entry : map.entrySet()) {
                    final S value = entry.getValue();
                    ((StateHolder<O, S>)value).values = null;
        """);
        source.insert("tail StateHolder/populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S>)", """

                return;
                // Paper end  optimise blockstate property access
        """);
        source.replace("head StateHolder/getValues()", "tail StateHolder/getValues()", """
                // Paper start - optimise blockstate property access
                ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util.ZeroCollidingReferenceStateTable<O, S> table = this.optimisedTable;
                // We have to use this.values until the table is loaded
                return table.isLoaded() ? table.getMapView(this.tableIndex) : this.values;
                // Paper end - optimise blockstate property access
        """);
    }
}
