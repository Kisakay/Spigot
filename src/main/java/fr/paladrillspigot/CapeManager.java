package fr.paladrillspigot;

import com.google.gson.JsonObject;
import okhttp3.*;
import org.bukkit.entity.Player;
import java.io.*;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class CapeManager {

    private final fr.paladrillspigot.PalaDrillSpigot plugin;
    private final OkHttpClient httpClient;
    private final Map<String, Long> rateLimitMap;
    private static final long RATE_LIMIT_MS = 2000;

    public CapeManager(fr.paladrillspigot.PalaDrillSpigot plugin) {
        this.plugin = plugin;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
        this.rateLimitMap = new HashMap<>();
    }

    public CompletableFuture<Boolean> isValidUUID(final String uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String uuidv2 = uuid.replaceAll("-", "");
            if (!uuidv2.matches("^[0-9a-f]{32}$")) {
                return false;
            }
            try {
                Request request = new Request.Builder()
                        .url("https://api.mojang.com/user/profile/" + uuidv2)
                        .build();
                try (Response response = httpClient.newCall(request).execute()) {
                    return response.code() == 200;
                }
            } catch (IOException e) {
                plugin.getLogger().warning("Erreur validation UUID: " + e.getMessage());
                return false;
            }
        });
    }

    public boolean checkRateLimit(String uuid) {
        Long lastRequest = rateLimitMap.get(uuid);
        if (lastRequest != null && System.currentTimeMillis() - lastRequest < RATE_LIMIT_MS) {
            return false;
        }
        rateLimitMap.put(uuid, System.currentTimeMillis());
        return true;
    }

    public CompletableFuture<Boolean> downloadCape(final String uuid, String capeURL) {
        return CompletableFuture.supplyAsync(() -> {
            String uuidv2 = uuid.replaceAll("-", "");
            try {
                Request request = new Request.Builder().url(capeURL).build();
                try (Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        return false;
                    }
                    ResponseBody body = response.body();
                    if (body == null)
                        return false;

                    File capeFile = new File(plugin.getDataFolder(), uuidv2 + ".png");
                    try (InputStream is = body.byteStream();
                            FileOutputStream fos = new FileOutputStream(capeFile)) {
                        byte[] buffer = new byte[8192];
                        int bytesRead;
                        while ((bytesRead = is.read(buffer)) != -1) {
                            fos.write(buffer, 0, bytesRead);
                        }
                    }
                    plugin.getLogger().info("✅ Cape téléchargée pour " + uuidv2);
                    return true;
                }
            } catch (IOException e) {
                plugin.getLogger().warning("Erreur téléchargement: " + e.getMessage());
                return false;
            }
        });
    }

    public boolean clearCape(String uuid) {
        uuid = uuid.replaceAll("-", "");
        File capeFile = new File(plugin.getDataFolder(), uuid + ".png");
        if (capeFile.exists()) {
            boolean deleted = capeFile.delete();
            if (deleted) {
                plugin.getLogger().info("✅ Cape supprimée pour " + uuid);
            }
            return deleted;
        }
        return false;
    }

    public JsonObject getCapeData(String uuid) throws IOException {
        uuid = uuid.replaceAll("-", "");
        File capeFile = new File(plugin.getDataFolder(), uuid + ".png");
        File defaultCape = new File(plugin.getDataFolder(), "default.png");
        File fileToRead = capeFile.exists() ? capeFile : defaultCape;

        byte[] capeData = Files.readAllBytes(fileToRead.toPath());
        String base64Cape = Base64.getEncoder().encodeToString(capeData);

        JsonObject result = new JsonObject();
        result.addProperty("animatedCape", true);
        result.addProperty("capeGlint", false);
        result.addProperty("upsideDown", false);

        JsonObject textures = new JsonObject();
        textures.addProperty("cape", base64Cape);
        textures.add("ears", null);
        result.add("textures", textures);

        return result;
    }

    public String getUUIDFromPlayer(Player player) {
        return player.getUniqueId().toString().replaceAll("-", "");
    }

    public CompletableFuture<String> getUUIDFromName(String playerName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Request request = new Request.Builder()
                        .url("https://api.mojang.com/users/profiles/minecraft/" + playerName)
                        .build();
                try (Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful())
                        return null;
                    ResponseBody body = response.body();
                    if (body == null)
                        return null;
                    com.google.gson.JsonParser parser = new com.google.gson.JsonParser();
                    JsonObject json = parser.parse(body.string()).getAsJsonObject();
                    return json.get("id").getAsString();
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Erreur récupération UUID: " + e.getMessage());
                return null;
            }
        });
    }
}