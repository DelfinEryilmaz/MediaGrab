import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DownloadProcess {
    private static final int coreCount = Runtime.getRuntime().availableProcessors();
    private static final ExecutorService service = Executors.newFixedThreadPool(coreCount);

    

    /**
     * Private DownloadTask class which is responsible for downloading MP3 and MP4 files. These
     * tasks will be assigned to the threads.
     */
    private class DownloadTask {
        /**
         * Type of the file which will be downloaded.
         */
        public enum Type {
            MP3,
            MP4
        }

        public DownloadTask(String url, Type type) {

        }
    }
}
