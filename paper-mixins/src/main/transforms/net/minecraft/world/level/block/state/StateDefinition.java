package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StateDefinition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StateDefinition/createSingletonState(O, StateDefinition.Factory<O, S>)", """
            // Paper start - optimise blockstate property access
            private static <O, S extends StateHolder<O, S>> ImmutableList<S> initStateTables(final ImmutableList<S> states) {
                if (!states.isEmpty()) {
                    ((ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccessStateHolder<O, S>)(StateHolder<O, S>)states.get(0)).moonrise$init(states);
                }
                return states;
            }
            // Paper end - optimise blockstate property access

        """);
        source.replace("StateDefinition/createSingletonState(O, StateDefinition.Factory<O, S>)/call of", """
                return initStateTables(ImmutableList.of(singletonState));  // Paper - optimise blockstate property access
        """);
        source.replace("StateDefinition/createSinglePropertyStates(O, StateDefinition.Factory<O, S>, Property<T>)/call build", """
                return initStateTables(states.build());  // Paper - optimise blockstate property access
        """);
        source.replace("StateDefinition/createMultiPropertyStates(O, StateDefinition.Factory<O, S>, Map<String, Property<?>>)/call build", """
                return initStateTables(states.build());  // Paper - optimise blockstate property access
        """);
    }
}
