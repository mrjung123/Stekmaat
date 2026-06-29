package nl.stekmaat.v2.weather;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class RainRadarService {

    public static class RadarFrame {
        public final String path;
        public final long time;

        RadarFrame(String path, long time) {
            this.path = path;
            this.time = time;
        }
    }

    public static class RadarResult {
        public final String host;
        public final List<RadarFrame> frames;

        RadarResult(String host, List<RadarFrame> frames) {
            this.host = host;
            this.frames = frames;
        }
    }

    public static RadarResult fetch() throws Exception {
        URL url = new URL("https://api.rainviewer.com/public/weather-maps.json");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestMethod("GET");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            JSONObject root = new JSONObject(sb.toString());
            String host = root.optString("host", "https://tilecache.rainviewer.com");
            JSONObject radar = root.optJSONObject("radar");
            List<RadarFrame> frames = new ArrayList<>();
            if (radar != null) {
                appendFrames(frames, radar.optJSONArray("past"));
                appendFrames(frames, radar.optJSONArray("nowcast"));
            }
            if (frames.size() > 10) {
                frames = new ArrayList<>(frames.subList(frames.size() - 10, frames.size()));
            }
            return new RadarResult(host, frames);
        } finally {
            conn.disconnect();
        }
    }

    private static void appendFrames(List<RadarFrame> target, JSONArray source) {
        if (source == null) return;
        for (int i = 0; i < source.length(); i++) {
            JSONObject item = source.optJSONObject(i);
            if (item == null) continue;
            String path = item.optString("path", "");
            long time = item.optLong("time", 0);
            if (!path.isEmpty() && time > 0) {
                target.add(new RadarFrame(path, time));
            }
        }
    }
}

