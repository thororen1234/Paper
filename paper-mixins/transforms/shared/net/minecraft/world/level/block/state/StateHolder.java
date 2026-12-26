package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StateHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StateHolder/type_parameter", """
        public abstract class StateHolder<O, S> implements ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccessStateHolder<O, S> { // Paper - optimise blockstate property access
        """);
        source.replace("before StateHolder/propertyKeys", "after StateHolder/propertyValues", """
            private Property<?>[] propertyKeys; // Paper - optimise blockstate property access - remove final
            private Comparable<?>[] propertyValues; // Paper - optimise blockstate property access - remove final
        """);
        source.insert("before StateHolder/<init>(O, Property<?>[], Comparable<?>[])", """
            // Paper start - optimise blockstate property access
            protected ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util.ZeroCollidingReferenceStateTable<O, S> optimisedTable;
            protected final long tableIndex;

            @Override
            public final long moonrise$getTableIndex() {
                return this.tableIndex;
            }

            @Override
            public final void moonrise$init(final Collection<S> states) {
                this.optimisedTable.loadInTable(states);

                // de-duplicate the tables and remove values, properties, neighbours arrays
                for (final S neighbour : states) {
                    ((StateHolder<O, S>)(Object)(StateHolder<O, S>)neighbour).optimisedTable = this.optimisedTable;
                    ((StateHolder<O, S>)(Object)(StateHolder<O, S>)neighbour).propertyKeys = null;
                    ((StateHolder<O, S>)(Object)(StateHolder<O, S>)neighbour).propertyValues = null;
                    ((StateHolder<O, S>)(Object)(StateHolder<O, S>)neighbour).neighbors = null;
                }
            }
            // Paper end - optimise blockstate property access

        """);
        source.insert("after StateHolder/<init>(O, Property<?>[], Comparable<?>[])/access propertyValues", """

                // Paper start - optimise blockstate property access
                this.optimisedTable = new ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util.ZeroCollidingReferenceStateTable<>(propertyKeys);
                this.tableIndex = this.optimisedTable.getIndex((StateHolder<O, S>)(Object)this, propertyKeys, propertyValues);
                // Paper end - optimise blockstate property access
        """);
        source.replace("StateHolder/getProperties()/call of", "        return this.optimisedTable.getProperties(); // Paper - optimise blockstate property access\n");
        source.replace("StateHolder/hasProperty(Property<?>)/call valueIndex", """
                return property != null && this.optimisedTable.hasProperty(property); // Paper - optimise blockstate property access
        """);
        source.replace("before StateHolder/getNullableValue(Property<T>)/call valueIndex", "after StateHolder/getNullableValue(Property<T>)/call cast", """
                return property == null ? null : this.optimisedTable.get(this.tableIndex, property); // Paper - optimise blockstate property access
        """);
        source.replace("before StateHolder/getValue(Property<T>)/call getNullableValue", "after StateHolder/getValue(Property<T>)/return", """
                // Paper start - optimise blockstate property access
                final T ret = this.optimisedTable.get(this.tableIndex, property);
                if (ret != null) {
                    return ret;
        """);
        source.insert("after StateHolder/getValue(Property<T>)/if", """
                throw new IllegalArgumentException("Cannot get property " + property + " as it does not exist in " + this.owner);
                // Paper end - optimise blockstate property access
        """);
        if (source.version().equals("26.3")) {
            source.replace("before StateHolder/setValue(Property<T>, V)/call valueIndex", "after StateHolder/setValue(Property<T>, V)/call setValueInternal", """
                    // Paper start - optimise blockstate property access
                    final S ret = this.optimisedTable.set(this.tableIndex, property, value);
                    if (ret != null) {
                        return ret;
            """);
            source.insert("after StateHolder/setValue(Property<T>, V)/if", """
                    throw new IllegalArgumentException("Cannot set property " + property + " to " + value + " on " + this.owner);
                    // Paper end - optimise blockstate property access
            """);
            source.replace("before StateHolder/trySetValue(Property<T>, V)/call valueIndex", "after StateHolder/trySetValue(Property<T>, V)/call setValueInternal", """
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
        } else {
            source.replace("before StateHolder/setValue(Property<T>, T)/call valueIndex", "after StateHolder/setValue(Property<T>, T)/call setValueInternal", """
                    // Paper start - optimise blockstate property access
                    final S ret = this.optimisedTable.set(this.tableIndex, property, value);
                    if (ret != null) {
                        return ret;
            """);
            source.insert("after StateHolder/setValue(Property<T>, T)/if", """
                    throw new IllegalArgumentException("Cannot set property " + property + " to " + value + " on " + this.owner);
                    // Paper end - optimise blockstate property access
            """);
            source.replace("before StateHolder/trySetValue(Property<T>, T)/call valueIndex", "after StateHolder/trySetValue(Property<T>, T)/call setValueInternal", """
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
        }
        source.replace("StateHolder/isSingletonState()/equal_to", """
                return this.optimisedTable.isSingletonState(); // Paper - optimise blockstate property access
        """);
        source.replace("before StateHolder/getValues()/length", "after StateHolder/getValues()/call empty", """
                // Paper start - optimise blockstate property access
                return this.optimisedTable.getProperties().stream().map((final Property<?> prop) -> {
                    return createValue(prop, StateHolder.this.getValue(prop));
                });
                // Paper end - optimise blockstate property access
        """);
        source.replace("StateHolder/createValue(Property<T>, Comparable<?>)/propertyKey", """
            public static <T extends Comparable<T>> Property.Value<T> createValue(final Property<T> propertyKey, final Comparable<?> propertyValue) { // Paper - public
        """);
    }
}
