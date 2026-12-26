import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import paperclip.libs.io.sigpipe.jbsdiff.Diff;

final class PaperclipBuilder {
    public static void main(final String[] args) throws Exception {
        final byte[] original = Files.readAllBytes(Path.of(args[1]));
        final byte[] server = Files.readAllBytes(Path.of(args[2]));
        final MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        final Properties patch = new Properties();
        patch.setProperty("version", args[4]);
        patch.setProperty("sourceUrl", args[5]);
        patch.setProperty("originalHash", HexFormat.of().formatHex(sha256.digest(original)));
        patch.setProperty("patchedHash", HexFormat.of().formatHex(sha256.digest(server)));
        patch.setProperty("patch", "paper.bin");
        final ByteArrayOutputStream delta = new ByteArrayOutputStream();
        Diff.diff(original, server, delta);
        try (ZipFile clip = new ZipFile(args[0]);
             ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(Path.of(args[3])))) {
            for (final ZipEntry entry : clip.stream().toList()) {
                output.putNextEntry(new ZipEntry(entry.getName()));
                try (InputStream input = clip.getInputStream(entry)) {
                    input.transferTo(output);
                }
            }
            output.putNextEntry(new ZipEntry("patch.properties"));
            patch.store(output, null);
            output.putNextEntry(new ZipEntry("paper.bin"));
            delta.writeTo(output);
        }
    }
}
