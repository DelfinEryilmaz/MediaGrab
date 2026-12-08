import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Resolves where MediaGrab's files live, both when run from the source tree
 * and when installed by jpackage.
 *
 * Two locations matter:
 *  - The bundled lib directory (read-only once installed, e.g. under
 *    C:\Program Files\MediaGrab\app\lib). Holds the shipped yt-dlp and ffmpeg.
 *  - The per-user data directory (%APPDATA%\MediaGrab or
 *    ~/Library/Application Support/MediaGrab). Writable, so the yt-dlp copy
 *    that self-updates with "-U" and the optional cookies file live here.
 */
public final class AppPaths {
    public enum OS { WINDOWS, MAC }

    private AppPaths() {}

    public static OS os() {
        String name = System.getProperty("os.name").toLowerCase();
        if (name.contains("win")) return OS.WINDOWS;
        if (name.contains("mac")) return OS.MAC;
        throw new UnsupportedOperationException("Unsupported OS: " + name);
    }

    /**
     * Directory that contains "lib/". The app's classes are either in bin/
     * (dev) or in MediaGrab.jar inside jpackage's app/ folder; in both cases
     * lib/ sits next to that location. Falls back to the working directory.
     */
    public static Path appRoot() {
        try {
            Path codeSource = Paths.get(AppPaths.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            Path root = codeSource.getParent();
            if (root != null && Files.isDirectory(root.resolve("lib"))) {
                return root;
            }
        } catch (URISyntaxException | SecurityException | NullPointerException ignored) {
            // fall through to working directory
        }
        return Paths.get(System.getProperty("user.dir"));
    }

    /** Bundled, platform-specific binaries directory (yt-dlp, ffmpeg, ffprobe). */
    public static Path bundledBinDir() {
        return appRoot().resolve("lib").resolve(os() == OS.WINDOWS ? "windows" : "mac");
    }

    public static Path userDataDir() throws IOException {
        Path dir;
        if (os() == OS.WINDOWS) {
            String appData = System.getenv("APPDATA");
            dir = appData != null
                    ? Paths.get(appData, "MediaGrab")
                    : Paths.get(System.getProperty("user.home"), "AppData", "Roaming", "MediaGrab");
        } else {
            dir = Paths.get(System.getProperty("user.home"), "Library", "Application Support", "MediaGrab");
        }
        Files.createDirectories(dir);
        return dir;
    }

    private static String ytDlpName() {
        return os() == OS.WINDOWS ? "yt-dlp.exe" : "yt-dlp_macos";
    }

    /**
     * Returns a writable yt-dlp binary, seeding it from the bundled copy on
     * first run. The writable copy is never overwritten afterwards, because
     * "yt-dlp -U" keeps it newer than what shipped with the installer.
     */
    public static Path writableYtDlp() throws IOException {
        Path target = userDataDir().resolve(ytDlpName());
        if (!Files.exists(target)) {
            Path bundled = bundledBinDir().resolve(ytDlpName());
            if (!Files.exists(bundled)) {
                throw new IOException("Bundled yt-dlp not found at " + bundled);
            }
            Files.copy(bundled, target, StandardCopyOption.REPLACE_EXISTING);
        }
        File f = target.toFile();
        if (!f.canExecute()) {
            f.setExecutable(true, false);
        }
        return target;
    }

    /**
     * Optional YouTube cookies file. The user-data location is preferred;
     * the old lib/ location is still honored so existing dev setups keep working.
     */
    public static Path cookiesFile() throws IOException {
        Path preferred = userDataDir().resolve("cookies.txt");
        Path legacy = appRoot().resolve("lib").resolve("www.youtube.com_cookies.txt");
        if (!Files.exists(preferred) && Files.exists(legacy)) {
            return legacy;
        }
        return preferred;
    }
}
