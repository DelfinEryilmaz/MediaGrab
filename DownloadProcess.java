import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DownloadProcess {
    /**
     * Type of the file which will be downloaded.
     */
    public enum Type {MP3, MP4}
    private static final int coreCount = Runtime.getRuntime().availableProcessors();
    private static final ExecutorService service = Executors.newFixedThreadPool(coreCount);

    public void submitTask(String url, Type type) {
        service.execute(new DownloadTask(url, type));
    }

    /**
     * Private DownloadTask class which is responsible for downloading MP3 and MP4 files. These
     * tasks will be assigned to the threads.
     */
    private class DownloadTask implements Runnable {
        public DownloadTask(String url, Type type) {

        }

        @Override
        public void run() {

        }
    }
}
