package io.papermc.paper.datacomponent.item;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Holds the custom model data.
 * @see io.papermc.paper.datacomponent.DataComponentTypes#CUSTOM_MODEL_DATA
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface CustomModelData {

    @Contract(value = "_ -> new", pure = true)
    static CustomModelData customModelData(final int id) {
        return ItemComponentTypesBridge.bridge().customModelData(id);
    }

    /**
     * Gets the custom model data id.
     *
     * @return the id
     */
    @Contract(pure = true)
    int id();
}
