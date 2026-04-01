package net.vadosedart.minecraft;

import com.google.gson.*;
import net.vadosedart.launcher.LauncherConfig;
import okhttp3.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class VersionManager {
    private static final String MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest_v2.json";
    public static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build();

    public static class MCVersion {
        public final String id, type, url;
        public MCVersion(String id, String type, String url) { this.id = id; this.type = type; this.url = url; }
        @Override public String toString() { return id + (type.equals("release") ? "" : " [" + type + "]"); }
    }

    public interface ProgressCallback { void update(String message, int percent); }

    public static List<MCVersion> fetchVersions() throws IOException {
        Request req = new Request.Builder().url(MANIFEST_URL).build();
        try (Response resp = HTTP.newCall(req).execute()) {
            if (!resp.isSuccessful()) throw new IOException("HTTP " + resp.code());
            JsonArray arr = JsonParser.parseString(resp.body().string())
                    .getAsJsonObject().getAsJsonArray("versions");
            List<MCVersion> list = new ArrayList<>();
            for (JsonElement el : arr) {
                JsonObject o = el.getAsJsonObject();
                list.add(new MCVersion(o.get("id").getAsString(), o.get("type").getAsString(), o.get("url").getAsString()));
            }
            return list;
        }
    }

    public static boolean isInstalled(String versionId) {
        return Files.exists(LauncherConfig.getGameDir().resolve("versions")
                .resolve(versionId).resolve(versionId + ".jar"));
    }

    public static void installVersion(String versionId, String versionUrl,
                                       ProgressCallback progress) throws Exception {
        Path versionDir = LauncherConfig.getGameDir().resolve("versions").resolve(versionId);
        Files.createDirectories(versionDir);

        progress.update("Fetching version manifest...", 5);
        Request req = new Request.Builder().url(versionUrl).build();
        JsonObject versionJson;
        try (Response resp = HTTP.newCall(req).execute()) {
            String body = resp.body().string();
            versionJson = JsonParser.parseString(body).getAsJsonObject();
            Files.write(versionDir.resolve(versionId + ".json"), body.getBytes());
        }

        progress.update("Downloading client jar...", 20);
        String clientUrl = versionJson.getAsJsonObject("downloads").getAsJsonObject("client").get("url").getAsString();
        downloadFile(clientUrl, versionDir.resolve(versionId + ".jar"), progress, 20, 60);

        progress.update("Downloading libraries...", 65);
        JsonArray libs = versionJson.getAsJsonArray("libraries");
        Path libDir = LauncherConfig.getGameDir().resolve("libraries");
        int i = 0;
        for (JsonElement libEl : libs) {
            JsonObject lib = libEl.getAsJsonObject();
            if (lib.has("downloads")) {
                JsonObject libDownloads = lib.getAsJsonObject("downloads");
                if (libDownloads.has("artifact")) {
                    JsonObject artifact = libDownloads.getAsJsonObject("artifact");
                    String path = artifact.get("path").getAsString();
                    String url = artifact.get("url").getAsString();
                    Path dest = libDir.resolve(path.replace("/", File.separator));
                    if (!Files.exists(dest)) { Files.createDirectories(dest.getParent()); downloadFile(url, dest, null, 0, 0); }
                }
            }
            progress.update("Libraries (" + i + "/" + libs.size() + ")...", 65 + (int)((double)i / libs.size() * 25));
            i++;
        }

        if (versionJson.has("assetIndex")) {
            progress.update("Fetching asset index...", 92);
            JsonObject assetIndex = versionJson.getAsJsonObject("assetIndex");
            String assetId = assetIndex.get("id").getAsString();
            Path assetIndexDir = LauncherConfig.getGameDir().resolve("assets").resolve("indexes");
            Files.createDirectories(assetIndexDir);
            Path assetFile = assetIndexDir.resolve(assetId + ".json");
            if (!Files.exists(assetFile)) downloadFile(assetIndex.get("url").getAsString(), assetFile, null, 0, 0);
        }

        progress.update("Done!", 100);
    }

    public static void downloadFile(String url, Path dest, ProgressCallback cb, int startPct, int endPct) throws IOException {
        Request req = new Request.Builder().url(url).build();
        try (Response resp = HTTP.newCall(req).execute()) {
            if (!resp.isSuccessful()) throw new IOException("HTTP " + resp.code() + " " + url);
            ResponseBody body = resp.body();
            long total = body.contentLength();
            Files.createDirectories(dest.getParent());
            try (InputStream in = body.byteStream(); OutputStream out = Files.newOutputStream(dest)) {
                byte[] buf = new byte[8192]; long done = 0; int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n); done += n;
                    if (cb != null && total > 0) cb.update(null, startPct + (int)((double)done / total * (endPct - startPct)));
                }
            }
        }
    }

    public static JsonObject loadVersionJson(String versionId) throws IOException {
        Path p = LauncherConfig.getGameDir().resolve("versions").resolve(versionId).resolve(versionId + ".json");
        if (!Files.exists(p)) throw new IOException("Version JSON not found: " + versionId);
        return JsonParser.parseString(new String(Files.readAllBytes(p))).getAsJsonObject();
    }
}
