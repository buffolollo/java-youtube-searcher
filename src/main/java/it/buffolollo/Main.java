package it.buffolollo;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        String[] videoNames = {
                "hysteria muse HQ",
                "Rosanna toto",
                "africa toto",
                "all the small things blink 182",
                "smells like teen spirit nirvana",
                "sweet child o mine guns n roses",
                "stairway to heaven led zeppelin",
                "bohemian rhapsody queen",
                "back in black acdc",
                "highway to hell acdc",
                "ossessione lyrics",
                "nothing else matters metallica",
                "per sempre si sal da vinci",
        };

        int test = 1;

        if (test == 1) {
            int totalTime = 0;

            YouTubeSearcher searcher = new YouTubeSearcher(10);

            for (int i = 0; i < 20; i++) {
                long startTime = System.currentTimeMillis();

                String query = videoNames[i % videoNames.length];
                ArrayList<VideoDetails> results = searcher.searchByVideoName(query);

                if (!results.isEmpty()) {
                    System.out.println("CANZONE: " + (i + 1) + ". - " +
                            results.get(0).getDuration());
                } else {
                    System.out.println("CANZONE: " + (i + 1) + ". - Nessun risultato per: " +
                            query);
                }

                long endTime = System.currentTimeMillis();

                int finalTime = (int) ((endTime - startTime));

                System.out.println("Execution time: " + (finalTime) + " ms");
                totalTime += finalTime;
            }

            System.out.println("Total execution time: " + totalTime + " ms");
            System.out.println("Average execution time: " + (totalTime / 20) + " ms");

            return;
        }
    }
}
