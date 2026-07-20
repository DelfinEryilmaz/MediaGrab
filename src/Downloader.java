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
        command.add(binaryPath.toAbsolutePath().toString());

        /*
         * ---------------------------------------------------------------------------
         * NOTE ON "Sign in to confirm you're not a bot" / YouTube bot detection
         * ---------------------------------------------------------------------------
         * YouTube increasingly requires a "PO Token" (Proof-of-Origin Token) before it
         * will serve video/audio streams to an automated client like yt-dlp. There is
         * an open-source add-on for this (e.g. "bgutil-ytdlp-pot-provider" on GitHub),
         * which runs a small local Node.js/Docker service that solves YouTube's JS
         * challenge and feeds the resulting token to yt-dlp through its plugin system.
         *
         * We are deliberately NOT bundling that here, for a few reasons:
         *   1) It requires a whole separate Node.js/Docker runtime alongside this
         *      Java Swing app, which is a big increase in moving parts/maintenance
         *      for what is meant to be a lightweight desktop tool.
         *   2) It is a constantly shifting target -- YouTube changes the challenge
         *      regularly, and even that project's own maintainers note that passing
         *      a token no longer bypasses the check in a majority of cases anymore.
         *   3) Bundling a bot-detection-defeat tool with the app raises the same
         *      "what exactly is shipped in lib/" concerns already flagged for the
         *      cookies file below -- it should be an opt-in thing a technical user
         *      sets up themselves, not silently baked into the app.
         *
         * Instead, the cheaper/lower-risk mitigations below (real cookies, request
         * pacing, and a documented fallback client) cover most everyday
         * "bot detected" failures without adding new infrastructure.
         * ---------------------------------------------------------------------------
         */

        // --- COOKIES: made optional instead of hardcoded/required ---
        // Previously this pointed at a specific cookies file that was also being
        // committed into the git repo -- that is a serious privacy/security issue
        // (a YouTube session cookie is effectively a login credential) and it also
        // meant the app broke for anyone who didn't have that exact file.
        // We now only pass --cookies if a cookies file actually exists locally,
        // and we log clearly when it's missing so the user understands *why*
        // downloads might be getting bot-blocked (logged-out requests are far more
        // likely to trigger "Sign in to confirm you're not a bot").
        // IMPORTANT: this file must never be committed to version control -- add it
        // to .gitignore, and if one was committed previously, rotate/expire that
        // browser session and purge the file from git history (deleting it going
        // forward is not enough; it remains readable in old commits).
        Path cookiesPath = Paths.get(workingDir, "lib", "www.youtube.com_cookies.txt");
        if (cookiesPath.toFile().exists()) {
            command.add("--cookies");
            command.add(cookiesPath.toAbsolutePath().toString());
        } else {
            logger.accept("[MediaGrab] No cookies file found -- downloading logged-out. "
                    + "If YouTube reports bot detection, export a fresh cookies.txt "
                    + "from a browser that is currently logged into YouTube and place "
                    + "it at: " + cookiesPath);
        }

        // --- CLIENT SELECTION ---
        // UPDATE: switched from "web" to "android". The "web" client was getting
        // hit with YouTube's newer bot-check behavior, where it only returns
        // thumbnail/storyboard "image" formats instead of real audio/video
        // streams (visible in logs as "WARNING: Only images are available for
        // download" followed by "Requested format is not available"). The
        // "android" client currently sidesteps that particular check for most
        // public videos, since it doesn't go through the same web JS/PO-token
        // flow. If this stops working in the future (YouTube changes these
        // checks often), other values worth trying here are "tv" or "ios" --
        // check the yt-dlp GitHub issues for "Only images are available" to see
        // what the current recommended client is at that time.
        command.add("--extractor-args");
        command.add("youtube:player_client=android");

        // --- REQUEST PACING ---
        // Rapid-fire / concurrent requests from the same IP are one of the more
        // reliable ways to get flagged as a bot, independent of PO tokens or
        // cookies. A small sleep between requests is a cheap way to look less
        // like a scraper. This doesn't fix the underlying detection mechanism,
        // but it reduces how often it gets triggered in the first place.
        command.add("--sleep-interval");
        command.add("2");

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

        // --- EXIT CODE CHECK ---
        // Previously the exit code was discarded, so a failed yt-dlp run (bad URL,
        // bot detection, network error, etc.) looked identical to a successful one
        // from the caller's point of view -- DownloadManager's done() always marked
        // the task with a checkmark regardless. We now surface failures as an
        // exception so the caller can distinguish success from failure and update
        // the UI accordingly instead of silently lying to the user.
        int exitCode = p.waitFor();
        if (exitCode != 0) {
            throw new IOException("yt-dlp exited with code " + exitCode
                    + " -- see the log above for details (this is often bot detection, "
                    + "an invalid/unsupported URL, or a network issue).");
        }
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