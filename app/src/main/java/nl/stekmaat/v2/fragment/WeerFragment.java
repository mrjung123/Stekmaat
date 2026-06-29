package nl.stekmaat.v2.fragment;

import android.Manifest;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.advice.FeederAdvies;
import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.SessieDao;
import nl.stekmaat.v2.data.Viswater;
import nl.stekmaat.v2.data.ViswaterData;
import nl.stekmaat.v2.weather.RainRadarService;
import nl.stekmaat.v2.weather.WeatherDay;
import nl.stekmaat.v2.weather.WeatherService;

public class WeerFragment extends Fragment {

    private TextView tvLocatie, tvTempNu, tvOmschrijving, tvMinMax, tvWind, tvEmojiNu;
    private TextView tvWeerVangsten, tvWeerZwaarste, tvWeerGemiddeld, tvWeerJaar;
    private TextView tvBuienDag, tvBuienWater, tvBuienStatus, tvBuienHint;
    private TextView tvWeerDetailTitel, tvWeerDetailTekst, tvWeerUv, tvWeerWaterTemp, tvWeerZonsopgang, tvWeerZonsondergang;
    private LinearLayout ll5Dagen, llWeerAdvies, llBuienGrafiek;
    private WebView wvBuienKaart;
    private static final String PREF_UI = "stekmaat_ui";
    private static final String PREF_WATER = "home_water";
    private static final String PREF_WEER_DAG = "weer_dag";
    private static final String PREF_DAGDEEL = "home_dagdeel";
    private WeatherService.WeatherResult huidigWeer;
    private WeatherService.NeerslagResult neerslagResult;
    private WeatherDay geselecteerdeDag;
    private Viswater geselecteerdWater;
    private String huidigeLocatieNaam = "Nederland";
    private String laatsteWaterNaam = "";
    private String dagdeel = "Ochtend";
    private String neerslagKey = "";
    private String neerslagFout;
    private String radarKey = "";
    private double huidigeLat = 52.37;
    private double huidigeLon = 4.90;
    private boolean neerslagLaden = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weer, container, false);

        tvLocatie = view.findViewById(R.id.tv_locatie);
        tvTempNu = view.findViewById(R.id.tv_temp_nu);
        tvOmschrijving = view.findViewById(R.id.tv_omschrijving);
        tvMinMax = view.findViewById(R.id.tv_min_max);
        tvWind = view.findViewById(R.id.tv_wind);
        tvEmojiNu = view.findViewById(R.id.tv_emoji_nu);
        ll5Dagen = view.findViewById(R.id.ll_5dagen);
        tvWeerVangsten = view.findViewById(R.id.tv_weer_vangsten);
        tvWeerZwaarste = view.findViewById(R.id.tv_weer_zwaarste);
        tvWeerGemiddeld = view.findViewById(R.id.tv_weer_gemiddeld);
        tvWeerJaar = view.findViewById(R.id.tv_weer_jaar);
        llWeerAdvies = view.findViewById(R.id.ll_weer_advies);
        tvBuienDag = view.findViewById(R.id.tv_buien_dag);
        tvBuienWater = view.findViewById(R.id.tv_buien_water);
        tvBuienStatus = view.findViewById(R.id.tv_buien_status);
        tvBuienHint = view.findViewById(R.id.tv_buien_hint);
        tvWeerDetailTitel = view.findViewById(R.id.tv_weer_detail_titel);
        tvWeerDetailTekst = view.findViewById(R.id.tv_weer_detail_tekst);
        tvWeerUv = view.findViewById(R.id.tv_weer_uv);
        tvWeerWaterTemp = view.findViewById(R.id.tv_weer_water_temp);
        tvWeerZonsopgang = view.findViewById(R.id.tv_weer_zonsopgang);
        tvWeerZonsondergang = view.findViewById(R.id.tv_weer_zonsondergang);
        llBuienGrafiek = view.findViewById(R.id.ll_buien_grafiek);
        wvBuienKaart = view.findViewById(R.id.wv_buien_kaart);
        configureerRadarWebView();

        tvWeerJaar.setText(String.valueOf(LocalDate.now().getYear()));
        dagdeel = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_DAGDEEL, "Ochtend");
        updateBuienradarKaart();
        laadVangstStats();
        laadWeerVoorSelectie();

        return view;
    }

    private void configureerRadarWebView() {
        if (wvBuienKaart == null) return;
        WebSettings settings = wvBuienKaart.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        wvBuienKaart.setBackgroundColor(0xFFE8F5EE);
    }

    @Override
    public void onResume() {
        super.onResume();
        dagdeel = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_DAGDEEL, "Ochtend");
        String waterNaam = leesWaterNaam();
        if (!waterNaam.equals(laatsteWaterNaam)) {
            laadWeerVoorSelectie();
        } else if (huidigWeer != null) {
            vulWeerIn(huidigWeer);
        }
    }

    private String leesWaterNaam() {
        String waterNaam = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_WATER, "");
        return waterNaam == null ? "" : waterNaam;
    }

    private void laadWeerVoorSelectie() {
        String waterNaam = leesWaterNaam();
        laatsteWaterNaam = waterNaam;
        neerslagKey = "";
        neerslagResult = null;
        neerslagFout = null;
        neerslagLaden = false;
        updateBuienradarKaart();

        if (!waterNaam.isEmpty()) {
            tvLocatie.setText("Viswater laden...");
            tvOmschrijving.setText("Weer laden...");
            android.content.Context appContext = requireContext().getApplicationContext();
            ExecutorService ex = Executors.newSingleThreadExecutor();
            ex.execute(() -> {
                AppDatabase db = AppDatabase.get(appContext);
                ViswaterData.zorgIngebouwdeWateren(db);

                List<Viswater> wateren = db.viswaterDao().getAll();
                Viswater gevonden = null;
                for (Viswater water : wateren) {
                    if (water.naam != null && water.naam.equals(waterNaam)) {
                        gevonden = water;
                        break;
                    }
                }

                Viswater finalGevonden = gevonden;
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (finalGevonden != null) {
                            geselecteerdWater = finalGevonden;
                            fetchWeer(finalGevonden.lat, finalGevonden.lon, finalGevonden.naam);
                        } else {
                            geselecteerdWater = null;
                            laadWeerMetLocatieFallback();
                        }
                    });
                }
            });
            ex.shutdown();
            return;
        }

        geselecteerdWater = null;
        laadWeerMetLocatieFallback();
    }

    private void laadWeerMetLocatieFallback() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            tvLocatie.setText(getString(R.string.locatie_nodig));
            neerslagFout = "Kies een viswater op Home of geef locatie-toegang voor buienradar.";
            updateBuienradarKaart();
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(requireActivity());
        client.getLastLocation().addOnSuccessListener(location -> {
            if (location == null) {
                fetchWeer(52.37, 4.90, "Nederland");
            } else {
                fetchWeer(location.getLatitude(), location.getLongitude(), "Jouw locatie");
            }
        });
    }

    private void fetchWeer(double lat, double lon, String locatieNaam) {
        huidigeLat = lat;
        huidigeLon = lon;
        huidigeLocatieNaam = locatieNaam;
        neerslagKey = "";
        neerslagResult = null;
        neerslagFout = null;
        tvLocatie.setText(locatieNaam);
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            try {
                WeatherService.WeatherResult result = WeatherService.fetch(lat, lon);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        huidigWeer = result;
                        vulWeerIn(result);
                    });
                }
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        huidigWeer = null;
                        tvOmschrijving.setText("Weer niet beschikbaar");
                        neerslagLaden = false;
                        neerslagFout = "Buienradar is niet beschikbaar omdat weerdata niet geladen is.";
                        updateBuienradarKaart();
                    });
                }
            }
        });
        ex.shutdown();
    }

    private void vulWeerIn(WeatherService.WeatherResult result) {
        WeatherDay vandaag = new WeatherDay();
        vandaag.weatherCode = result.codeNu;
        vandaag.windMax = result.windNu;

        tvTempNu.setText((int) result.tempNu + "°C");
        tvMinMax.setText(String.format(Locale.getDefault(), "Min %.0f° · Max %.0f°", result.tempMin, result.tempMax));
        tvOmschrijving.setText(vandaag.omschrijving());
        tvEmojiNu.setText(vandaag.emoji());
        tvWind.setText(String.format(Locale.getDefault(), "💨 %.0f km/u", result.windNu));
        if (tvWeerDetailTitel != null) {
            tvWeerDetailTitel.setText(geselecteerdeDag != null ? "Details voor " + datumLabel(geselecteerdeDag) : "Details voor vandaag");
        }
        if (tvWeerDetailTekst != null) {
            tvWeerDetailTekst.setText(String.format(Locale.getDefault(),
                    "Temp %.0f/%.0f, wind %.0f km/u, neerslag %.1f mm, score %d/5.",
                    result.tempMin, result.tempMax, result.windNu, result.neerslagVandaag, vandaag.visScore()));
        }
        if (tvWeerUv != null) tvWeerUv.setText(result.uvIndex > 0 ? String.format(Locale.getDefault(), "%.0f", result.uvIndex) : "-");
        if (tvWeerWaterTemp != null) tvWeerWaterTemp.setText(result.watertemp > 0 ? String.format(Locale.getDefault(), "%.1f\u00B0C", result.watertemp) : "n.v.t.");
        if (tvWeerZonsopgang != null) tvWeerZonsopgang.setText(result.zonsopgang != null ? result.zonsopgang : "-");
        if (tvWeerZonsondergang != null) tvWeerZonsondergang.setText(result.zonsondergang != null ? result.zonsondergang : "-");


        // 5-daagse
        herstelGeselecteerdeDag(result);
        toonBovenblok(result, vandaag);
        ll5Dagen.removeAllViews();
        herstelGeselecteerdeDag(result);
        int maxDagen = Math.min(5, result.dagen.size());
        for (int index = 0; index < maxDagen; index++) {
            WeatherDay dag = result.dagen.get(index);
            boolean geselecteerd = geselecteerdeDag != null && dag.datum.equals(geselecteerdeDag.datum);
            LinearLayout col = new LinearLayout(getContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER);
            col.setBackground(rounded(geselecteerd ? 0xFF7DBA43 : 0xFFE8F5EE, 8));
            col.setPadding(dp(5), dp(6), dp(5), dp(6));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(96), 1);
            params.setMargins(dp(2), 0, dp(2), 0);
            col.setLayoutParams(params);

            TextView tvDag = new TextView(getContext());
            tvDag.setText(dag.dag);
            tvDag.setTextColor(geselecteerd ? 0xFFFFFFFF : 0xFF2E6B4F);
            tvDag.setTextSize(11);
            tvDag.setGravity(Gravity.CENTER);
            col.addView(tvDag);

            TextView tvEmoji = new TextView(getContext());
            tvEmoji.setText(dag.emoji());
            tvEmoji.setTextSize(20);
            tvEmoji.setGravity(Gravity.CENTER);
            col.addView(tvEmoji);

            TextView tvTemp = new TextView(getContext());
            tvTemp.setText(String.format(Locale.getDefault(), "%.0f°/%.0f°", dag.tempMin, dag.tempMax));
            tvTemp.setTextColor(geselecteerd ? 0xFFFFFFFF : 0xFF17362C);
            tvTemp.setTextSize(10);
            tvTemp.setGravity(Gravity.CENTER);
            col.addView(tvTemp);

            TextView tvWind2 = new TextView(getContext());
            tvWind2.setText(String.format(Locale.getDefault(), "%.0f km/u", dag.windMax));
            tvWind2.setTextColor(geselecteerd ? 0xFFE8F5EE : 0xFF66736A);
            tvWind2.setTextSize(9);
            tvWind2.setGravity(Gravity.CENTER);
            col.addView(tvWind2);

            col.setOnClickListener(v -> selecteerDag(dag));
            ll5Dagen.addView(col);

        }
        updateBuienradarKaart();
        vulAdviesIn();
    }

    private void toonBovenblok(WeatherService.WeatherResult result, WeatherDay vandaag) {
        boolean heeftSelectie = geselecteerdeDag != null;
        WeatherDay dag = heeftSelectie ? geselecteerdeDag : vandaag;
        double temp = heeftSelectie ? (dag.tempMin + dag.tempMax) / 2.0 : result.tempNu;
        double min = heeftSelectie ? dag.tempMin : result.tempMin;
        double max = heeftSelectie ? dag.tempMax : result.tempMax;
        double wind = heeftSelectie ? dag.windMax : result.windNu;

        tvLocatie.setText(heeftSelectie ? huidigeLocatieNaam + " - " + datumLabel(dag) : huidigeLocatieNaam);
        tvTempNu.setText(String.format(Locale.getDefault(), "%.0f\u00B0C", temp));
        tvMinMax.setText(String.format(Locale.getDefault(), "Min %.0f\u00B0 - Max %.0f\u00B0", min, max));
        tvOmschrijving.setText(dag.omschrijving());
        tvEmojiNu.setText(dag.emoji());
        tvWind.setText(String.format(Locale.getDefault(), "\uD83D\uDCA8 %.0f km/u", wind));
    }

    private String datumLabel(WeatherDay dag) {
        if (dag == null || dag.datum == null || dag.datum.isEmpty()) return "Vandaag";
        try {
            LocalDate date = LocalDate.parse(dag.datum);
            String[] maanden = {"jan","feb","mrt","apr","mei","jun","jul","aug","sep","okt","nov","dec"};
            return dag.dag + " " + date.getDayOfMonth() + " " + maanden[date.getMonthValue() - 1];
        } catch (Exception e) {
            return dag.dag == null ? "Vandaag" : dag.dag;
        }
    }

    private void herstelGeselecteerdeDag(WeatherService.WeatherResult result) {
        String opgeslagen = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_WEER_DAG, "");
        geselecteerdeDag = null;
        for (WeatherDay dag : result.dagen) {
            if (dag.datum.equals(opgeslagen)) {
                geselecteerdeDag = dag;
                return;
            }
        }
        if (!result.dagen.isEmpty()) {
            geselecteerdeDag = result.dagen.get(0);
            requireContext().getSharedPreferences(PREF_UI, 0).edit()
                    .putString(PREF_WEER_DAG, geselecteerdeDag.datum)
                    .apply();
        }
    }

    private void selecteerDag(WeatherDay dag) {
        geselecteerdeDag = dag;
        neerslagKey = "";
        neerslagResult = null;
        neerslagFout = null;
        requireContext().getSharedPreferences(PREF_UI, 0).edit().putString(PREF_WEER_DAG, dag.datum).apply();
        if (huidigWeer != null) vulWeerIn(huidigWeer);
    }

    private WeatherService.WeatherResult actiefWeerVoorAdvies() {
        if (huidigWeer == null || geselecteerdeDag == null) return huidigWeer;
        WeatherService.WeatherResult r = new WeatherService.WeatherResult();
        r.tempNu = (geselecteerdeDag.tempMin + geselecteerdeDag.tempMax) / 2.0;
        r.codeNu = geselecteerdeDag.weatherCode;
        r.windNu = geselecteerdeDag.windMax;
        r.tempMin = geselecteerdeDag.tempMin;
        r.tempMax = geselecteerdeDag.tempMax;
        r.neerslagVandaag = geselecteerdeDag.neerslag;
        r.watertemp = huidigWeer.watertemp;
        r.dagen = huidigWeer.dagen;
        return r;
    }

    private void vulAdviesIn() {
        if (llWeerAdvies == null || huidigWeer == null) return;
        llWeerAdvies.removeAllViews();
        WeatherService.WeatherResult weer = actiefWeerVoorAdvies();

        TextView kop = new TextView(requireContext());
        kop.setText(geselecteerdeDag != null ? "Advies voor " + datumLabel(geselecteerdeDag) : "Advies voor vandaag");
        kop.setTextSize(11);
        kop.setTextColor(0xFF2E6B4F);
        kop.setTypeface(null, android.graphics.Typeface.BOLD);
        kop.setPadding(0, 0, 0, dp(6));
        llWeerAdvies.addView(kop);
        llWeerAdvies.addView(dagdeelSelector());
        FeederAdvies feeder = FeederAdvies.genereer(geselecteerdWater, weer, dagdeel, "feeder");
        FeederAdvies stok = FeederAdvies.genereer(geselecteerdWater, weer, dagdeel, "stok");
        llWeerAdvies.addView(adviesKaart("Feedervissen", feeder.weerReactie + "\nKorf: " + feeder.korfAdvies + "\nAas: " + feeder.aasAdvies));
        llWeerAdvies.addView(adviesKaart("Vaste stok", stok.weerReactie + "\nLijn: " + stok.hengelAdvies + "\nAas: " + stok.aasAdvies));
    }

    private String actieveDatum() {
        if (geselecteerdeDag != null && geselecteerdeDag.datum != null && !geselecteerdeDag.datum.isEmpty()) {
            return geselecteerdeDag.datum;
        }
        return LocalDate.now().toString();
    }

    private String actieveDagLabel() {
        return geselecteerdeDag != null ? datumLabel(geselecteerdeDag) : "Vandaag";
    }

    private void updateBuienradarKaart() {
        if (tvBuienDag == null || tvBuienWater == null || tvBuienStatus == null || llBuienGrafiek == null) {
            return;
        }

        String waterNaam = geselecteerdWater != null ? geselecteerdWater.naam : huidigeLocatieNaam;
        tvBuienDag.setText(actieveDagLabel());
        tvBuienWater.setText("Buienradar voor " + waterNaam);
        tvBuienStatus.setText(neerslagLaden ? "Radarframes laden..." : "Actuele neerslagradar rond het gekozen viswater.");
        llBuienGrafiek.removeAllViews();
        llBuienGrafiek.setVisibility(View.GONE);
        if (tvBuienHint != null) tvBuienHint.setVisibility(View.VISIBLE);
        laadLiveRadarKaart(waterNaam);
        startNeerslagLadenAlsNodig();
    }

    private void laadLiveRadarKaart(String waterNaam) {
        if (wvBuienKaart == null) return;
        String key = String.format(Locale.US, "%.5f|%.5f|%s", huidigeLat, huidigeLon, waterNaam);
        if (key.equals(radarKey)) return;
        radarKey = key;
        tvBuienStatus.setText("Radarframes laden...");
        wvBuienKaart.loadDataWithBaseURL("https://rainviewer.com/", maakRadarWachtHtml(waterNaam), "text/html", "UTF-8", null);

        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            try {
                RainRadarService.RadarResult result = RainRadarService.fetch();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (!key.equals(radarKey) || wvBuienKaart == null) return;
                        if (result.frames.isEmpty()) {
                            tvBuienStatus.setText("Geen radarframes beschikbaar.");
                            wvBuienKaart.loadDataWithBaseURL("https://rainviewer.com/", maakRadarFoutHtml("Geen radarframes beschikbaar."), "text/html", "UTF-8", null);
                            return;
                        }
                        tvBuienStatus.setText("Live radar actief. Groene cirkel = gekozen viswater.");
                        wvBuienKaart.loadDataWithBaseURL(
                                "https://rainviewer.com/",
                                maakRadarHtml(huidigeLat, huidigeLon, waterNaam, result.host, result.frames),
                                "text/html",
                                "UTF-8",
                                null
                        );
                    });
                }
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (!key.equals(radarKey) || wvBuienKaart == null) return;
                        radarKey = "";
                        tvBuienStatus.setText("Live radar kon niet laden. Controleer internetverbinding.");
                        wvBuienKaart.loadDataWithBaseURL("https://rainviewer.com/", maakRadarFoutHtml("Live radar kon niet laden."), "text/html", "UTF-8", null);
                    });
                }
            }
        });
        ex.shutdown();
    }

    private String maakRadarWachtHtml(String waterNaam) {
        return "<!doctype html><html><head><meta name='viewport' content='width=device-width, initial-scale=1.0'>"
                + "<style>html,body{height:100%;margin:0;background:#10251d;color:#fff;font-family:sans-serif;}"
                + "body{display:flex;align-items:center;justify-content:center;text-align:center;}"
                + ".box{background:rgba(12,34,27,.92);border-radius:12px;padding:14px 18px;font-weight:800;}</style></head>"
                + "<body><div class='box'>Radarframes laden<br><span style='font-size:12px;font-weight:600;color:#b8d4c9'>"
                + escapeHtml(waterNaam == null ? "Viswater" : waterNaam)
                + "</span></div></body></html>";
    }

    private String maakRadarFoutHtml(String melding) {
        return "<!doctype html><html><head><meta name='viewport' content='width=device-width, initial-scale=1.0'>"
                + "<style>html,body{height:100%;margin:0;background:#10251d;color:#fff;font-family:sans-serif;}"
                + "body{display:flex;align-items:center;justify-content:center;text-align:center;}"
                + ".box{background:rgba(12,34,27,.92);border-radius:12px;padding:14px 18px;font-weight:800;}</style></head>"
                + "<body><div class='box'>" + escapeHtml(melding) + "</div></body></html>";
    }

    private String maakRadarHtml(double lat, double lon, String waterNaam, String host, List<RainRadarService.RadarFrame> frames) {
        String veiligeNaam = escapeHtml(waterNaam == null ? "Viswater" : waterNaam);
        int zoom = 7;
        int tileSize = 256;
        int maxTile = 1 << zoom;
        double n = Math.pow(2, zoom);
        double tileXDouble = (lon + 180.0) / 360.0 * n;
        double latRad = Math.toRadians(lat);
        double tileYDouble = (1.0 - Math.log(Math.tan(latRad) + 1.0 / Math.cos(latRad)) / Math.PI) / 2.0 * n;
        int tileX = (int) Math.floor(tileXDouble);
        int tileY = (int) Math.floor(tileYDouble);
        int markerX = (int) Math.round((1 + tileXDouble - tileX) * tileSize);
        int markerY = (int) Math.round((1 + tileYDouble - tileY) * tileSize);
        RainRadarService.RadarFrame laatsteFrame = frames.get(frames.size() - 1);
        StringBuilder tileHtml = new StringBuilder();
        StringBuilder tileJson = new StringBuilder("[");
        int index = 0;
        for (int dy = -1; dy <= 1; dy++) {
            int y = Math.max(0, Math.min(maxTile - 1, tileY + dy));
            for (int dx = -1; dx <= 1; dx++) {
                int x = tileX + dx;
                while (x < 0) x += maxTile;
                while (x >= maxTile) x -= maxTile;
                int left = (dx + 1) * tileSize;
                int top = (dy + 1) * tileSize;
                tileHtml.append("<img class='tile base' style='left:")
                        .append(left).append("px;top:").append(top).append("px' src='https://tile.openstreetmap.org/")
                        .append(zoom).append("/").append(x).append("/").append(y).append(".png'>");
                tileHtml.append("<img class='tile rain' style='left:")
                        .append(left).append("px;top:").append(top).append("px' src='")
                        .append(escapeHtml(host)).append(escapeHtml(laatsteFrame.path)).append("/256/")
                        .append(zoom).append("/").append(x).append("/").append(y).append("/6/1_1.png'>");
                if (index > 0) tileJson.append(",");
                tileJson.append("{x:").append(x).append(",y:").append(y).append("}");
                index++;
            }
        }
        tileJson.append("]");

        return "<!doctype html><html><head>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
                + "<style>html,body,#stage{height:100%;margin:0;background:#10251d;overflow:hidden;} "
                + "#stage{position:relative;font-family:sans-serif;} #grid{position:absolute;width:768px;height:768px;"
                + "left:calc(50% - " + markerX + "px);top:calc(50% - " + markerY + "px);} "
                + ".tile{position:absolute;width:256px;height:256px;border:0;} "
                + ".base{filter:grayscale(1) brightness(.45) contrast(1.2) saturate(.4);opacity:.72;} "
                + ".rain{opacity:.98;filter:saturate(1.9) contrast(1.28);} "
                + ".label{position:absolute;left:10px;top:10px;z-index:999;background:rgba(255,255,255,.94);"
                + "padding:7px 9px;border-radius:9px;font:700 12px sans-serif;color:#17362c;box-shadow:0 2px 8px rgba(0,0,0,.25);} "
                + ".status{position:absolute;left:10px;right:10px;bottom:10px;z-index:999;background:rgba(12,34,27,.92);"
                + "padding:7px 9px;border-radius:9px;font:700 12px sans-serif;color:#fff;line-height:1.35;} "
                + ".legend{position:absolute;right:10px;top:10px;z-index:999;background:rgba(12,34,27,.9);border-radius:9px;"
                + "padding:7px 8px;color:#fff;font:700 10px sans-serif;box-shadow:0 2px 8px rgba(0,0,0,.25);} "
                + ".bar{display:block;width:78px;height:8px;margin-top:4px;border-radius:8px;background:linear-gradient(90deg,#4fc3f7,#32d35d,#ffe14f,#ff8a2f,#dd2c2c);} "
                + ".dot{display:inline-block;width:9px;height:9px;border-radius:50%;background:#78bd3f;margin-right:5px;box-shadow:0 0 0 4px rgba(120,189,63,.22);} "
                + ".center{position:absolute;left:50%;top:50%;z-index:800;width:18px;height:18px;margin-left:-9px;margin-top:-9px;border-radius:50%;"
                + "background:#78bd3f;border:4px solid #fff;box-shadow:0 0 0 54px rgba(120,189,63,.28),0 2px 8px rgba(0,0,0,.35);}</style>"
                + "</head><body><div id='stage'><div id='grid'>" + tileHtml + "</div><div class='center'></div><div class='label'>" + veiligeNaam + "</div>"
                + "<div class='legend'>regenintensiteit<span class='bar'></span></div>"
                + "<div id='status' class='status'><span class='dot'></span>Radarbeeld geladen - kleurvlakken zijn buien</div></div>"
                + "<script>"
                + "var host=" + jsQuote(host) + ",frames=" + radarFramesJson(frames) + ",tiles=" + tileJson + ",status=document.getElementById('status'),imgs=document.querySelectorAll('.rain'),idx=frames.length-1;"
                + "function showFrame(i){for(var n=0;n<imgs.length;n++){imgs[n].src=host+frames[i].path+'/256/7/'+tiles[n].x+'/'+tiles[n].y+'/6/1_1.png';}"
                + "var tijd=new Date(frames[i].time*1000).toLocaleTimeString('nl-NL',{hour:'2-digit',minute:'2-digit'});"
                + "status.innerHTML='<span class=\\'dot\\'></span>Radar '+tijd+' - kleurvlakken zijn buien';}"
                + "setInterval(function(){idx=(idx+1)%frames.length;showFrame(idx);},1000);"
                + "</script></body></html>";
        }

    private String radarFramesJson(List<RainRadarService.RadarFrame> frames) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < frames.size(); i++) {
            RainRadarService.RadarFrame frame = frames.get(i);
            if (i > 0) sb.append(",");
            sb.append("{path:").append(jsQuote(frame.path)).append(",time:").append(frame.time).append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    private String jsQuote(String value) {
        String safe = value == null ? "" : value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", "")
                .replace("\n", " ");
        return "'" + safe + "'";
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private void vulLegeBuienGrafiek() {
        if (llBuienGrafiek == null) return;
        llBuienGrafiek.removeAllViews();
        String[] uren = {"00u", "03u", "06u", "09u", "12u", "15u", "18u", "21u"};
        for (String uur : uren) {
            LinearLayout kolom = new LinearLayout(requireContext());
            kolom.setOrientation(LinearLayout.VERTICAL);
            kolom.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            kolom.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));

            TextView tijd = tekst(uur, 10, 0xFF6B7A74, Typeface.NORMAL);
            tijd.setGravity(Gravity.CENTER);
            kolom.addView(tijd);

            LinearLayout houder = new LinearLayout(requireContext());
            houder.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            houder.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(42)));
            View bar = new View(requireContext());
            bar.setLayoutParams(new LinearLayout.LayoutParams(dp(10), dp(3)));
            bar.setBackground(rounded(0xFFD9E6DF, 5));
            houder.addView(bar);
            kolom.addView(houder);

            TextView waarde = tekst("-", 9, 0xFF6B7A74, Typeface.BOLD);
            waarde.setGravity(Gravity.CENTER);
            kolom.addView(waarde);

            llBuienGrafiek.addView(kolom);
        }
    }

    private View neerslagGrafiek(WeatherService.NeerslagResult result) {
        LinearLayout rij = new LinearLayout(requireContext());
        rij.setOrientation(LinearLayout.HORIZONTAL);
        rij.setGravity(Gravity.BOTTOM);
        LinearLayout.LayoutParams rijLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(86));
        rijLp.setMargins(0, dp(10), 0, dp(4));
        rij.setLayoutParams(rijLp);
        vulNeerslagGrafiek(rij, result);
        return rij;
    }

    private void vulNeerslagGrafiek(LinearLayout rij, WeatherService.NeerslagResult result) {
        rij.removeAllViews();
        double schaal = result.maxMm <= 0 ? 1.0 : Math.max(0.5, result.maxMm);
        for (int i = 0; i < result.uren.size(); i += 3) {
            WeatherService.NeerslagUur uur = result.uren.get(i);
            LinearLayout kolom = new LinearLayout(requireContext());
            kolom.setOrientation(LinearLayout.VERTICAL);
            kolom.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            kolom.setPadding(dp(1), 0, dp(1), 0);
            kolom.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));

            TextView tijd = tekst(uur.tijd.length() >= 2 ? uur.tijd.substring(0, 2) + "u" : uur.tijd,
                    10, 0xFF6B7A74, Typeface.NORMAL);
            tijd.setGravity(Gravity.CENTER);
            kolom.addView(tijd);

            LinearLayout houder = new LinearLayout(requireContext());
            houder.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            houder.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(42)));

            int barHoogte = uur.mm < 0.1 ? dp(3) : Math.max(dp(6), (int) (dp(42) * Math.min(1.0, uur.mm / schaal)));
            View bar = new View(requireContext());
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(10), barHoogte);
            bar.setLayoutParams(barLp);
            bar.setBackground(rounded(uur.mm < 0.1 ? 0xFFD9E6DF : 0xFF2E6B4F, 5));
            houder.addView(bar);
            kolom.addView(houder);

            String mm = uur.mm < 0.1 ? "0" : String.format(Locale.getDefault(), "%.1f", uur.mm);
            TextView waarde = tekst(mm, 9, 0xFF17362C, Typeface.BOLD);
            waarde.setGravity(Gravity.CENTER);
            kolom.addView(waarde);

            rij.addView(kolom);
        }
    }

    private void startNeerslagLadenAlsNodig() {
        if (huidigWeer == null) return;
        String datum = actieveDatum();
        String key = String.format(Locale.US, "%.5f|%.5f|%s", huidigeLat, huidigeLon, datum);
        if (key.equals(neerslagKey) && (neerslagLaden || neerslagResult != null || neerslagFout != null)) {
            return;
        }

        neerslagKey = key;
        neerslagLaden = true;
        neerslagResult = null;
        neerslagFout = null;
        updateBuienradarKaart();

        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            try {
                WeatherService.NeerslagResult result = WeatherService.fetchNeerslag(huidigeLat, huidigeLon, datum);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (!key.equals(neerslagKey)) return;
                        neerslagLaden = false;
                        neerslagResult = result;
                        updateBuienradarKaart();
                        vulAdviesIn();
                    });
                }
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (!key.equals(neerslagKey)) return;
                        neerslagLaden = false;
                        neerslagFout = "Buienradar is nu niet beschikbaar voor deze dag.";
                        updateBuienradarKaart();
                        vulAdviesIn();
                    });
                }
            }
        });
        ex.shutdown();
    }

    private View dagdeelSelector() {
        LinearLayout rij = new LinearLayout(requireContext());
        rij.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(40));
        lp.setMargins(0, 0, 0, dp(8));
        rij.setLayoutParams(lp);
        rij.addView(dagdeelKnop("Ochtend"));
        rij.addView(dagdeelKnop("Middag"));
        rij.addView(dagdeelKnop("Avond"));
        return rij;
    }

    private TextView dagdeelKnop(String waarde) {
        boolean actief = waarde.equals(dagdeel);
        TextView tv = new TextView(requireContext());
        tv.setText(waarde);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(13);
        tv.setTypeface(null, actief ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        tv.setTextColor(actief ? 0xFFFFFFFF : 0xFF17362C);
        tv.setBackgroundColor(actief ? 0xFF2E6B4F : 0xFFE8F5EE);
        tv.setClickable(true);
        tv.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
        lp.setMargins(dp(2), 0, dp(2), 0);
        tv.setLayoutParams(lp);
        tv.setOnClickListener(v -> {
            dagdeel = waarde;
            requireContext().getSharedPreferences(PREF_UI, 0).edit().putString(PREF_DAGDEEL, dagdeel).apply();
            vulAdviesIn();
        });
        return tv;
    }

    private View adviesKaart(String titel, String tekst) {
        LinearLayout kaart = kaartContainer(0xFFFFFFFF);

        TextView tvTitel = new TextView(requireContext());
        tvTitel.setText(titel);
        tvTitel.setTextSize(12);
        tvTitel.setTextColor(0xFF2E6B4F);
        tvTitel.setTypeface(null, android.graphics.Typeface.BOLD);
        kaart.addView(tvTitel);

        TextView tvTekst = new TextView(requireContext());
        tvTekst.setText(tekst);
        tvTekst.setTextSize(13);
        tvTekst.setTextColor(0xFF17231F);
        tvTekst.setPadding(0, dp(4), 0, 0);
        kaart.addView(tvTekst);
        return kaart;
    }

    private LinearLayout kaartContainer(int kleur) {
        LinearLayout kaart = new LinearLayout(requireContext());
        kaart.setOrientation(LinearLayout.VERTICAL);
        kaart.setPadding(dp(14), dp(12), dp(14), dp(12));
        kaart.setBackground(rounded(kleur, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(8));
        kaart.setLayoutParams(lp);
        return kaart;
    }

    private TextView tekst(String waarde, int sp, int kleur, int stijl) {
        TextView tv = new TextView(requireContext());
        tv.setText(waarde);
        tv.setTextSize(sp);
        tv.setTextColor(kleur);
        tv.setTypeface(null, stijl);
        return tv;
    }

    private GradientDrawable rounded(int kleur, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(kleur);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private String scoreUitleg(WeatherDay dag) {
        StringBuilder sb = new StringBuilder();
        double avg = (dag.tempMin + dag.tempMax) / 2;
        if (avg >= 12 && avg <= 22) sb.append("Goede temperatuur · ");
        else if (avg < 8) sb.append("Koud · ");
        else if (avg > 26) sb.append("Erg warm · ");
        if (dag.windMax < 15) sb.append("Weinig wind · ");
        else if (dag.windMax > 25) sb.append("Veel wind · ");
        if (dag.weatherCode == 0 || dag.weatherCode <= 2) sb.append("Mooi weer");
        else if (dag.weatherCode >= 61 && dag.weatherCode <= 82) sb.append("Kans op regen");
        String result = sb.toString().trim();
        if (result.endsWith("·")) result = result.substring(0, result.length() - 1).trim();
        return result;
    }

    private void laadVangstStats() {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            SessieDao dao = AppDatabase.get(requireContext()).sessieDao();
            int jaar = LocalDate.now().getYear();
            int aantal = dao.vissenDitJaar(String.valueOf(jaar));
            double zwaarste = dao.zwaarsteDitJaar(String.valueOf(jaar));
            double gemiddeld = dao.gemiddeld();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    tvWeerVangsten.setText(String.valueOf(aantal));
                    tvWeerZwaarste.setText(zwaarste > 0 ? String.format(Locale.getDefault(), "%.1f", zwaarste) : "0");
                    tvWeerGemiddeld.setText(gemiddeld > 0 ? String.format(Locale.getDefault(), "%.1f", gemiddeld) : "0");
                });
            }
        });
        ex.shutdown();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            laadWeerVoorSelectie();
        }
    }
}

