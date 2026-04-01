package net.vadosedart.minecraft;

import net.vadosedart.launcher.LauncherConfig;
import java.io.*;
import java.util.*;

public class JavaManager {
    public static class JavaInstall {
        public final String path, version;
        public final int major;
        public JavaInstall(String path, String version, int major) {
            this.path = path; this.version = version; this.major = major;
        }
        @Override public String toString() { return "Java " + major + " (" + version + ") — " + path; }
    }

    public static List<JavaInstall> detectJavaInstalls() {
        List<JavaInstall> installs = new ArrayList<>();
        String os = System.getProperty("os.name").toLowerCase();
        String exe = os.contains("win") ? "\\bin\\java.exe" : "/bin/java";

        // Current JVM
        JavaInstall cur = probe(System.getProperty("java.home") + exe);
        if (cur != null) installs.add(cur);

        List<String> searchPaths = new ArrayList<>();
        if (os.contains("win")) {
            searchPaths.add("C:\\Program Files\\Java");
            searchPaths.add("C:\\Program Files\\Eclipse Adoptium");
            searchPaths.add("C:\\Program Files\\Microsoft");
            searchPaths.add("C:\\Program Files\\BellSoft");
            String local = System.getenv("LOCALAPPDATA");
            if (local != null) searchPaths.add(local + "\\Programs\\Eclipse Adoptium");
        } else if (os.contains("mac")) {
            searchPaths.add("/Library/Java/JavaVirtualMachines");
        } else {
            searchPaths.add("/usr/lib/jvm");
            searchPaths.add("/usr/java");
            searchPaths.add("/opt/java");
        }

        for (String base : searchPaths) {
            File dir = new File(base);
            if (!dir.exists()) continue;
            File[] children = dir.listFiles();
            if (children == null) continue;
            for (File child : children) {
                String jExe = child.getAbsolutePath() + exe;
                if (os.contains("mac")) jExe = child.getAbsolutePath() + "/Contents/Home/bin/java";
                JavaInstall ji = probe(jExe);
                if (ji != null && installs.stream().noneMatch(i -> i.path.equals(ji.path))) installs.add(ji);
            }
        }

        String javaHome = System.getenv("JAVA_HOME");
        if (javaHome != null && !javaHome.isEmpty()) {
            JavaInstall ji = probe(javaHome + exe);
            if (ji != null && installs.stream().noneMatch(i -> i.path.equals(ji.path))) installs.add(ji);
        }

        String custom = LauncherConfig.get().getJavaPath();
        if (custom != null && !custom.isEmpty()) {
            JavaInstall ji = probe(custom);
            if (ji != null && installs.stream().noneMatch(i -> i.path.equals(ji.path))) installs.add(ji);
        }

        installs.sort(Comparator.comparingInt((JavaInstall j) -> j.major).reversed());
        return installs;
    }

    private static JavaInstall probe(String javaExe) {
        if (!new File(javaExe).exists()) return null;
        try {
            Process p = new ProcessBuilder(javaExe, "-version").redirectErrorStream(true).start();
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
            p.waitFor();
            String out = sb.toString();
            int major = 8; String version = "unknown";
            if (out.contains("version")) {
                int s = out.indexOf('"'), e = out.indexOf('"', s + 1);
                if (s >= 0 && e > s) {
                    version = out.substring(s + 1, e);
                    String[] parts = version.split("[._]");
                    try {
                        int first = Integer.parseInt(parts[0]);
                        major = (first == 1 && parts.length > 1) ? Integer.parseInt(parts[1]) : first;
                    } catch (NumberFormatException ignored) {}
                }
            }
            return new JavaInstall(javaExe, version, major);
        } catch (Exception e) { return null; }
    }

    public static JavaInstall getBestForVersion(String mcVersion) {
        int needed = 8;
        if (mcVersion != null) {
            String[] parts = mcVersion.replace("1.", "").split("\\.");
            try {
                int minor = Integer.parseInt(parts[0]);
                if (minor >= 21) needed = 21;
                else if (minor >= 17) needed = 17;
                else needed = 8;
            } catch (Exception ignored) {}
        }
        List<JavaInstall> all = detectJavaInstalls();
        final int req = needed;
        return all.stream().filter(j -> j.major >= req).min(Comparator.comparingInt(j -> j.major))
                .orElse(all.isEmpty() ? null : all.get(0));
    }
}
