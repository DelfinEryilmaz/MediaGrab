import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.*;

public class DownloadManager {
    public enum Type { MP3, MP4 }
    
    // Your core-based thread pool
    private static final int coreCount = Runtime.getRuntime().availableProcessors();
    private static final ExecutorService service = Executors.newFixedThreadPool(coreCount);
    private final Downloader downloader; // The class containing the yt-dlp logic

    /**
     * DownloadManager 
     * @param downloader
     */
    public DownloadManager(Downloader downloader) {
        this.downloader = downloader;
    }

    /**
     * To achieve easier communication SwingWorker class is used, but also prevent to 
     * @param url
     * @param type
     * @param outputLog
     */
    public void submitTask(String url, Type type, JTextArea outputLog) {

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                /** 
                 * Publish -> built in method to take date from background and send to UI
                 * It uses Event Dispatch Thread and EDT calls to process method. So actually
                 * it is thread safe process of Publish -> Process -> UI
                 */
                publish("Queuing: " + url);
                
                // Execute downloader commands
                try {
                    // Pass the publish method to update UI (passing without calling it)
                    downloader.download(url, type, this::publish);
                } catch (Exception e) {
                    System.err.println(e.getCause());
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String line : chunks) {
                    outputLog.append(line + "\n");
                }
            }

            @Override
            protected void done() {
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
}