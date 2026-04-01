package net.vadosedart.minecraft;

import com.google.gson.*;
import net.vadosedart.launcher.LauncherConfig;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class GameLauncher {

    public static Process launch(String versionId, String username) throws Exception {
        LauncherConfig cfg = LauncherConfig.get();
        Path gameDir = LauncherConfig.getGameDir();
        Path versionDir = gameDir.resolve("versions").resolve(versionId);
        Path clientJar = versionDir.resolve(versionId + ".jar");

        if (!Files.exists(clientJar)) throw new IOException("Version not installed: " + versionId);

        JsonObject versionJson = VersionManager.loadVersionJson(versionId);

        // Build classpath
        List<String> classpath = new ArrayList<>();
        if (versionJson.has("libraries")) {
            for (JsonElement libEl : versionJson.getAsJsonArray("libraries")) {
                JsonObject lib = libEl.getAsJsonObject();
                if (!lib.has("downloads")) continue;
                JsonObject downloads = lib.getAsJsonObject("downloads");
                if (downloads.has("artifact")) {
                    String path = downloads.getAsJsonObject("artifact").get("path").getAsString();
                    Path libPath = gameDir.resolve("libraries").resolve(path.replace("/", File.separator));
                    if (Files.exists(libPath)) classpath.add(libPath.toAbsolutePath().toString());
                }
            }
        }
        classpath.add(clientJar.toAbsolutePath().toString());

        // Also add mods directory jars
        Path modsDir = LauncherConfig.getModsDir(versionId);
        if (Files.exists(modsDir)) {
            File[] mods = modsDir.toFile().listFiles((d, n) -> n.endsWith(".jar"));
            if (mods != null) for (File m : mods) classpath.add(m.getAbsolutePath());
        }

        String mainClass = versionJson.has("mainClass") ? versionJson.get("mainClass").getAsString() : "net.minecraft.client.main.Main";
        String sep = System.getProperty("path.separator");

        // Find best Java
        JavaManager.JavaInstall javaInstall = JavaManager.getBestForVersion(versionId);
        String javaExe = javaInstall != null ? javaInstall.path : "java";

        List<String> cmd = new ArrayList<>();
        cmd.add(javaExe);
        cmd.add("-Xmx" + cfg.getRam() + "M");
        cmd.add("-Xms512M");
        cmd.add("-XX:+UseG1GC");
        cmd.add("-XX:+ParallelRefProcEnabled");
        cmd.add("-XX:MaxGCPauseMillis=200");
        cmd.add("-Djava.library.path=" + versionDir.resolve("natives").toAbsolutePath());
        cmd.add("-cp");
        cmd.add(String.join(sep, classpath));
        cmd.add(mainClass);

        // Minecraft launch arguments
        Map<String, String> tokens = new HashMap<>();
        tokens.put("auth_player_name", username);
        tokens.put("version_name", versionId);
        tokens.put("game_directory", gameDir.toAbsolutePath().toString());
        tokens.put("assets_root", gameDir.resolve("assets").toAbsolutePath().toString());
        tokens.put("auth_uuid", UUID.nameUUIDFromBytes(username.getBytes()).toString().replace("-", ""));
        tokens.put("auth_access_token", "0");
        tokens.put("user_type", "legacy");
        tokens.put("version_type", "release");

        if (versionJson.has("assetIndex")) {
            tokens.put("assets_index_name", versionJson.getAsJsonObject("assetIndex").get("id").getAsString());
        }

        if (versionJson.has("arguments")) {
            JsonObject arguments = versionJson.getAsJsonObject("arguments");
            if (arguments.has("game")) {
                for (JsonElement el : arguments.getAsJsonArray("game")) {
                    if (el.isJsonPrimitive()) {
                        String arg = el.getAsString();
                        for (Map.Entry<String, String> entry : tokens.entrySet()) {
                            arg = arg.replace("${" + entry.getKey() + "}", entry.getValue());
                        }
                        cmd.add(arg);
                    }
                }
            }
        } else if (versionJson.has("minecraftArguments")) {
            // Old format
            String[] parts = versionJson.get("minecraftArguments").getAsString().split(" ");
            for (String part : parts) {
                String arg = part;
                for (Map.Entry<String, String> entry : tokens.entrySet()) {
                    arg = arg.replace("${" + entry.getKey() + "}", entry.getValue());
                }
                cmd.add(arg);
            }
        }

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(gameDir.toFile());
        pb.redirectErrorStream(true);
        return pb.start();
    }
}
