import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Try {
    public static void main(String[] args) {
        String youtubeURL = "https://www.youtube.com/watch?v=a01QQZyl-_I";
        String osName = System.getProperty("os.name").toLowerCase();
        
        // This gets exactly where you are running the command from
        String workingDir = System.getProperty("user.dir");
        Path binaryPath;

        if (osName.contains("win")) {
            binaryPath = Paths.get(workingDir, "lib", "windows", "yt-dlp.exe");
        } else if (osName.contains("mac")) {
            binaryPath = Paths.get(workingDir, "lib", "mac", "yt-dlp_macos");
        } else {
            System.err.println("Unsupported OS");
            return;
        }

        // --- THE FIX: Check if file exists before doing anything ---
        File ytFile = binaryPath.toFile();
        if (!ytFile.exists()) {
            System.err.println("CRITICAL ERROR: Binary not found at: " + ytFile.getAbsolutePath());
            System.err.println("Please ensure the file is named 'yt-dlp.exe' inside lib/windows/");
            return;
        }

        // Only update if the file exists
        updateBinary(binaryPath);

        // Run the download
        downloadMP3(binaryPath, youtubeURL);
    }

    private static void updateBinary(Path binaryPath) {
        System.out.println("Checking for yt-dlp updates...");
        try {
            // Using absolute path to be 100% sure
            ProcessBuilder pb = new ProcessBuilder(binaryPath.toAbsolutePath().toString(), "-U");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) {
                    System.out.println("[Update] " + line);
                }
            }
            p.waitFor();
        } catch (Exception e) {
            System.err.println("Auto-update failed: " + e.getMessage());
        }
    }

    private static void downloadMP3(Path binaryPath, String url) {
        try {
            String outputPath = System.getProperty("user.home") + File.separator + "Downloads" + File.separator + "MP3s" + File.separator + "%(title)s.%(ext)s";
            
            // Added extractor-args to fix the 403 Forbidden error
            ProcessBuilder pb = new ProcessBuilder(
                binaryPath.toAbsolutePath().toString(),
                "-x",
                "--audio-format", "mp3",
                "--audio-quality", "0",
                "--extractor-args", "youtube:player_client=default,-android_sdkless",
                "-o", outputPath,
                url
            );

            pb.redirectErrorStream(true);
            Process p = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }
            p.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}