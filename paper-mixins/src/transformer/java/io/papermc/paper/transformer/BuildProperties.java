package io.papermc.paper.transformer;

import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.service.IGlobalPropertyService;
import org.spongepowered.asm.service.IPropertyKey;

public final class BuildProperties implements IGlobalPropertyService {

    private record Key(String name) implements IPropertyKey {
    }

    private final Map<IPropertyKey, Object> values = new HashMap<>();

    @Override
    public IPropertyKey resolveKey(final String name) {
        return new Key(name);
    }

    @Override
    public <T> @Nullable T getProperty(final IPropertyKey key) {
        return this.getProperty(key, null);
    }

    @Override
    public void setProperty(final IPropertyKey key, final Object value) {
        this.values.put(key, value);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getProperty(final IPropertyKey key, final T fallback) {
        return (T) this.values.getOrDefault(key, fallback);
    }

    @Override
    public String getPropertyString(final IPropertyKey key, final String fallback) {
        final Object value = this.values.get(key);
        return value == null ? fallback : value.toString();
    }
}
