package net.vadosedart.launcher;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class LauncherConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = Paths.get(System.getProperty("user.home"), ".vadosedart");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");

    private String username = "Player";
    private int ram = 2048;
    private String javaPath = "";
    private String lastVersion = "";
    private List<String> selfhostedServers = new ArrayList<>();

    private static LauncherConfig INSTANCE;
    public static LauncherConfig get() { if (INSTANCE == null) INSTANCE = load(); return INSTANCE; }

    public static LauncherConfig load() {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (Files.exists(CONFIG_FILE)) {
                String json = new String(Files.readAllBytes(CONFIG_FILE));
                LauncherConfig cfg = GSON.fromJson(json, LauncherConfig.class);
                if (cfg.selfhostedServers == null) cfg.selfhostedServers = new ArrayList<>();
                return cfg;
            }
        } catch (IOException e) { e.printStackTrace(); }
        return new LauncherConfig();
    }

    public void save() {
        try { Files.createDirectories(CONFIG_DIR); Files.write(CONFIG_FILE, GSON.toJson(this).getBytes()); }
        catch (IOException e) { e.printStackTrace(); }
    }

    public static Path getGameDir() { return CONFIG_DIR.resolve("minecraft"); }
    public static Path getModsDir(String version) {
        return getGameDir().resolve("versions").resolve(version).resolve("mods");
    }

    public String getUsername() { return username; }
    public void setUsername(String u) { this.username = u; }
    public int getRam() { return ram; }
    public void setRam(int r) { this.ram = r; }
    public String getJavaPath() { return javaPath; }
    public void setJavaPath(String j) { this.javaPath = j; }
    public String getLastVersion() { return lastVersion; }
    public void setLastVersion(String v) { this.lastVersion = v; }
    public List<String> getSelfhostedServers() { return selfhostedServers; }
    public void addServer(String s) { if (!selfhostedServers.contains(s)) selfhostedServers.add(s); }
    public void removeServer(String s) { selfhostedServers.remove(s); }
}
