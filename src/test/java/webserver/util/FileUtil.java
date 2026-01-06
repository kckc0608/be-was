package webserver.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class FileUtil {

    private static final String STATIC_RESOURCE_PATH = "src/main/resources/static";

    public static String getStaticFileContent(String filePath) {
        File file = new File(STATIC_RESOURCE_PATH + filePath);
        try (FileInputStream fis = new FileInputStream(file)) {
            return new String(fis.readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
