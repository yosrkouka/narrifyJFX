package Controllers.APIs;
// File: MangaDexAuth.java
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import models.Chapter;
import models.Story;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MangaDexAuth {
    public static String getAccessToken(String clientId, String clientSecret, String username, String password) throws Exception {
        String form = "grant_type=password"
                + "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
                + "&client_secret=" + URLEncoder.encode(clientSecret, StandardCharsets.UTF_8)
                + "&username=" + URLEncoder.encode(username, StandardCharsets.UTF_8)
                + "&password=" + URLEncoder.encode(password, StandardCharsets.UTF_8);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://auth.mangadex.org/realms/mangadex/protocol/openid-connect/token"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body(); // Return token response as JSON string
    }

   /* public static void fetchMangaList(String accessToken) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.mangadex.org/manga?limit=10&offset=0&order[createdAt]=desc"))
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONObject json = new JSONObject(response.body());
        JSONArray data = json.getJSONArray("data");

        System.out.println("📚 First 10 Manga Titles:");
        for (int i = 0; i < data.length(); i++) {
            JSONObject manga = data.getJSONObject(i);
            JSONObject attributes = manga.getJSONObject("attributes");
            JSONObject title = attributes.getJSONObject("title");
            String titleEn = title.optString("en", "(No English Title)");
            System.out.println((i + 1) + ". " + titleEn);
        }
    }*/
    public List<Story> fetchOnlineStories() {
        List<Story> storyList = new ArrayList<>();

        try {
            URL url = new URL("https://api.mangadex.org/manga?limit=10&includes[]=cover_art&availableTranslatedLanguage[]=en");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder responseBuilder = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                responseBuilder.append(line);
            }

            JSONObject jsonResponse = new JSONObject(responseBuilder.toString());
            JSONArray dataArray = jsonResponse.getJSONArray("data");

            System.out.println("📚 First 10 Manga Titles from card:");
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject manga = dataArray.getJSONObject(i);
                JSONObject attributes = manga.getJSONObject("attributes");

                // Get English title
                JSONObject titleObj = attributes.getJSONObject("title");
                String title = titleObj.has("en") ? titleObj.getString("en") : "Untitled";

                // Description (fallback if missing)
                String description = "No description available";
                if (attributes.has("description")) {
                    JSONObject descObj = attributes.getJSONObject("description");
                    if (descObj.has("en")) {
                        description = descObj.getString("en");
                    }
                }

                // Genre
                String genre = "Manga";

                // Author: MangaDex does not directly include authors in main list
                String author = "Online Source";

                // Get Cover Art URL
                String coverUrl = "";
                JSONArray relationships = manga.getJSONArray("relationships");
                for (int j = 0; j < relationships.length(); j++) {
                    JSONObject rel = relationships.getJSONObject(j);
                    if (rel.getString("type").equals("cover_art")) {
                        JSONObject relAttributes = rel.getJSONObject("attributes");
                        String fileName = relAttributes.getString("fileName");
                        String mangaId = manga.getString("id");
                        coverUrl = "https://uploads.mangadex.org/covers/" + mangaId + "/" + fileName;
                        break;
                    }
                }

                // Create and add the story object
                Story story = new Story();
                story.setTitle(title);
                story.setDescription(description);
                story.setGenre(genre);
                story.setAuthor(author);
                story.setCoverPhoto(coverUrl);
                story.setOnlineId(manga.getString("id")); // ✅ ID du manga pour l’API


                storyList.add(story);
            }

            conn.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return storyList;
    }
    public List<Chapter> fetchChapters(String mangaId) {
        List<Chapter> chapters = new ArrayList<>();

        try {
            String apiUrl = "https://api.mangadex.org/chapter?manga=" + mangaId + "&translatedLanguage[]=en";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder responseStr = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                responseStr.append(line);
            }
            in.close();

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(responseStr.toString());
            JsonNode dataArray = root.get("data");

            if (dataArray != null && dataArray.isArray()) {
                for (JsonNode chapterNode : dataArray) {
                    String chapterId = chapterNode.get("id").asText();
                    String title = chapterNode.get("attributes").get("title").asText("");
                    String chapterNum = chapterNode.get("attributes").get("chapter").asText("");

                    Chapter ch = new Chapter();
                    ch.setOnlineId(chapterId);
                    ch.setTag(title.isEmpty() ? "Chapter " + chapterNum : title);
                    Story story = new Story();story.setOnlineId(mangaId);
                    ch.setStory(story);
                    chapters.add(ch);
                }
            }

        } catch (IOException e) {
            System.err.println("Erreur API MangaDex: " + e.getMessage());
        }

        return chapters;
    }
    public List<String> fetchChapterImageUrls(String chapterId) {
        List<String> imageUrls = new ArrayList<>();

        try {
            JsonNode root = getJsonNode(chapterId);

            String baseUrl = root.get("baseUrl").asText();
            JsonNode chapterNode = root.get("chapter");

            String hash = chapterNode.get("hash").asText();
            JsonNode data = chapterNode.get("data");

            for (JsonNode fileName : data) {
                String imageUrl = baseUrl + "/data/" + hash + "/" + fileName.asText();
                imageUrls.add(imageUrl);
            }

        } catch (IOException e) {
            System.err.println("Erreur en récupérant les images du chapitre : " + e.getMessage());
        }

        return imageUrls;
    }

    private static JsonNode getJsonNode(String chapterId) throws IOException {
        String apiUrl = "https://api.mangadex.org/at-home/server/" + chapterId;
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder responseStr = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            responseStr.append(line);
        }
        in.close();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(responseStr.toString());
        return root;
    }

}
