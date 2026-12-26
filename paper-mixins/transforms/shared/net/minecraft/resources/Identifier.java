package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Identifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Identifier/use Comparable", """
        public final class Identifier implements Comparable<Identifier>, ca.spottedleaf.moonrise.patches.typed_instance.InternIdentifier { // Paper - optimise TypedInstance
        """);
        source.insert("before Identifier/namespace", "    public static final String PAPER_NAMESPACE = \"paper\"; // Paper\n");
        if (source.version().equals("26.3")) {
            source.insert("before Identifier/<init>(String, String)", """
                // Paper start - optimise TypedInstance
                private static final com.google.common.collect.Interner<Identifier> IDENTIFIER_INTERNER = com.google.common.collect.Interners.newWeakInterner();
                private static final com.google.common.collect.Interner<String> STRING_INTERNER = com.google.common.collect.Interners.newWeakInterner();

                @Override
                public final Identifier moonrise$intern() {
                    final String namespace = STRING_INTERNER.intern(this.namespace);
                    final String path = STRING_INTERNER.intern(this.path);

                    return IDENTIFIER_INTERNER.intern(new Identifier(namespace, path));
                }
                // Paper end - optimise TypedInstance

            """);
        } else {
            source.insert("before Identifier/streamCodec(int)", """
                // Paper start - optimise TypedInstance
                private static final com.google.common.collect.Interner<Identifier> IDENTIFIER_INTERNER = com.google.common.collect.Interners.newWeakInterner();
                private static final com.google.common.collect.Interner<String> STRING_INTERNER = com.google.common.collect.Interners.newWeakInterner();

                @Override
                public final Identifier moonrise$intern() {
                    final String namespace = STRING_INTERNER.intern(this.namespace);
                    final String path = STRING_INTERNER.intern(this.path);

                    return IDENTIFIER_INTERNER.intern(new Identifier(namespace, path));
                }
                // Paper end - optimise TypedInstance

            """);
        }
        source.insert("before Identifier/<init>(String, String)/access namespace", """
                // Paper start - Validate Identifier
                // Check for the max network string length (capped at Short.MAX_VALUE) as well as the max bytes of a StringTag (length written as an unsigned short)
                final int length = namespace.length() + path.length() + 1;
                if (length > Short.MAX_VALUE || io.netty.buffer.ByteBufUtil.utf8MaxBytes(length) > 2 * Short.MAX_VALUE + 1) {
                    throw new IdentifierException("Identifier too long: " + length);
                }
                // Paper end - Validate Identifier
        """);
        source.replace("Identifier/assertValidNamespace(String, String)/plus", """
                    throw new IdentifierException("Non [a-z0-9_.-] character in namespace of identifier: " + org.apache.commons.lang3.StringUtils.normalizeSpace(namespace) + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(path)); // Paper - Sanitize Identifier error logging
        """);
        source.replace("Identifier/assertValidPath(String, String)/plus", """
                    throw new IdentifierException("Non [a-z0-9/._-] character in path of location: " + namespace + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(path)); // Paper - Sanitize Identifier error logging
        """);
    }
}
