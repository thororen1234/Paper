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
        source.replace("before Settings/<init>(Properties)", "after Settings/<init>(Properties)/modifiers", """
            public Settings(Properties properties, final joptsimple.OptionSet options) {
        """);
        source.insert("tail Settings/<init>(Properties)", """
                this.options = options;
            }

            private String getOverride(String name, String value) {
                if ((this.options != null) && (this.options.has(name))) {
                    return String.valueOf(this.options.valueOf(name));
                }

                return value;
                // CraftBukkit end
        """);
        source.insert("head Settings/loadFromFile(Path)", """
                if (!Files.exists(path)) return new Properties(); // CraftBukkit - SPIGOT-7465, MC-264979: Don't load if file doesn't exist
        """);
        source.replace("head Settings/store(Path)", "after Settings/store(Path)/use Files", """
                try /*(Writer bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8))*/ { // Paper
                    // CraftBukkit start - Don't attempt writing to file if it's read only
                    if (path.toFile().exists() && !path.toFile().canWrite()) {
                        Settings.LOGGER.warn("Can not write to file {}, skipping.", path); // Paper - log message file is read-only
                        return;
                    }
                    // CraftBukkit end
                    // Paper start - allow skipping server.properties comments
                    java.io.OutputStream outputstream = Files.newOutputStream(path);
                    java.io.BufferedOutputStream bufferedOutputStream = !skipComments ? new java.io.BufferedOutputStream(outputstream) : new java.io.BufferedOutputStream(outputstream) {
                        private boolean isRightAfterNewline = true; // If last written char was newline
                        private boolean isComment = false; // Are we writing comment currently?

                        @Override
                        public void write(@org.jetbrains.annotations.NotNull byte[] b) throws IOException {
                            this.write(b, 0, b.length);
                        }

                        @Override
                        public void write(@org.jetbrains.annotations.NotNull byte[] bbuf, int off, int len) throws IOException {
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
                    java.io.BufferedWriter bufferedWriter = new java.io.BufferedWriter(new java.io.OutputStreamWriter(bufferedOutputStream, java.nio.charset.StandardCharsets.UTF_8.newEncoder()));
                    // Paper end - allow skipping server.properties comments
        """);
        source.replace("head Settings/getStringRaw(String)/block", "tail Settings/getStringRaw(String)", """
                return (String)this.getOverride(key, this.properties.getProperty(key)); // CraftBukkit
        """);
        source.insert("head Settings/get(String, Function<String, V>, Function<V, String>, V)", """
                // CraftBukkit start
                try {
                    return this.get0(key, serializer, deserializer, defaultValue);
                } catch (Exception ex) {
                    throw new RuntimeException("Could not load invalidly configured property '" + key + "'", ex);
                }
            }
            private <V> V get0(String key, Function<String, V> serializer, Function<V, String> deserializer, V defaultValue) {
                // CraftBukkit end
        """);
        source.replace("tail Settings/reload(RegistryAccess, Properties)", "after Settings/reload(RegistryAccess, Properties)", """
            protected abstract T reload(RegistryAccess registryAccess, Properties properties, joptsimple.OptionSet optionset); // CraftBukkit
        """);
        source.replace("before Settings/MutableValue/update(RegistryAccess, V)/return", "tail Settings/MutableValue/update(RegistryAccess, V)", """
                    return Settings.this.reload(registryAccess, properties, Settings.this.options); // CraftBukkit
        """);
    }
}
