package pharmacy;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Very small file database. Every table is a tab-separated text file inside the data folder.
 * Tabs, new lines and backslashes inside values are escaped so any text can be stored safely.
 * Files are written to a temporary file first and then moved, so a crash cannot corrupt data.
 */
final class FileDb {

    private final Path dir;

    FileDb(Path dir) {
        this.dir = dir;
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create data folder " + dir.toAbsolutePath(), e);
        }
    }

    Path folder() { return dir; }

    boolean exists(String file) { return Files.exists(dir.resolve(file)); }

    List<String[]> read(String file) {
        List<String[]> rows = new ArrayList<>();
        Path p = dir.resolve(file);
        if (!Files.exists(p)) return rows;
        try (BufferedReader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] parts = line.split("\t", -1);
                for (int i = 0; i < parts.length; i++) parts[i] = unescape(parts[i]);
                rows.add(parts);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + p, e);
        }
        return rows;
    }

    void write(String file, List<String[]> rows) {
        Path target = dir.resolve(file);
        Path tmp = dir.resolve(file + ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            for (String[] row : rows) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) sb.append('\t');
                    sb.append(escape(row[i]));
                }
                w.write(sb.toString());
                w.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + tmp, e);
        }
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicFailed) {
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot save " + target, e);
            }
        }
    }

    static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
    }

    static String unescape(String s) {
        if (s.indexOf('\\') < 0) return s;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                switch (n) {
                    case 't' -> sb.append('\t');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    default -> sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
