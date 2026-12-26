package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PropertyManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        import joptsimple.OptionSet; // CraftBukkit
        """);
        source.insert("before PropertyManager/a()", """
            // CraftBukkit start
            private OptionSet options = null;

            public PropertyManager(final OptionSet options) {
                this((File) options.valueOf("config"));

                this.options = options;
            }

            private <T> T getOverride(String name, T value) {
                if ((this.options != null) && (this.options.has(name)) && !name.equals( "online-mode")) { // Spigot
                    return (T) this.options.valueOf(name);
                }

                return value;
            }
            // CraftBukkit end

        """);
        source.insert("before PropertyManager/savePropertiesFile()/assignment", """
                    // CraftBukkit start - Don't attempt writing to file if it's read only
                    if (this.file.exists() && !this.file.canWrite()) {
                        return;
                    }
                    // CraftBukkit end

        """);
        source.replace("before PropertyManager/getString(String, String)/return", "tail PropertyManager/getString(String, String)", """
                return getOverride(s, this.properties.getProperty(s, s1)); // CraftBukkit
        """);
        source.replace("before PropertyManager/getInt(String, int)/call parseInt", "before PropertyManager/getInt(String, int)/catch", """
                    return getOverride(s, Integer.parseInt(this.getString(s, "" + i))); // CraftBukkit
        """);
        source.replace("after PropertyManager/getInt(String, int)/call savePropertiesFile", "tail PropertyManager/getInt(String, int)/block [3/3]", """
                    return getOverride(s, i); // CraftBukkit
        """);
        source.replace("before PropertyManager/getLong(String, long)/call parseLong", "before PropertyManager/getLong(String, long)/catch", """
                    return getOverride(s, Long.parseLong(this.getString(s, "" + i))); // CraftBukkit
        """);
        source.replace("after PropertyManager/getLong(String, long)/call savePropertiesFile", "tail PropertyManager/getLong(String, long)/block [3/3]", """
                    return getOverride(s, i); // CraftBukkit
        """);
        source.replace("before PropertyManager/getBoolean(String, boolean)/call getString", "before PropertyManager/getBoolean(String, boolean)/catch", """
                    return getOverride(s, Boolean.parseBoolean(this.getString(s, "" + flag))); //CraftBukkit
        """);
        source.replace("after PropertyManager/getBoolean(String, boolean)/call savePropertiesFile", "tail PropertyManager/getBoolean(String, boolean)/block [3/3]", """
                    return getOverride(s, flag); // CraftBukkit
        """);
    }
}
