package retrace.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080";
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static volatile String token = null;
    private static volatile String loggedInUser = null;

    public static String getToken() { return token; }
    public static String getLoggedInUser() { return loggedInUser; }
    public static boolean isLoggedIn() { return token != null; }
    public static void logout() { token = null; loggedInUser = null; }

    public static Response register(String username, String password) {
        String json = String.format(
                "{\"username\":\"%s\",\"password\":\"%s\"}",
                escapeJson(username), escapeJson(password)
        );
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/auth/register"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                return new Response(true, "Registrasi berhasil! Silakan login.");
            }
            return new Response(false, extractErrorMessage(response.body(), "Registrasi gagal (" + response.statusCode() + ")."));
        } catch (Exception e) {
            return new Response(false, "Server tidak dapat dihubungi.");
        }
    }

    public static Response login(String username, String password) {
        String json = String.format(
                "{\"username\":\"%s\",\"password\":\"%s\"}",
                escapeJson(username), escapeJson(password)
        );
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/auth/login"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String receivedToken = extractJsonString(response.body(), "token");
                String receivedUser = extractJsonString(response.body(), "username");
                if (receivedToken == null) {
                    return new Response(false, "Token tidak ditemukan pada respons server.");
                }
                token = receivedToken;
                loggedInUser = receivedUser != null ? receivedUser : username;
                return new Response(true, "Login berhasil!");
            }
            return new Response(false, extractErrorMessage(response.body(), "Username atau password salah."));
        } catch (Exception e) {
            return new Response(false, "Server tidak dapat dihubungi.");
        }
    }

    public static Response submitScore(String gameType, int stage, int point, String difficulty) {
        if (!isLoggedIn()) {
            return new Response(false, "Belum login.");
        }
        String json = String.format(
                "{\"gameType\":\"%s\",\"stage\":%d,\"point\":%d,\"difficulty\":\"%s\"}",
                escapeJson(gameType), stage, point, escapeJson(difficulty)
        );
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/scores"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + token)
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                return new Response(true, "Skor tersimpan ke server!");
            }
            if (response.statusCode() == 401) {
                logout();
                return new Response(false, "Sesi habis, silakan login ulang.");
            }
            return new Response(false, extractErrorMessage(response.body(), "Gagal menyimpan skor."));
        } catch (Exception e) {
            return new Response(false, "Gagal terhubung ke server.");
        }
    }

    public static LeaderboardResponse getTopScores(String gameType, int stage, int limit) {
        try {
            String url = String.format("%s/api/scores/top?gameType=%s&stage=%d&limit=%d",
                    BASE_URL, gameType, stage, limit);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                List<ScoreEntry> entries = parseScoreList(response.body());
                return new LeaderboardResponse(true, "", entries);
            }
            return new LeaderboardResponse(false, extractErrorMessage(response.body(), "Gagal memuat leaderboard."), List.of());
        } catch (Exception e) {
            return new LeaderboardResponse(false, "Server offline / tidak dapat dihubungi.", List.of());
        }
    }

    private static List<ScoreEntry> parseScoreList(String jsonArray) {
        List<ScoreEntry> list = new ArrayList<>();
        Matcher objMatcher = Pattern.compile("\\{[^}]*\\}").matcher(jsonArray);
        while (objMatcher.find()) {
            String obj = objMatcher.group();
            String user = extractJsonString(obj, "username");
            String diff = extractJsonString(obj, "difficulty");
            Integer point = extractJsonInt(obj, "point");
            if (user != null && point != null) {
                list.add(new ScoreEntry(user, point, diff != null ? diff : "NORMAL"));
            }
        }
        return list;
    }

    private static String extractJsonString(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static Integer extractJsonInt(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : null;
    }

    private static String extractErrorMessage(String json, String defaultMsg) {
        String err = extractJsonString(json, "error");
        return err != null ? err : defaultMsg;
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public record Response(boolean success, String message) { }

    public record ScoreEntry(String username, int point, String difficulty) { }

    public record LeaderboardResponse(boolean success, String message, List<ScoreEntry> entries) { }
}