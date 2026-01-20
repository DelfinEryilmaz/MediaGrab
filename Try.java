import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

public class Try {
    public static void main(String[] args) {
        ProcessBuilder pb = new ProcessBuilder();
        System.out.println(System.getProperty("os.name"));
        //pb.directory(new File(System.getProperty("./Desktop/MP3")));
        String youtubeURL = "https://www.youtube.com/watch?v=a01QQZyl-_I";
        // Adding these to close them at the finally block
        Process p = null;
        BufferedReader reader = null;

        if (System.getProperty("os.name").contains("Mac OS")) {
            System.out.println("True");

            try {
                pb.directory(new File("./lib/mac"));
                pb.command("bash", "-c", "./yt-dlp_macos -x --audio-format mp3 --audio-quality 0 -o \"$HOME/Downloads/MP3s/%(title)s.%(ext)s\" \"" + youtubeURL + "\"");
                p = pb.start();

                // Reading the input stream coming ftom the yt-dlp
                reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line;

                while ((line = reader.readLine()) != null) {
                System.out.println(line);
                }
            } catch (Exception e) {
                System.err.println(e);
            } finally {
                try {
                    if (reader != null) reader.close();
                } catch (IOException ignored) {}

                if (p != null) {
                    p.destroy(); // make sure the process is terminated
                }
            }
        }
    }
}
