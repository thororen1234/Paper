package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Settings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Settings/properties", """
            private static final boolean skipComments = Boolean.getBoolean("Paper.skipServerPropertiesComments"); // Paper - allow skipping server.properties comments
            // CraftBukkit start
            private joptsimple.OptionSet options = null;
        """);
        source.replace("Settings/<init>(Properties)/properties", "    public Settings(final Properties properties, final joptsimple.OptionSet options) {\n");
        source.insert("after Settings/<init>(Properties)/use this", """
                this.options = options;
            }

            private String getOverride(final String name, final String value) {
                if (this.options != null && this.options.has(name)) {
                    return String.valueOf(this.options.valueOf(name));
                }

                return value;
                // CraftBukkit end
        """);
        source.insert("after Settings/loadFromFile(Path)/file", """
                if (!Files.exists(file)) return new Properties(); // CraftBukkit - SPIGOT-7465, MC-264979: Don't load if file doesn't exist
        """);
        source.replace("Settings/store(Path)/call newBufferedWriter", """
                try /*(Writer os = Files.newBufferedWriter(output, StandardCharsets.UTF_8))*/ { // Paper
                    // CraftBukkit start - Don't attempt writing to file if it's read only
                    if (output.toFile().exists() && !output.toFile().canWrite()) {
                        Settings.LOGGER.warn("Can not write to file {}, skipping.", output); // Paper - log message file is read-only
                        return;
                    }
                    // CraftBukkit end
                    // Paper start - allow skipping server.properties comments
                    java.io.OutputStream outputstream = Files.newOutputStream(output);
                    java.io.BufferedOutputStream bufferedOutputStream = !skipComments ? new java.io.BufferedOutputStream(outputstream) : new java.io.BufferedOutputStream(outputstream) {
                        private boolean isRightAfterNewline = true; // If last written char was newline
                        private boolean isComment = false; // Are we writing comment currently?

                        @Override
                        public void write(byte[] b) throws IOException {
                            this.write(b, 0, b.length);
                        }

                        @Override
                        public void write(byte[] bbuf, int off, int len) throws IOException {
                            int latest_offset = off; // The latest offset, updated when comment ends
                            for (int index = off; index < off + len; ++index ) {
                                byte c = bbuf[index];
                                boolean isNewline = (c == '\\n' || c == '\\r');
                                if (isNewline && this.isComment) {
                                    // Comment has ended
                                    this.isComment = false;
                                    latest_offset = index+1;
                                }
                                if (c == '#' && this.isRightAfterNewline) {
                                    this.isComment = true;
                                    if (index != latest_offset) {
                                        // We got some non-comment data earlier
                                        super.write(bbuf, latest_offset, index-latest_offset);
                                    }
                                }
                                this.isRightAfterNewline = isNewline; // Store for next iteration

                            }
                            if (latest_offset < off+len && !this.isComment) {
                                // We have some unwritten data, that isn't part of a comment
                                super.write(bbuf, latest_offset, (off + len) - latest_offset);
                            }
                        }
                    };
                    java.io.BufferedWriter os = new java.io.BufferedWriter(new java.io.OutputStreamWriter(bufferedOutputStream, java.nio.charset.StandardCharsets.UTF_8.newEncoder()));
                    // Paper end - allow skipping server.properties comments
        """);
        source.replace("Settings/getStringRaw(String)/call get", "        return (String)this.getOverride(key, this.properties.getProperty(key)); // CraftBukkit\n");
        source.insert("before Settings/get(String, Function<String, @Nullable V>, Function<V, String>, V)/call getStringRaw", """
                // CraftBukkit start
                try {
                    return this.get0(key, deserializer, serializer, defaultValue);
                } catch (Exception ex) {
                    throw new RuntimeException("Could not load invalidly configured property '" + key + "'", ex);
                }
            }

            private <V> V get0(final String key, final Function<String, @Nullable V> deserializer, final Function<V, String> serializer, final V defaultValue) {
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("Settings/reload(RegistryAccess, Properties)", """
                protected abstract T reload(final RegistryAccess registryAccess, final Properties properties, final joptsimple.OptionSet options); // CraftBukkit
            """);
            source.replace("Settings/MutableValue/update(RegistryAccess, V)/call reload", """
                        return Settings.this.reload(registryAccess, properties, Settings.this.options); // CraftBukkit
            """);
        } else {
            source.replace("Settings/reload(HolderGetter.Provider, Properties)", """
                protected abstract T reload(HolderGetter.Provider registryAccess, final Properties properties, final joptsimple.OptionSet options); // CraftBukkit
            """);
            source.replace("Settings/MutableValue/update(HolderGetter.Provider, V)/call reload", """
                        return Settings.this.reload(registryAccess, properties, Settings.this.options); // CraftBukkit
            """);
        }
    }
}
