import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import java.io.FileWriter;  
import com.google.gson.GsonBuilder;

import java.nio.file.*;

public class Main {
    private static class Params {
        String mainFolder = "MyProject";
        String[] dependencies = new String[0];
    }
    
    public static void copyFolder(File source, File dir) {
        File[] dirs = source.listFiles();
        for (File f : dirs) {
            String name = f.getName();
            File copy = new File(dir, name);
            if (f.isDirectory()) {
                copy.mkdir();
                copyFolder(f, copy);
            } else {
                try {
                    Files.copy(f.toPath(), copy.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    System.out.println("something went wrong copying a file");
                    e.printStackTrace();
                }
            }
        }
    }
    public static void main(String[] args) {
        try {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            File jarFile = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File baseDir = jarFile.getParentFile();
            
            File settings = new File(baseDir, "settings.json");

            if (settings.createNewFile()) {
                FileWriter writer = new FileWriter("settings.json");
                
                Params p = new Params();
                writer.write(gson.toJson(p));
                writer.close();
                System.out.println("created settings file, edit that to your liking then run again, press enter to continue");
                while (System.in.read() != '\n') {}

                return;
            }
            String data = "";
            Scanner sreader = new Scanner(settings);
            while (sreader.hasNextLine()) {
                data += sreader.nextLine();
            }
            sreader.close();
            Params p = gson.fromJson(data, Params.class);

            File newFolder = new File(baseDir, p.mainFolder);

            if (!newFolder.mkdir()) {
                System.out.println("folder alrealdy exists");
                while (System.in.read() != '\n') {}
                return;
            }
            copyFolder(new File(baseDir, "resources"), newFolder);
            File build = new File(newFolder, "build.gradle");
            String bf = "";
            Scanner bReader = new Scanner(build);
            while (bReader.hasNextLine()) {
                bf += bReader.nextLine() + "\n";
            }
            bReader.close();
            String nB = "dependencies {\n";
            for (String s : p.dependencies) {
                nB += "    " + s + "\n";
            }
            nB += "}";
            bf = bf.replace("\r\n", "\n");

            Pattern pa = Pattern.compile("dependencies\\s*\\{\\s*\\}");
            Matcher m = pa.matcher(bf);

            bf = m.replaceAll(nB);

            Files.writeString(build.toPath(), bf, StandardOpenOption.TRUNCATE_EXISTING);

            File set = new File(newFolder, "setting.gradle");
            Files.writeString(set.toPath(), "rootProject.name = '" + p.mainFolder + "'", StandardOpenOption.TRUNCATE_EXISTING);

        } catch (URISyntaxException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
