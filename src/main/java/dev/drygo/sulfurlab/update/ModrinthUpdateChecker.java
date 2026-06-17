package dev.drygo.sulfurlab.update;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import dev.drygo.sulfurlab.SulfurLab;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public final class ModrinthUpdateChecker {

    private static final String API_URL = "https://api.modrinth.com/v2/project/6rNdUTd3/version";

    private ModrinthUpdateChecker() {}

    /** @return the latest published version if it differs from current, otherwise empty. */
    public static Optional<String> latestVersion(String currentVersion) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(API_URL).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", "33drygo/stella/" + currentVersion);

            JsonArray versions;
            try (InputStreamReader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                versions = JsonParser.parseReader(reader).getAsJsonArray();
            }
            if (versions.isEmpty()) return Optional.empty();

            String latest = versions.get(0).getAsJsonObject().get("version_number").getAsString();
            return latest.equals(currentVersion) ? Optional.empty() : Optional.of(latest);
        } catch (Exception e) {
            SulfurLab.getInstance().getLogger().warning("Update check failed: " + e.getMessage());
            return Optional.empty();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
