package AMC_Customer.util;

import java.io.File;

public final class Paths {
    private Paths() {}

    private static String baseDir; 

   
    public static void setBaseDir(String absPath) {
        baseDir = absPath;
    }

    
    public static String defaultProjectData() {
        return new File(System.getProperty("user.dir")).getAbsolutePath();
    }

    
    public static File file(String name) {
        if (baseDir == null || baseDir.isEmpty()) {
            // fallback for safety
            baseDir = defaultProjectData();
        }
        return new File(baseDir, name);
    }
}
