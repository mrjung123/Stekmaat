package nl.stekmaat.v2.weather;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WeatherService {

    public static class WeatherResult {
        public double tempNu;
        public int codeNu;
        public double windNu;
        public double tempMin;
        public double tempMax;
        public double neerslagVandaag;
        public double uvIndex;
        public String zonsopgang;
        public String zonsondergang;
        public double watertemp; // 0 = niet beschikbaar
        public List<WeatherDay> dagen = new ArrayList<>();
    }

    public static class NeerslagUur {
        public String tijd;
        public double mm;
        public int kans;
    }

    public static class NeerslagResult {
        public String datum;
        public double totaalMm;
        public double maxMm;
        public int natteUren;
        public List<NeerslagUur> uren = new ArrayList<>();
    }

    public static WeatherResult fetch(double lat, double lon) throws Exception {
        String urlStr = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + lat
                + "&longitude=" + lon
                + "&current=temperature_2m,weathercode,windspeed_10m,winddirection_10m"
                + "&daily=weathercode,temperature_2m_max,temperature_2m_min,windspeed_10m_max,precipitation_sum,uv_index_max,sunrise,sunset"
                + "&timezone=Europe%2FAmsterdam"
                + "&forecast_days=6";

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestMethod("GET");

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }

        JSONObject root = new JSONObject(sb.toString());
        JSONObject current = root.getJSONObject("current");
        JSONObject daily = root.getJSONObject("daily");

        WeatherResult result = new WeatherResult();
        result.tempNu = current.getDouble("temperature_2m");
        result.codeNu = current.getInt("weathercode");
        result.windNu = current.getDouble("windspeed_10m");

        JSONArray dates    = daily.getJSONArray("time");
        JSONArray codes    = daily.getJSONArray("weathercode");
        JSONArray maxTemps = daily.getJSONArray("temperature_2m_max");
        JSONArray minTemps = daily.getJSONArray("temperature_2m_min");
        JSONArray winds    = daily.getJSONArray("windspeed_10m_max");
        JSONArray neerslag = daily.getJSONArray("precipitation_sum");
        JSONArray uvArr    = daily.optJSONArray("uv_index_max");
        JSONArray sunriseArr  = daily.optJSONArray("sunrise");
        JSONArray sunsetArr   = daily.optJSONArray("sunset");

        result.tempMin = minTemps.getDouble(0);
        result.tempMax = maxTemps.getDouble(0);
        result.neerslagVandaag = neerslag.getDouble(0);
        result.uvIndex = uvArr != null ? uvArr.optDouble(0, 0) : 0;

        if (sunriseArr != null) {
            String sr = sunriseArr.optString(0, "");
            result.zonsopgang = sr.contains("T") ? sr.substring(sr.indexOf("T") + 1) : sr;
        }
        if (sunsetArr != null) {
            String ss = sunsetArr.optString(0, "");
            result.zonsondergang = ss.contains("T") ? ss.substring(ss.indexOf("T") + 1) : ss;
        }

        for (int i = 1; i < dates.length() && result.dagen.size() < 5; i++) {
            WeatherDay dag = new WeatherDay();
            LocalDate date = LocalDate.parse(dates.getString(i));
            dag.dag = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, new Locale("nl"));
            dag.datum = dates.getString(i);
            dag.weatherCode = codes.getInt(i);
            dag.tempMin = minTemps.getDouble(i);
            dag.tempMax = maxTemps.getDouble(i);
            dag.windMax = winds.getDouble(i);
            dag.neerslag = neerslag.getDouble(i);
            result.dagen.add(dag);
        }

        // Watertemperatuur ophalen — mislukking breekt de hoofdaanroep niet
        try {
            result.watertemp = fetchWatertemp(lat, lon);
        } catch (Exception ignored) {
            result.watertemp = 0.0;
        }

        return result;
    }

    public static NeerslagResult fetchNeerslag(double lat, double lon, String datum) throws Exception {
        String urlStr = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + lat
                + "&longitude=" + lon
                + "&hourly=precipitation,precipitation_probability"
                + "&timezone=Europe%2FAmsterdam"
                + "&start_date=" + datum
                + "&end_date=" + datum;

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestMethod("GET");

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }

        JSONObject root = new JSONObject(sb.toString());
        JSONObject hourly = root.getJSONObject("hourly");
        JSONArray tijden = hourly.getJSONArray("time");
        JSONArray neerslag = hourly.optJSONArray("precipitation");
        JSONArray kans = hourly.optJSONArray("precipitation_probability");

        NeerslagResult result = new NeerslagResult();
        result.datum = datum;

        for (int i = 0; i < tijden.length(); i++) {
            double mm = 0.0;
            if (neerslag != null && !neerslag.isNull(i)) {
                mm = neerslag.optDouble(i, 0.0);
            }

            NeerslagUur uur = new NeerslagUur();
            String tijd = tijden.getString(i);
            uur.tijd = tijd.contains("T") ? tijd.substring(tijd.indexOf("T") + 1) : tijd;
            uur.mm = mm;
            uur.kans = kans != null && !kans.isNull(i) ? kans.optInt(i, 0) : 0;

            result.totaalMm += mm;
            result.maxMm = Math.max(result.maxMm, mm);
            if (mm >= 0.1) result.natteUren++;
            result.uren.add(uur);
        }

        return result;
    }

    /**
     * Haalt de oppervlaktetemperatuur van het water op via de Open-Meteo marine API.
     * Werkt voor kustlocaties en grote meren. Geeft 0.0 terug als er geen data beschikbaar is
     * (bijv. binnenland zonder marien datasupport).
     */
    public static double fetchWatertemp(double lat, double lon) {
        try {
            String urlStr = "https://marine-api.open-meteo.com/v1/marine"
                    + "?latitude=" + lat
                    + "&longitude=" + lon
                    + "&hourly=sea_surface_temperature"
                    + "&forecast_days=1";

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return 0.0;
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }

            JSONObject root = new JSONObject(sb.toString());
            JSONObject hourly = root.optJSONObject("hourly");
            if (hourly == null) return 0.0;

            JSONArray tempArray = hourly.optJSONArray("sea_surface_temperature");
            if (tempArray == null) return 0.0;

            // Pak de eerste niet-null waarde uit het array
            for (int i = 0; i < tempArray.length(); i++) {
                if (!tempArray.isNull(i)) {
                    double waarde = tempArray.optDouble(i, Double.NaN);
                    if (!Double.isNaN(waarde)) {
                        return waarde;
                    }
                }
            }

            return 0.0;

        } catch (Exception e) {
            return 0.0;
        }
    }
}

