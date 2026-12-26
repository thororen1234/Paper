package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PropertyManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PropertyManager", """
        import joptsimple.OptionSet; // CraftBukkit

        """);
        source.insert("after PropertyManager/properties", """
            // CraftBukkit start
            private OptionSet options = null;
        """);
        source.replace("before PropertyManager/<init>(Properties)", "head PropertyManager/<init>(Properties)", """
            public PropertyManager(Properties properties, final OptionSet options) {
        """);
        source.insert("tail PropertyManager/<init>(Properties)", """

                this.options = options;
        """);
        source.insert("after PropertyManager/<init>(Properties)", """

            private String getOverride(String name, String value) {
                if ((this.options != null) && (this.options.has(name)) && !name.equals( "online-mode")) { // Spigot
                    return String.valueOf(this.options.valueOf(name));
                }

                return value;
            }
            // CraftBukkit end
        """);
        source.insert("before PropertyManager/savePropertiesFile(Path)/outputstream", """
                    // CraftBukkit start - Don't attempt writing to file if it's read only
                    if (path.toFile().exists() && !path.toFile().canWrite()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before PropertyManager/a(Function<String, V>)/type_cast", "before PropertyManager/a(Function<String, V>)/catch", """
                        return (V) function.apply(s); // CraftBukkit - decompile error
        """);
        source.replace("before PropertyManager/c(String)", "tail PropertyManager/c(String)", """
            @Nullable String getSettingIfExists(final String path) { return this.c(path); } // Paper - OBFHELPER
            @Nullable private String c(String s) { // Paper - OBFHELPER
                return (String) getOverride(s, this.properties.getProperty(s)); // CraftBukkit
        """);
        source.replace("before PropertyManager/b(String, Function<String, V>, Function<V, String>, V)/return", "tail PropertyManager/b(String, Function<String, V>, Function<V, String>, V)", """
                return new PropertyManager.EditableProperty(s, v1, function1); // CraftBukkit - decompile error
        """);
        source.replace("head PropertyManager/getInt(String, int)", "tail PropertyManager/getInt(String, int)", """
                return (Integer) this.a(s, a(Integer::parseInt), i); // CraftBukkit - decompile error
        """);
        source.replace("head PropertyManager/getLong(String, long)", "tail PropertyManager/getLong(String, long)", """
                return (Long) this.a(s, a(Long::parseLong), i); // CraftBukkit - decompile error
        """);
        source.replace("tail PropertyManager/reload(IRegistryCustom, Properties)", "head PropertyManager/reload(IRegistryCustom, Properties)", """
            protected abstract T reload(IRegistryCustom iregistrycustom, Properties properties, OptionSet optionset); // CraftBukkit
        """);
        source.replace("before PropertyManager/EditableProperty/<init>(String, Object, Function)", "head PropertyManager/EditableProperty/<init>(String, Object, Function)", """
                private EditableProperty(String s, V object, Function function) { // CraftBukkit - decompile error
        """);
        source.replace("before PropertyManager/EditableProperty/set(IRegistryCustom, V)/return", "tail PropertyManager/EditableProperty/set(IRegistryCustom, V)", """
                    return PropertyManager.this.reload(iregistrycustom, properties, PropertyManager.this.options); // CraftBukkit
        """);
    }
}
