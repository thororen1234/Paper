package com.destroystokyo.paper.utils;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.LongAdder;
//? if >= 1.13.2 {
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
//?}

public class CachedSizeConcurrentLinkedQueue<E> extends ConcurrentLinkedQueue<E> {
    private final LongAdder cachedSize = new LongAdder();

    @Override
    //? if >= 1.13.2 {
    public boolean add(@NotNull E e) {
    //?} else {
    /*public boolean add(E e) {
    *///?}
        boolean result = super.add(e);
        if (result) {
            cachedSize.increment();
        }
        return result;
    }

    //? if >= 1.13.2 {
    @Nullable
    //?}
    @Override
    public E poll() {
        E result = super.poll();
        if (result != null) {
            cachedSize.decrement();
        }
        return result;
    }

    @Override
    public int size() {
        return cachedSize.intValue();
    }
}
