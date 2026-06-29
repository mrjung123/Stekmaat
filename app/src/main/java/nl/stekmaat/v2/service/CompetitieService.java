package nl.stekmaat.v2.service;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.Locale;

public class CompetitieService {

    private static final String API_URL =
            "https://api.foys.io/championship/public-api/v1/championships"
                    + "?federationId=c2d3e551-4b8a-4a8b-8ced-ef5d3dd8da53&container=spvu&pageSize=500";

    public static class Resultaat {
        public boolean gevonden;
        public boolean zeker;
        public String details;
        public String bron = "Sportvisunie";

        public Resultaat(boolean gevonden, boolean zeker, String details) {
            this.gevonden = gevonden;
            this.zeker = zeker;
            this.details = details;
        }
    }

    public static Resultaat check(String waterNaam, LocalDate datum) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestMethod("GET");

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }

            JSONArray items = leesItems(sb.toString());
            if (items == null) {
                return new Resultaat(false, false,
                        "Wedstrijdkalender gaf een onbekend formaat terug. Controleer bij twijfel de Sportvisunie kalender.");
            }
            String zoekNaam = normaliseer(waterNaam);
            LocalDate vanafDatum = datum.minusDays(1);
            LocalDate totDatum = datum.plusDays(1);

            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                String startStr = item.optString("startDate", "");
                String locatie = item.optString("location", "") + " " + item.optString("name", "");
                if (startStr.isEmpty()) continue;

                LocalDate startDatum;
                try { startDatum = LocalDate.parse(startStr.substring(0, 10)); }
                catch (Exception e) { continue; }

                if (startDatum.isBefore(vanafDatum) || startDatum.isAfter(totDatum)) continue;

                String locatieNorm = normaliseer(locatie);
                boolean match = zoekNaam.length() >= 4 && locatieNorm.contains(zoekNaam.substring(0, Math.min(zoekNaam.length(), 8)));

                if (match) {
                    return new Resultaat(true, true,
                            "⚠️ Wedstrijd gevonden op " + startDatum + ": " + item.optString("name", "onbekend")
                                    + " (" + item.optString("location", "") + "). Controleer voor vertrek of dit water beschikbaar is.");
                }
            }

            return new Resultaat(false, false,
                    "Geen wedstrijd gevonden op " + datum + " voor " + waterNaam + ". Geen garantie — controleer bij twijfel de actuele kalender.");

        } catch (Exception e) {
            return new Resultaat(false, false, "Wedstrijdcheck niet beschikbaar. Controleer zelf de Sportvisunie kalender.");
        }
    }

    private static JSONArray leesItems(String json) throws Exception {
        String trimmed = json == null ? "" : json.trim();
        if (trimmed.startsWith("[")) return new JSONArray(trimmed);
        JSONObject root = new JSONObject(trimmed);
        JSONArray items = root.optJSONArray("content");
        if (items == null) items = root.optJSONArray("championships");
        if (items == null) items = root.optJSONArray("data");
        return items;
    }

    private static String normaliseer(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("[^a-z0-9]", "");
    }
}

