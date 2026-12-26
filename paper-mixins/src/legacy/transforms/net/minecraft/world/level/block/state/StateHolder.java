package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StateHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after StateHolder/propertiesCodec", """
            protected final io.papermc.paper.util.table.ZeroCollidingReferenceStateTable optimisedTable; // Paper - optimise state lookup
        """);
        //? if >= 1.20.6 {
        source.insert("tail StateHolder/<init>(O, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<S>)", """
                this.optimisedTable = new io.papermc.paper.util.table.ZeroCollidingReferenceStateTable(this, propertyMap); // Paper - optimise state lookup
        """);
        //?} else {
        /*source.insert("tail StateHolder/<init>(O, ImmutableMap<Property<?>, Comparable<?>>, MapCodec<S>)", """
                this.optimisedTable = new io.papermc.paper.util.table.ZeroCollidingReferenceStateTable(this, entries); // Paper - optimise state lookup
        """);
        *///?}
        source.replace("head StateHolder/hasProperty(Property<T>)", "tail StateHolder/hasProperty(Property<T>)", """
                return this.optimisedTable.get(property) != null; // Paper - optimise state lookup
        """);
        source.replace("head StateHolder/getValue(Property<T>)", "before StateHolder/getValue(Property<T>)/if", """
                Comparable<?> comparable = this.optimisedTable.get(property); // Paper - optimise state lookup
        """);
        source.replace("head StateHolder/getOptionalValue(Property<T>)", "before StateHolder/getOptionalValue(Property<T>)/return", """
                Comparable<?> comparable = this.optimisedTable.get(property); // Paper - optimise state lookup
        """);
        source.replace("head StateHolder/setValue(Property<T>, V)", "after StateHolder/setValue(Property<T>, V)/if [2/2]", """
                // Paper start - optimise state lookup
                final S ret = (S)this.optimisedTable.get(property, value);
                if (ret == null) {
                    throw new IllegalArgumentException("Cannot set property " + property + " to " + value + " on " + this.owner + ", it is not an allowed value");
        """);
        source.insert("tail StateHolder/setValue(Property<T>, V)", """
                return ret;
                // Paper end - optimise state lookup
        """);
        source.replace("StateHolder/populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S>)/type_cast", """
                    this.neighbours = (Table<Property<?>, Comparable<?>, S>)(table.isEmpty() ? table : ArrayTable.create(table)); this.optimisedTable.loadInTable((Table)this.neighbours, this.values); // Paper - optimise state lookup
        """);
    }
}
