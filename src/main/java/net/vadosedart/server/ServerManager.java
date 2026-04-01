package net.vadosedart.server;

import net.vadosedart.launcher.LauncherConfig;
import net.vadosedart.minecraft.VersionManager;
import okhttp3.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ServerManager {
    private static final String PAPER_API = "https://api.papermc.io/v2/projects/paper";
    public static final OkHttpClient HTTP = VersionManager.HTTP;

    public static class ServerInstance {
        public final String name, directory;
        public Process process;
        public ServerInstance(String name, String directory) { this.name = name; this.directory = directory; }
        public boolean isRunning() { return process != null && process.isAlive(); }
    }

    private static final Map<String, ServerInstance> servers = new LinkedHashMap<>();

    public static Path getServersDir() { return LauncherConfig.getGameDir().resolve("servers"); }

    public static List<ServerInstance> listServers() {
        List<ServerInstance> list = new ArrayList<>(servers.values());
        // Also scan disk
        try {
            Path dir = getServersDir();
            if (Files.exists(dir)) {
                Files.list(dir).filter(Files::isDirectory).forEach(p -> {
                    String n = p.getFileName().toString();
                    if (!servers.containsKey(n)) servers.put(n, new ServerInstance(n, p.toAbsolutePath().toString()));
                });
            }
        } catch (IOException ignored) {}
        return new ArrayList<>(servers.values());
    }

    public static void createServer(String name, String mcVersion,
                                     VersionManager.ProgressCallback progress) throws Exception {
        Path serverDir = getServersDir().resolve(name);
        Files.createDirectories(serverDir);

        // Download Paper
        progress.update("Fetching Paper builds for " + mcVersion + "...", 5);
        String buildsUrl = PAPER_API + "/versions/" + mcVersion + "/builds";
        Request req = new Request.Builder().url(buildsUrl).build();
        com.google.gson.JsonObject buildsJson;
        try (Response resp = HTTP.newCall(req).execute()) {
            if (!resp.isSuccessful()) throw new IOException("Paper API error: " + resp.code());
            buildsJson = com.google.gson.JsonParser.parseString(resp.body().string()).getAsJsonObject();
        }

        com.google.gson.JsonArray builds = buildsJson.getAsJsonArray("builds");
        com.google.gson.JsonObject latestBuild = builds.get(builds.size() - 1).getAsJsonObject();
        int buildNum = latestBuild.get("build").getAsInt();
        String jarName = latestBuild.getAsJsonObject("downloads").getAsJsonObject("application").get("name").getAsString();
        String downloadUrl = PAPER_API + "/versions/" + mcVersion + "/builds/" + buildNum + "/downloads/" + jarName;

        progress.update("Downloading Paper " + mcVersion + " build " + buildNum + "...", 10);
        Path serverJar = serverDir.resolve("server.jar");
        VersionManager.downloadFile(downloadUrl, serverJar, progress, 10, 80);

        // Write EULA
        progress.update("Writing eula.txt...", 85);
        Files.write(serverDir.resolve("eula.txt"), "eula=true\n".getBytes());

        // Write server.properties
        Files.write(serverDir.resolve("server.properties"),
                ("server-port=25565\nonline-mode=false\ndifficulty=easy\nmax-players=20\n").getBytes());

        progress.update("Server created!", 100);
        servers.put(name, new ServerInstance(name, serverDir.toAbsolutePath().toString()));
    }

    public static void startServer(ServerInstance instance, int ram,
                                    PrintStream consoleOut) throws IOException {
        if (instance.isRunning()) return;
        Path dir = Paths.get(instance.directory);
        List<String> cmd = Arrays.asList("java", "-Xmx" + ram + "M", "-Xms512M",
                "-XX:+UseG1GC", "-jar", "server.jar", "nogui");
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(dir.toFile());
        pb.redirectErrorStream(true);
        instance.process = pb.start();

        // Pipe output to consoleOut
        Thread t = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(instance.process.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) consoleOut.println(line);
            } catch (IOException ignored) {}
        });
        t.setDaemon(true);
        t.start();
    }

    public static void stopServer(ServerInstance instance) {
        if (!instance.isRunning()) return;
        try {
            OutputStream os = instance.process.getOutputStream();
            os.write("stop\n".getBytes());
            os.flush();
        } catch (IOException e) {
            instance.process.destroy();
        }
    }

    public static void sendCommand(ServerInstance instance, String command) {
        if (!instance.isRunning()) return;
        try {
            OutputStream os = instance.process.getOutputStream();
            os.write((command + "\n").getBytes());
            os.flush();
        } catch (IOException ignored) {}
    }
}
