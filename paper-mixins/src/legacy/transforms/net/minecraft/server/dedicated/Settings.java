package io.papermc.paper.transforms.net.minecraft.server.dedicated;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Settings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Settings/properties", """
            private static final boolean skipComments = Boolean.getBoolean("Paper.skipServerPropertiesComments"); // Paper - allow skipping server.properties comments
        """);
        source.insert("before Settings/store(Path)/return", """
                        Settings.LOGGER.warn("Can not write to file {}, skipping.", path); // Paper - log message file is read-only
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Settings/store(Path)/use Files",
            //?} else {
            /*"Settings/store(Path)/bufferedwriter",
            *///?}
            """
                    // Paper start - allow skipping server.properties comments
                    java.io.OutputStream outputstream = Files.newOutputStream(path);
                    java.io.BufferedOutputStream bufferedOutputStream =  !skipComments ? new java.io.BufferedOutputStream(outputstream) : new java.io.BufferedOutputStream(outputstream) {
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
                    BufferedWriter bufferedwriter = new BufferedWriter(new java.io.OutputStreamWriter(bufferedOutputStream, java.nio.charset.StandardCharsets.UTF_8.newEncoder()));
                    // Paper end - allow skipping server.properties comments
        """);
    }
}
