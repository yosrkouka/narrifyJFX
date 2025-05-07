package services;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;


public class HuggingFaceApiService {
    private static final String API_URL = "https://api-inference.huggingface.co/models/HuggingFaceH4/zephyr-7b-beta";
        private static final String API_TOKEN = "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";



    public static String generateEnding(String previousChapter) throws IOException {
        HttpURLConnection connection = getHttpURLConnection(previousChapter);

        int responseCode = connection.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream(), "utf-8"))) {
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = errorReader.readLine()) != null) {
                    errorResponse.append(line.trim());
                }
                System.err.println("API error response: " + errorResponse.toString());
                throw new IOException("API request failed with status code: " + responseCode);
            }
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), "utf-8"))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            System.out.println("API success response: " + response);

            // Parse the JSON array and extract the generated text
            JSONArray jsonArray = new JSONArray(response.toString());
            JSONObject firstObject = jsonArray.getJSONObject(0);
            String generatedText = firstObject.getString("generated_text");

            String marker = "(the chapter stops here)";
            int markerIndex = generatedText.indexOf(marker);
            if (markerIndex != -1) {
                return generatedText.substring(markerIndex + marker.length()).trim();
            } else {
                return generatedText.trim(); // fallback
            }
        }
    }

    private static HttpURLConnection getHttpURLConnection(String previousChapter) throws IOException {
        URL url = new URL(API_URL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Authorization", "Bearer " + API_TOKEN);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);

        String jsonInputString = getString(previousChapter);


        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        return connection;
    }

    private static String getString(String previousChapter) {
       // System.out.println(previousChapter);
        String prompt = "Here is the last chapter of a story. Please generate an original and captivating ending for the story. Your ending should be at least 10 lines long and not repeat any part of the provided chapter:" + previousChapter+" (the chapter stops here)";
        System.out.println("this is the propmt: "+prompt);
        String escapedPrompt = prompt.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");

        return String.format("{\"inputs\":\"%s\"}", escapedPrompt);
    }


}
