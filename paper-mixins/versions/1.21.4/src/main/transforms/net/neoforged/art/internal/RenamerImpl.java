package io.papermc.paper.transforms.net.neoforged.art.internal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RenamerImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RenamerImpl", "after RenamerImpl/use Renamer", """
        public class RenamerImpl implements Renamer { // Paper - public
        """);
        source.insert("after RenamerImpl/run(File, File)/input", """
                // Paper start - Add remappingSelf
                this.run(input, output, false);
            }
            public void run(File input, File output, boolean remappingSelf) {
                // Paper end
        """);
        source.replace("RenamerImpl/run(File, File)/call getSize", """
                            data = entryInput.readAllBytes(); // Paper - Use readAllBytes
        """);
        source.replace("RenamerImpl/run(File, File)/call endsWith", """
                        if (name.endsWith(".class") && !name.contains("META-INF/")) // Paper - Skip META-INF entries
        """);
        source.replace("RenamerImpl/run(File, File)/t", """
                    // Paper start - I'm pretty sure the duplicates are because the input is already on the classpath
                    List<Entry> finalNewEntries = newEntries;
                    transformers.forEach(t -> finalNewEntries.addAll(t.getExtras()));
        """);
        source.insert("before RenamerImpl/run(File, File)/dupes", """
                    if (remappingSelf) {
                        // deduplicate
                        List<Entry> n = new ArrayList<>();
                        for (final Entry e : newEntries) {
                            if (seen.add(e.getName())) {
                                n.add(e);
                            }
                        }
                        newEntries = n;
                    } else {
        """);
        source.insert("after RenamerImpl/run(File, File)/new IllegalStateException", """
                    }
                    // Paper end
        """);
    }
}
