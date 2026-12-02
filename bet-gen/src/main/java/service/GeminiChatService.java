package service;

import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class GeminiChatService {
    private final String apiKey = ConfigLoader.getProperty("gemini.api.key");
    // 2.5-flash model
    private final String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String getAiResponse(String userPrompt, String context) {
        try {
            JSONObject requestBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();

            String fullPrompt = "You are ValueLine AI, a quantitative football data and market-value analyst. " +
                    "Respond strictly in clear, concise English using structured markdown headings (###) and bullet points (-). " +
                    "Focus on probability, expected goals (xG), BTTS likelihood, market edge, and risk concentration. " +
                    "Avoid guarantees and keep your analysis actionable and scannable.\n\n" +
                    "Current slip context:\n" + context +
                    "\n\nUser question: " + userPrompt;

            part.put("text", fullPrompt);
            parts.put(part);
            content.put("parts", parts);
            contents.put(content);
            requestBody.put("contents", contents);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            JSONObject jsonResponse = new JSONObject(response.body());

            if (jsonResponse.has("candidates")) {
                return jsonResponse.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");
            } else if (jsonResponse.has("error")) {
                return "Google AI API error: " + jsonResponse.getJSONObject("error").getString("message");
            } else {
                return "Unexpected server response. Please verify your Gemini API key in application.properties.";
            }

        } catch (Exception e) {
            return "Connection error: " + e.getMessage();
        }
    }
}
