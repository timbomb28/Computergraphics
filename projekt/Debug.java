package projekt;

import java.io.File;
import java.io.InputStream;

public class Debug {
    public static void main(String[] args) {
        System.out.println("user.dir = " + System.getProperty("user.dir"));

        File f1 = new File("res/objects/SpaceshipCG.obj");
        System.out.println("res/objects exists: " + f1.exists() + " -> " + f1.getAbsolutePath());

        File f2 = new File("src/res/objects/SpaceshipCG.obj");
        System.out.println("src/res/objects exists: " + f2.exists() + " -> " + f2.getAbsolutePath());

        File fAbs = new File("/Users/timkargl/Desktop/Computergrafik/sectestCG/CG Kopie/src/res/objects/SpaceshipCG.obj");
        System.out.println("absolute exists: " + fAbs.exists() + " -> " + fAbs.getAbsolutePath());

        InputStream is = Debug.class.getResourceAsStream("/objects/SpaceshipCG.obj");
        System.out.println("getResourceAsStream(\"/objects/SpaceshipCG.obj\") != null: " + (is != null));
    }
}
