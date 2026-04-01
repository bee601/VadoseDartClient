package net.vadosedart.modrinth;

import com.google.gson.*;
import net.vadosedart.minecraft.VersionManager;
import okhttp3.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ModrinthAPI {
    private static final String BASE = "https://api.modrinth.com/v2";
    private static final OkHttpClient HTTP = VersionManager.HTTP;
    private static final Gson GSON = new Gson();

    public static class ModResult {
        public String id, slug, title, description, iconUrl;
        public List<String> categories;
        public long downloads;
        public String latestVersion;
        @Override public String toString() { return title; }
    }

    public static class ModVersion {
        public String id, name, versionNumber, loaders;
        public List<ModFile> files;
        public List<String> gameVersions;
    }

    public static class ModFile {
        public String url, filename;
        public boolean primary;
    }

    public static List<ModResult> search(String query, String gameVersion, String loader) throws IOException {
        StringBuilder url = new StringBuilder(BASE + "/search?limit=20&facets=[[\"project_type:mod\"]]");
        if (query != null && !query.isEmpty()) url.append("&query=").append(java.net.URLEncoder.encode(query, "UTF-8"));
        if (gameVersion != null && !gameVersion.isEmpty()) {
            url = new StringBuilder(BASE + "/search?limit=20&query=" +
                    (query != null ? java.net.URLEncoder.encode(query, "UTF-8") : "") +
                    "&facets=[[\"project_type:mod\"],[\"versions:" + gameVersion + "\"]]");
        }
        Request req = new Request.Builder().url(url.toString())
                .header("User-Agent", "VadoseDartClient/1.0").build();
        try (Response resp = HTTP.newCall(req).execute()) {
            if (!resp.isSuccessful()) throw new IOException("HTTP " + resp.code());
            JsonObject root = JsonParser.parseString(resp.body().string()).getAsJsonObject();
            List<ModResult> list = new ArrayList<>();
            for (JsonElement el : root.getAsJsonArray("hits")) {
                JsonObject o = el.getAsJsonObject();
                ModResult m = new ModResult();
                m.id = o.get("project_id").getAsString();
                m.slug = o.get("slug").getAsString();
                m.title = o.get("title").getAsString();
                m.description = o.get("description").getAsString();
                m.downloads = o.get("downloads").getAsLong();
                if (o.has("icon_url") && !o.get("icon_url").isJsonNull()) m.iconUrl = o.get("icon_url").getAsString();
                list.add(m);
            }
            return list;
        }
    }

    public static List<ModVersion> getVersions(String projectId, String gameVersion, String loader) throws IOException {
        StringBuilder url = new StringBuilder(BASE + "/project/" + projectId + "/version?");
        if (gameVersion != null) url.append("game_versions=[\"").append(gameVersion).append("\"]&");
        if (loader != null) url.append("loaders=[\"").append(loader).append("\"]");
        Request req = new Request.Builder().url(url.toString())
                .header("User-Agent", "VadoseDartClient/1.0").build();
        try (Response resp = HTTP.newCall(req).execute()) {
            if (!resp.isSuccessful()) throw new IOException("HTTP " + resp.code());
            List<ModVersion> list = new ArrayList<>();
            for (JsonElement el : JsonParser.parseString(resp.body().string()).getAsJsonArray()) {
                JsonObject o = el.getAsJsonObject();
                ModVersion v = new ModVersion();
                v.id = o.get("id").getAsString();
                v.name = o.get("name").getAsString();
                v.versionNumber = o.get("version_number").getAsString();
                v.files = new ArrayList<>();
                for (JsonElement fe : o.getAsJsonArray("files")) {
                    JsonObject fo = fe.getAsJsonObject();
                    ModFile f = new ModFile();
                    f.url = fo.get("url").getAsString();
                    f.filename = fo.get("filename").getAsString();
                    f.primary = fo.has("primary") && fo.get("primary").getAsBoolean();
                    v.files.add(f);
                }
                list.add(v);
            }
            return list;
        }
    }

    public static void downloadMod(ModFile file, Path modsDir,
                                    VersionManager.ProgressCallback progress) throws IOException {
        Files.createDirectories(modsDir);
        Path dest = modsDir.resolve(file.filename);
        VersionManager.downloadFile(file.url, dest, progress, 0, 100);
    }
}
