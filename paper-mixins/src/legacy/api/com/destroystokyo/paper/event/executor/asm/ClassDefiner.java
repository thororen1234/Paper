package com.destroystokyo.paper.event.executor.asm;

//? if >= 1.16.5 {
import org.jetbrains.annotations.NotNull;
//?} else if >= 1.13.2 {
/*import com.destroystokyo.paper.utils.UnsafeUtils;
import org.jetbrains.annotations.NotNull;
*///?} else {
/*import com.destroystokyo.paper.utils.UnsafeUtils;
*///?}

public interface ClassDefiner {

    /**
     * Returns if the defined classes can bypass access checks
     *
     * @return if classes bypass access checks
     */
    public default boolean isBypassAccessChecks() {
        return false;
    }

    /**
     * Define a class
     *
     * @param parentLoader the parent classloader
     * @param name         the name of the class
     * @param data         the class data to load
     * @return the defined class
     * @throws ClassFormatError     if the class data is invalid
     * @throws NullPointerException if any of the arguments are null
     */
    //? if >= 1.13.2 {
    @NotNull
    public Class<?> defineClass(@NotNull ClassLoader parentLoader, @NotNull String name, @NotNull byte[] data);
    //?} else {
    /*public Class<?> defineClass(ClassLoader parentLoader, String name, byte[] data);
    *///?}

    //? if >= 1.13.2 {
    @NotNull
    //?}
    public static ClassDefiner getInstance() {
        return SafeClassDefiner.INSTANCE;
    }

}
