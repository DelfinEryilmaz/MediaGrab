import java.awt.Component;
import java.awt.Container;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.prefs.Preferences;
import javax.swing.*;

/**
 * DownloadManager class is the class handles the processes and download tasks while
 * using the Downloader class, managing the processes.
 * Author: Delfin Eryılmaz
 * Date:
 */
public class DownloadManager {
    public enum Type { MP3, MP4 }
    
    // Core based, fixed thread pool
    private static final int coreCount = Runtime.getRuntime().availableProcessors();
    private static final ExecutorService service = Executors.newFixedThreadPool(coreCount);

    /*
     * IMPORTANT FIX: the ExecutorService above does NOT actually limit how many
     * yt-dlp/ffmpeg downloads run at the same time, even though that was the
     * original intent ("core based, fixed thread pool"). Here's why:
     * SwingWorker.execute() doesn't block -- it just hands the real work off to
     * Swing's OWN internal worker thread pool (which defaults to 10 threads) and
     * returns almost immediately. So submitting `() -> worker.execute()` into our
     * pool completes in a few microseconds regardless of how long the download
     * actually takes -- our pool never stays "busy" during the real work, so it
     * was never actually throttling anything.
     *
     * A Semaphore sized to the CPU core count, acquired/released around the
     * actual download call (see submitTask below), gives us the real bounded
     * concurrency the original code was trying to achieve -- e.g. avoiding 20
     * simultaneous yt-dlp/ffmpeg processes hammering YouTube at once, which is
     * also one more thing that can look like bot-like traffic.
     */
    private static final Semaphore concurrencyLimiter = new Semaphore(coreCount);

    private final Downloader downloader; 

    // Get user specific preferences
    private final Preferences prefs = Preferences.userNodeForPackage(MediaGrabGUI.class);
    private String outputFilePath;

    /**
     * DownloadManager 
     * @param downloader
     */
    public DownloadManager() throws Exception{
        loadOutputFilePath();
        this.downloader = new Downloader(outputFilePath);
    }

    /**
     * To achieve easier communication SwingWorker class is used, but also prevent to 
     * @param url
     * @param type
     * @param outputLog
     */
    public void submitTask(String url, Type type, JTextArea outputLog, JPanel barContainer, JPanel parentContainer) {

        // Getting the elements in the container
        JLabel titleLabel = (JLabel) findComponent(barContainer, "titleLabel");
        JProgressBar progressBar = (JProgressBar) findComponent(barContainer, "progressBar");

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            // Tracks whether the download actually succeeded, so done() can show
            // an honest status instead of always marking a checkmark. 
            private volatile boolean succeeded = false;

            @Override
            protected Void doInBackground() throws Exception {
                /** 
                 * Publish -> built in method to take date from background and send to UI
                 * It uses Event Dispatch Thread and EDT calls to process method. So actually
                 * it is thread safe process of Publish -> Process -> UI
                 */
                publish("Queuing: " + url);

                // --- REAL CONCURRENCY LIMIT ---
                // Block here (not on the EDT -- doInBackground already runs off the
                // EDT via Swing's own worker pool) until a "slot" is free, so we
                // never have more than `coreCount` yt-dlp/ffmpeg processes running
                // at the same time. See the field comment above for why the old
                // ExecutorService wrapping didn't actually achieve this.
                concurrencyLimiter.acquire();
                try {
                    // Execute downloader commands
                    try {
                        // Pass the publish method to update UI (passing without calling it)
                        downloader.download(url, type, this::publish);
                        succeeded = true;
                    } catch (Exception e) {
                        // Surface the failure into the visible log instead of only
                        // printing to stderr, so the user actually sees why a
                        // download failed (bot detection, bad URL, network error...).
                        publish("ERROR: " + e.getMessage());
                        System.err.println(e.getMessage());
                    }
                } finally {
                    // Always release the permit, even if download() threw, so a
                    // failed task doesn't permanently eat one of our concurrency slots.
                    concurrencyLimiter.release();
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String line : chunks) {
                    outputLog.append(line + "\n");

                    // Setting the name for the progress bar according to what it downloads
                    if (line.contains("[download] Destination:") && titleLabel != null) {
                        String fileName = line.substring(line.lastIndexOf(File.separator) + 1);
                        titleLabel.setText(fileName);
                    }

                    if (line.contains("[download]") && line.contains("%")) {
                        try {

                            // Extract the line to get the first half which contains the progress information
                            // The structure ->   32.23% so to convert double we should acquire the last blank space before the % 
                            String percentStr = line.split("%")[0];
                            percentStr = percentStr.substring(percentStr.lastIndexOf(" ") + 1);
                            
                            double percent = Double.parseDouble(percentStr);
                            progressBar.setValue((int) percent);
                        } catch (Exception e) {
                            // Skip if the line format is weird (like at the very start)
                        }
                    }
                }
            }

            @Override
            protected void done() {
                // Marking the label as finished -- now honest about success vs.
                // failure (previously this always showed a checkmark, even when
                // downloader.download() had thrown an exception).
                if (titleLabel != null) {
                    String prefix = succeeded ? "✓ " : "✗ ";
                    titleLabel.setText(prefix + titleLabel.getText());
                }

                // Setting a timer to delete the progress bar after ten seconds to prevent accumilation
                new Timer(10000, e -> {
                    parentContainer.remove(barContainer);
                    parentContainer.revalidate();
                    parentContainer.repaint();
                }).start();

                outputLog.append("--- Task Finished ---\n");
            }
        };

        /* Instead of SwingWorker's internal poll, giving them to the fixed thread pool to prevent context switch.
        forcing them to use the pool provided.*/  
        service.submit(() -> {
            try {
                worker.execute(); 
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Saves the preferences of the output file path.
     * @param outputFilePath
     */
    public void savePreferences(String outputFilePath) {
        this.outputFilePath = outputFilePath;
        downloader.setOutputFilePath(outputFilePath);

        prefs.put("download_file_path", outputFilePath);
        try {
            // Forces the OS to save the data right now
            prefs.flush(); 
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads existing preference for the output file.
     * @return the absolute path of the output file.
     */
    private void loadOutputFilePath() {
        try {
            // If there is no key like this, it will return the Downloads as the deafult destination file.
            this.outputFilePath = prefs.get("download_file_path", System.getProperty("user.home") + "/Downloads");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * Helper method to find components in a container.
     * @param container
     * @param name
     * @return the component found.
     */
    private Component findComponent(Container container, String name) {
        for (Component c : container.getComponents()) {
            if (name.equals(c.getName())) return c;
        }
        return null;
    }
}