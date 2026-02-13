import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * Downloader class is responsible for finding and running the compatible binary path
 * according to the user's OS. If the Yt-Dlp library is not up to date, updates it. It is called from UI.
 * It handles the connection between the yt-dlp library and the app.
 * Author: Delfin Eryılmaz
 * Date:
 */
public class Downloader {
    private String workingDir;
    private Path binaryPath;
    private String outputFilePath;

    public Downloader(String outputFilePath) throws Exception {
        this.outputFilePath = outputFilePath;
        resolveBinaryPath();
        updateBinary(binaryPath);
    }

    /**
     * Resolving the binary path of the yt-dlp library according to 
     * the operating system the computer has.
     */
    public void resolveBinaryPath() throws Exception{
        workingDir = System.getProperty("user.dir");
        String osName = System.getProperty("os.name").toLowerCase();
        if (osName.contains("win")) {
            binaryPath = Paths.get(workingDir, "lib", "windows", "yt-dlp.exe");
        } else if (osName.contains("mac")) {
            binaryPath = Paths.get(workingDir, "lib", "mac", "yt-dlp_macos");
        } else {
            System.err.println("Unsupported OS");
            throw new Exception("Unsupported OS.");
        }
    }

    /**
     * Updates the yt-dlp library if it is not up-to-date.
     * @param binaryPath
     */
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
                    if (line.contains("Failed to decrypt with DPAPI") || line.contains("Could not copy Chrome cookie")) {
                        throw new IOException("BROWSER_SECURITY_LOCK");
                    }
                    System.out.println("[Update] " + line);
                }
            }
            p.waitFor();
        } catch (Exception e) {
            System.err.println("Auto-update failed: " + e.getMessage());
        }
    }

    /**
     * Download logic for both MP3 and MP4.
     */
    public void download(String url, DownloadManager.Type type,  Consumer<String> logger) throws IOException, InterruptedException{
        String outputPath;
        List<String> command = new ArrayList<>();
        Path cookiesPath = Paths.get(workingDir, "lib", "www.youtube.com_cookies.txt");
        command.add(binaryPath.toAbsolutePath().toString());
        command.add("--cookies");
        command.add(cookiesPath.toAbsolutePath().toString());

        // --- ADD THESE COMPATIBILITY FLAGS ---
        // This tells YouTube to use the "Web" client which is easier for yt-dlp to solve
        command.add("--extractor-args");
        command.add("youtube:player_client=web");
        
        if (type == DownloadManager.Type.MP3) {
            outputPath = outputFilePath + File.separator + "MediaGrab" + File.separator + "MP3s" + File.separator + "%(title)s.%(ext)s";
            // Use -f "ba" to find the best audio before extracting
            command.addAll(Arrays.asList("-f", "ba/b", "-x", "--audio-format", "mp3", "--audio-quality", "0", "-o", outputPath, url));
        } else {
            outputPath = outputFilePath + File.separator + "MediaGrab" + File.separator + "MP4s" + File.separator + "%(title)s.%(ext)s";
            // Use a very compatible format selector
            command.addAll(Arrays.asList("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best", "-o", outputPath, url));
        }

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // With the help of Consumer interface, executing the method 
                logger.accept(line);
            }
        }
        p.waitFor();
    }

    // Getters and Setters
    public String getWorkingDir() {
        return workingDir;
    }

    public void setWorkingDir(String workingDir) {
        this.workingDir = workingDir;
    }

    public Path getBinaryPath() {
        return binaryPath;
    }

    public void setBinaryPath(Path binaryPath) {
        this.binaryPath = binaryPath;
    }

    public String getOutputFilePath() {
        return outputFilePath;
    }

    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }
}
