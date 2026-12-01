package it.buffolollo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

public class YouTubeSearcher {
    private int maxResults = 10;
    private final HttpClient client = HttpClient.newHttpClient();

    public YouTubeSearcher(int maxResults) {
        this.maxResults = Math.max(1, maxResults);
    }

    public ArrayList<VideoDetails> searchByVideoName(String videoName) {
        String innerTubeKey = "";
        String apiUrl = "https://www.youtube.com/youtubei/v1/search?prettyPrint=false" + innerTubeKey;

        // Il payload JSON minimo richiesto da YouTube per le chiamate API interne
        String jsonPayload = """
                {
                    "context": {
                        "client": {
                            "hl": "it",
                            "gl": "IT",
                            "clientName": "WEB",
                            "clientVersion": "2.20260922.06.00"
                        }
                    },
                    "query": "%s"
                }
                """.formatted(videoName);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = null;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        if (response.statusCode() == 200) {
            ArrayList<VideoDetails> results = new ArrayList<>();

            try {
                // 1. Parso la stringa JSON della risposta in un JsonObject
                JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();

                // 2. Navigo l'albero per arrivare all'array dei risultati
                JsonArray contents = root.getAsJsonObject("contents")
                        .getAsJsonObject("twoColumnSearchResultsRenderer")
                        .getAsJsonObject("primaryContents")
                        .getAsJsonObject("sectionListRenderer")
                        .getAsJsonArray("contents");

                outerLoop: for (JsonElement element : contents) {
                    JsonObject itemSection = element.getAsJsonObject().getAsJsonObject("itemSectionRenderer");

                    if (itemSection != null && itemSection.has("contents")) {
                        JsonArray itemArray = itemSection.getAsJsonArray("contents");

                        for (JsonElement item : itemArray) {
                            if (item.getAsJsonObject().has("videoRenderer")) {
                                JsonObject videoObj = item.getAsJsonObject().getAsJsonObject("videoRenderer");

                                // --- ESTRAZIONE DATI ---

                                // ID Video
                                String videoID = videoObj.get("videoId").getAsString();

                                // Titolo
                                String title = videoObj.getAsJsonObject("title")
                                        .getAsJsonArray("runs").get(0)
                                        .getAsJsonObject().get("text").getAsString();

                                // Nome Canale (usiamo ownerText)
                                String channelName = videoObj.getAsJsonObject("ownerText")
                                        .getAsJsonArray("runs").get(0)
                                        .getAsJsonObject().get("text").getAsString();

                                // Descrizione (Mettiamo insieme i vari pezzettini di testo)
                                StringBuilder description = new StringBuilder();
                                if (videoObj.has("detailedMetadataSnippets")) {
                                    JsonArray snippets = videoObj.getAsJsonArray("detailedMetadataSnippets");
                                    for (JsonElement snippet : snippets) {
                                        JsonArray runs = snippet.getAsJsonObject().getAsJsonObject("snippetText")
                                                .getAsJsonArray("runs");
                                        for (JsonElement run : runs) {
                                            description.append(run.getAsJsonObject().get("text").getAsString());
                                        }
                                    }
                                }

                                // Views (Estraiamo "180,392,568 views" pulendolo da virgole e testo usando una
                                // Regex)
                                long views = 0;
                                if (videoObj.has("viewCountText")
                                        && videoObj.getAsJsonObject("viewCountText").has("simpleText")) {
                                    String viewsStr = videoObj.getAsJsonObject("viewCountText")
                                            .get("simpleText").getAsString()
                                            .replaceAll("[^0-9]", ""); // Rimuove tutto ciò che non è un numero
                                    if (!viewsStr.isEmpty()) {
                                        views = Long.parseLong(viewsStr);
                                    }
                                }

                                long duration = 0;
                                if (videoObj.has("lengthText")
                                        && videoObj.getAsJsonObject("lengthText").has("simpleText")) {

                                    String text = videoObj.getAsJsonObject("lengthText").get("simpleText")
                                            .getAsString();
                                    String[] parts = text.split(":");

                                    if (parts.length == 2) { // Formato mm:ss (es. 4:27 -> 267s)
                                        duration = Long.parseLong(parts[0]) * 60 + Long.parseLong(parts[1]);
                                    } else if (parts.length == 3) { // Formato hh:mm:ss (es. 1:04:27 -> 3867s)
                                        duration = Long.parseLong(parts[0]) * 3600 + Long.parseLong(parts[1]) * 60
                                                + Long.parseLong(parts[2]);
                                    }
                                }

                                // Thumbnails (Popoliamo l'array della tua classe)
                                ArrayList<Thumbnail> thumbList = new ArrayList<>();
                                if (videoObj.has("thumbnail")
                                        && videoObj.getAsJsonObject("thumbnail").has("thumbnails")) {
                                    JsonArray thumbsArray = videoObj.getAsJsonObject("thumbnail")
                                            .getAsJsonArray("thumbnails");
                                    for (JsonElement thumbElem : thumbsArray) {
                                        JsonObject tObj = thumbElem.getAsJsonObject();
                                        thumbList.add(new Thumbnail(
                                                tObj.get("height").getAsInt(),
                                                tObj.get("width").getAsInt(),
                                                tObj.get("url").getAsString()));
                                    }
                                }

                                // 3. Creazione del tuo oggetto
                                VideoDetails vd = new VideoDetails(
                                        title,
                                        description.toString(),
                                        channelName,
                                        thumbList.toArray(new Thumbnail[0]),
                                        duration,
                                        views,
                                        videoID);

                                results.add(vd);

                                if (results.size() >= maxResults) {
                                    break outerLoop;
                                }
                            }
                        }
                    }
                }

                return results;

            } catch (Exception e) {
                System.err.println("Errore di navigazione dell'albero JSON: " + e.getMessage());
                return null;
            }
        } else {
            System.err.println("Richiesta fallita. Error Body: " + response.body());
            return null;
        }
    }

}
