package nl.stekmaat.v2.fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.weather.WeatherDay;
import nl.stekmaat.v2.weather.WeatherService;

public class PlanningFragment extends Fragment {

    private TextView tvLocatie, tvTempNu, tvMinMaxNu, tvWindNu, tvRegen, tvLuchtvochtigheid;
    private TextView tvOmschrijving, tvEmojiNu, tvGevoelstemperatuur;
    private TextView tvZonsopgang, tvZonsondergang, tvUvIndex, tvNeerslagKans;
    private TextView tvVisscoreVandaagSterren, tvVisscoreVandaagLabel, tvVisscoreVandaagTip;
    private LinearLayout llDagenKaarten, llWeertips;
    private TextView tvBesteDagEmoji, tvBesteDag, tvBesteDagSterren, tvBesteDagTip;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_planning, container, false);

        tvLocatie               = view.findViewById(R.id.tv_plan_locatie);
        tvTempNu                = view.findViewById(R.id.tv_temp_nu);
        tvMinMaxNu              = view.findViewById(R.id.tv_min_max_nu);
        tvWindNu                = view.findViewById(R.id.tv_wind_nu);
        tvRegen                 = view.findViewById(R.id.tv_regen);
        tvLuchtvochtigheid      = view.findViewById(R.id.tv_luchtvochtigheid);
        tvOmschrijving          = view.findViewById(R.id.tv_omschrijving);
        tvEmojiNu               = view.findViewById(R.id.tv_emoji_nu);
        tvGevoelstemperatuur    = view.findViewById(R.id.tv_gevoelstemperatuur);
        tvZonsopgang            = view.findViewById(R.id.tv_zonsopgang);
        tvZonsondergang         = view.findViewById(R.id.tv_zonsondergang);
        tvUvIndex               = view.findViewById(R.id.tv_uv_index);
        tvNeerslagKans          = view.findViewById(R.id.tv_neerslag_kans);
        tvVisscoreVandaagSterren = view.findViewById(R.id.tv_visscore_vandaag_sterren);
        tvVisscoreVandaagLabel  = view.findViewById(R.id.tv_visscore_vandaag_label);
        tvVisscoreVandaagTip    = view.findViewById(R.id.tv_visscore_vandaag_tip);
        llDagenKaarten          = view.findViewById(R.id.ll_dagen_kaarten);
        llWeertips              = view.findViewById(R.id.ll_weertips);
        tvBesteDagEmoji         = view.findViewById(R.id.tv_beste_dag_emoji);
        tvBesteDag              = view.findViewById(R.id.tv_beste_dag);
        tvBesteDagSterren       = view.findViewById(R.id.tv_beste_dag_sterren);
        tvBesteDagTip           = view.findViewById(R.id.tv_beste_dag_tip);

        laadWeer();
        return view;
    }

    private void laadWeer() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            fetchWeer(52.37, 4.90, "Nederland");
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(requireActivity());
        client.getLastLocation().addOnSuccessListener(location -> {
            if (location == null) fetchWeer(52.37, 4.90, "Nederland");
            else fetchWeer(location.getLatitude(), location.getLongitude(), "Jouw locatie");
        });
    }

    private void fetchWeer(double lat, double lon, String locatieNaam) {
        if (tvLocatie != null) tvLocatie.setText(locatieNaam);
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            try {
                WeatherService.WeatherResult result = WeatherService.fetch(lat, lon);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> vulIn(result));
                }
            } catch (Exception e) {
                if (getActivity() != null && tvOmschrijving != null) {
                    getActivity().runOnUiThread(() -> tvOmschrijving.setText("Weer niet beschikbaar"));
                }
            }
        });
        ex.shutdown();
    }

    private void vulIn(WeatherService.WeatherResult r) {
        WeatherDay vandaag = new WeatherDay();
        vandaag.weatherCode = r.codeNu;
        vandaag.tempMin = r.tempMin;
        vandaag.tempMax = r.tempMax;
        vandaag.windMax = r.windNu;
        vandaag.neerslag = r.neerslagVandaag;

        // Vandaag groot blok
        tvTempNu.setText((int) r.tempNu + "°C");
        tvMinMaxNu.setText(String.format(Locale.getDefault(), "Min %.0f° / Max %.0f°", r.tempMin, r.tempMax));
        tvWindNu.setText(String.format(Locale.getDefault(), "💨 %.0f km/u", r.windNu));
        tvRegen.setText(String.format(Locale.getDefault(), "🌧 %.1f mm neerslag", r.neerslagVandaag));
        tvLuchtvochtigheid.setText("💧 Regenk. vandaag: " + regenKansLabel(r.neerslagVandaag));
        tvOmschrijving.setText(vandaag.omschrijving());
        tvEmojiNu.setText(vandaag.emoji());
        double gevoels = berekenGevoelstemperatuur(r.tempNu, r.windNu);
        tvGevoelstemperatuur.setText(String.format(Locale.getDefault(), "Gevoeld: %.0f°C", gevoels));

        // Details strip
        tvZonsopgang.setText(r.zonsopgang != null ? r.zonsopgang : "--:--");
        tvZonsondergang.setText(r.zonsondergang != null ? r.zonsondergang : "--:--");
        tvUvIndex.setText(r.uvIndex > 0 ? String.format(Locale.getDefault(), "%.0f", r.uvIndex) : "--");
        tvNeerslagKans.setText(r.neerslagVandaag > 0
                ? String.format(Locale.getDefault(), "%.0f%%", Math.min(100, r.neerslagVandaag * 10)) : "0%");

        // Visweer vandaag
        int scoreVandaag = berekenScore(r.tempNu, r.windNu, r.neerslagVandaag, r.codeNu);
        tvVisscoreVandaagSterren.setText(sterren(scoreVandaag));
        tvVisscoreVandaagSterren.setTextColor(scoreKleur(scoreVandaag));
        tvVisscoreVandaagLabel.setText(scoreLabel(scoreVandaag));
        tvVisscoreVandaagLabel.setTextColor(scoreKleur(scoreVandaag));
        tvVisscoreVandaagTip.setText(scoreTip(r.tempNu, r.windNu, r.neerslagVandaag));

        // 7-daagse kaarten
        if (llDagenKaarten == null || r.dagen == null) return;
        llDagenKaarten.removeAllViews();

        int bestScore = -1;
        WeatherDay besteDag = null;

        for (WeatherDay dag : r.dagen) {
            int score = visScore(dag);
            if (score > bestScore) { bestScore = score; besteDag = dag; }
            llDagenKaarten.addView(maakDagKaart(dag, score));
        }

        // Beste dag
        if (besteDag != null) {
            tvBesteDagEmoji.setText(besteDag.emoji());
            tvBesteDag.setText(besteDag.dag);
            tvBesteDagSterren.setText(sterren(bestScore));
            tvBesteDagSterren.setTextColor(scoreKleur(bestScore));
            tvBesteDagTip.setText(String.format(Locale.getDefault(),
                "%.0f–%.0f°C · Wind %.0f km/u\n%s",
                besteDag.tempMin, besteDag.tempMax, besteDag.windMax,
                bestScore >= 4 ? "Uitstekende omstandigheden. Plan je sessie op deze dag!" :
                bestScore >= 3 ? "Goede dag om te vissen. Normale aanpak werkt." :
                bestScore >= 2 ? "Redelijke condities. Pas aan op de omstandigheden." :
                "Moeilijk visweer. Overweeg een andere dag."));
        }

        // Weertips
        vulWeertips(r);
    }

    private View maakDagKaart(WeatherDay dag, int score) {
        CardView kaart = new CardView(requireContext());
        kaart.setCardElevation(dpToPx(2));
        kaart.setRadius(dpToPx(12));
        kaart.setCardBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        kp.setMargins(dpToPx(12), dpToPx(4), dpToPx(12), dpToPx(4));
        kaart.setLayoutParams(kp);

        LinearLayout rij = new LinearLayout(getContext());
        rij.setOrientation(LinearLayout.HORIZONTAL);
        rij.setGravity(Gravity.CENTER_VERTICAL);
        rij.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

        // Dag naam
        TextView dagNaam = new TextView(getContext());
        dagNaam.setText(dag.dag);
        dagNaam.setTextSize(15);
        dagNaam.setTypeface(null, Typeface.BOLD);
        dagNaam.setTextColor(0xFF17362C);
        dagNaam.setMinWidth(dpToPx(48));
        rij.addView(dagNaam);

        // Emoji (met semi-transparante achtergrond voor zichtbaarheid)
        TextView emoji = new TextView(getContext());
        emoji.setText(dag.emoji());
        emoji.setTextSize(26);
        emoji.setPadding(dpToPx(8), 0, dpToPx(8), 0);
        rij.addView(emoji);

        // Midden: temp + wind
        LinearLayout midden = new LinearLayout(getContext());
        midden.setOrientation(LinearLayout.VERTICAL);
        midden.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView temp = new TextView(getContext());
        temp.setText(String.format(Locale.getDefault(), "%.0f° – %.0f°C", dag.tempMin, dag.tempMax));
        temp.setTextSize(13);
        temp.setTypeface(null, Typeface.BOLD);
        temp.setTextColor(0xFF17362C);
        midden.addView(temp);

        TextView wind = new TextView(getContext());
        wind.setText(String.format(Locale.getDefault(), "💨 %.0f km/u  🌧 %.1f mm", dag.windMax, dag.neerslag));
        wind.setTextSize(11);
        wind.setTextColor(0xFF666666);
        midden.addView(wind);

        TextView omschr = new TextView(getContext());
        omschr.setText(dag.omschrijving());
        omschr.setTextSize(11);
        omschr.setTextColor(0xFF888888);
        midden.addView(omschr);

        rij.addView(midden);

        // Rechts: visscore sterren
        LinearLayout rechts = new LinearLayout(getContext());
        rechts.setOrientation(LinearLayout.VERTICAL);
        rechts.setGravity(Gravity.CENTER);

        TextView scoreTV = new TextView(getContext());
        scoreTV.setText(sterren(score));
        scoreTV.setTextSize(14);
        scoreTV.setTextColor(scoreKleur(score));
        scoreTV.setGravity(Gravity.END);
        rechts.addView(scoreTV);

        TextView scoreLabelTV = new TextView(getContext());
        scoreLabelTV.setText(scoreLabelKort(score));
        scoreLabelTV.setTextSize(10);
        scoreLabelTV.setTextColor(scoreKleur(score));
        scoreLabelTV.setGravity(Gravity.END);
        rechts.addView(scoreLabelTV);

        rij.addView(rechts);
        kaart.addView(rij);
        return kaart;
    }

    private void vulWeertips(WeatherService.WeatherResult r) {
        if (llWeertips == null) return;
        llWeertips.removeAllViews();

        String[][] tips = {
            {"🌡 Watertemperatuur", wattertempTip(r.tempNu)},
            {"💨 Wind", windTip(r.windNu)},
            {"🌧 Neerslag", regenTip(r.neerslagVandaag)},
            {"☀️ UV en licht", uvTip(r.codeNu)},
            {"📅 Seizoenstip", seizoenTip(r.tempNu)},
        };

        for (String[] tip : tips) {
            LinearLayout rij = new LinearLayout(getContext());
            rij.setOrientation(LinearLayout.VERTICAL);
            rij.setPadding(0, 0, 0, dpToPx(10));

            TextView titel = new TextView(getContext());
            titel.setText(tip[0]);
            titel.setTextSize(12);
            titel.setTypeface(null, Typeface.BOLD);
            titel.setTextColor(0xFF2E6B4F);
            rij.addView(titel);

            TextView tekst = new TextView(getContext());
            tekst.setText(tip[1]);
            tekst.setTextSize(13);
            tekst.setTextColor(0xFF444444);
            rij.addView(tekst);

            llWeertips.addView(rij);

            // scheidingslijn
            View lijn = new View(getContext());
            lijn.setBackgroundColor(0xFFEEEEEE);
            lijn.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1)));
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1));
            llp.setMargins(0, 0, 0, dpToPx(10));
            lijn.setLayoutParams(llp);
            llWeertips.addView(lijn);
        }
    }

    // ===== SCORE =====
    private int berekenScore(double temp, double wind, double regen, int code) {
        int score = 5;
        if (wind > 45) score -= 3; else if (wind > 30) score -= 2; else if (wind > 20) score -= 1;
        if (temp < 3) score -= 2; else if (temp < 8) score -= 1; else if (temp > 30) score -= 1;
        if (regen > 8) score -= 1;
        if (temp >= 10 && temp <= 22 && wind < 12) score = Math.min(5, score + 1);
        return Math.max(1, Math.min(5, score));
    }

    private int visScore(WeatherDay dag) {
        int score = 3;
        if (dag.windMax > 40) score -= 2; else if (dag.windMax > 25) score -= 1;
        if (dag.tempMin < 5) score -= 1;
        if (dag.tempMax > 28) score -= 1;
        if (dag.tempMin >= 10 && dag.tempMax <= 22) score++;
        if (dag.windMax < 15) score++;
        if (dag.neerslag > 8) score--;
        return Math.max(1, Math.min(5, score));
    }

    private String sterren(int score) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < score; i++) sb.append("★");
        for (int i = score; i < 5; i++) sb.append("☆");
        return sb.toString();
    }

    private int scoreKleur(int score) {
        if (score >= 5) return 0xFF1B7A3A;
        if (score >= 4) return 0xFF2E6B4F;
        if (score >= 3) return 0xFF8B6914;
        if (score >= 2) return 0xFFCC5500;
        return 0xFFCC0000;
    }

    private String scoreLabel(int score) {
        if (score >= 5) return "Uitstekend visweer";
        if (score >= 4) return "Goed visweer";
        if (score >= 3) return "Redelijk visweer";
        if (score >= 2) return "Matig visweer";
        return "Slecht visweer";
    }

    private String scoreLabelKort(int score) {
        if (score >= 4) return "Goed";
        if (score >= 3) return "Redelijk";
        if (score >= 2) return "Matig";
        return "Slecht";
    }

    // ===== WEERTIPS =====
    private String wattertempTip(double temp) {
        if (temp < 5) return "Ijskoud water. Vis nauwelijks actief. Klein aas (1 made), lange onderlijn, zeer langzaam vissen.";
        if (temp < 10) return "Koud water. Vis traag. Kleine aasjes, langere pauzes tussen worpen, pinky of kleine made.";
        if (temp < 16) return "Goed vistemperatuur. Brasem en voorn actief. Normale aanpak werkt prima.";
        if (temp < 22) return "Ideaal! Vis maximaal actief. Alle technieken werken. Goede kansen op grote vangst.";
        if (temp < 27) return "Warm water. Vis zoekt diepte en schaduw. Vis vroeg of laat op de dag, dieper.";
        return "Erg warm. Vis nauwelijks actief overdag. Vroeg ochtend of avond na zonsondergang.";
    }

    private String windTip(double wind) {
        if (wind < 10) return "Windstil tot lichte bries. Ideaal voor feeder. Nauwkeurig gooien mogelijk, dunne lijn.";
        if (wind < 20) return "Matige wind. Gewone aanpak werkt. Eventueel iets zwaardere korf voor stabielere presentatie.";
        if (wind < 30) return "Stevige wind. Gebruik zwaardere korf (extra 20-30g). Clip en laag langs de grond gooien. Zijwind compenseert.";
        if (wind < 40) return "Harde wind. Zwaarste korf nodig. Vis korter dan normaal. Lijn zo laag mogelijk boven water.";
        return "Storm. Vissen is moeilijk. Vis in luwte of wacht op beter weer.";
    }

    private String regenTip(double regen) {
        if (regen < 1) return "Droog. Geen invloed op vissen. Normale presentatie.";
        if (regen < 5) return "Lichte regen. Vis zijn actief in regen! Goed moment om te vissen. Bindend voer bij troebel water.";
        if (regen < 10) return "Matige regen. Water kan troebeler worden. Gebruik grotere aasjes of felgekleurd aas.";
        return "Zware neerslag. Water mogelijk hoog en troebel. Vis bij luwte, grote wormen, felgekleurde korven.";
    }

    private String uvTip(int code) {
        if (code == 0 || code <= 2) return "Helder tot licht bewolkt. Vis kan schuw zijn in helder water bij hoogwater. Vis op schaduwrijke plek.";
        if (code <= 49) return "Bewolkt of mistig. Prima vislicht, vis niet schuw door indirect licht.";
        if (code <= 69) return "Regenachtig. Vis actief, water troebeler geeft meer kansen voor grotere vis.";
        return "Onweer of buien. Pas op voor bliksem! Verlaat het water bij onweer.";
    }

    private String seizoenTip(double temp) {
        if (temp < 8) return "Winter/vroeg voorjaar. Brasem diep en langzaam. Kleine aasjes, geduld. Zonnige middagen beste moment.";
        if (temp < 14) return "Voorjaar. Vis trekt naar ondieper water om te paaien. Actieve voorn bij rietrand.";
        if (temp < 22) return "Zomer/nazomer. Beste feedertijd. Brasem, karper en voorn maximaal actief. Alle technieken werken.";
        if (temp < 26) return "Warme zomer. Vis neemt rust overdag. Ochtend (6-10u) en avond (18-21u) beste momenten.";
        return "Hittegolf. Vis 's nachts of vroeg ochtend. Diep water met zuurstof.";
    }

    private String regenKansLabel(double regen) {
        if (regen < 0.5) return "Droog";
        if (regen < 2) return "Lichte kans";
        if (regen < 5) return "Matige kans";
        return "Grote kans";
    }

    private double berekenGevoelstemperatuur(double temp, double wind) {
        // Wind chill formule (geldig bij temp < 10 en wind > 5 km/u)
        if (temp > 10 || wind < 5) return temp;
        return 13.12 + 0.6215 * temp - 11.37 * Math.pow(wind, 0.16) + 0.3965 * temp * Math.pow(wind, 0.16);
    }

    private String scoreTip(double temp, double wind, double regen) {
        if (wind > 30) return "Harde wind vandaag. Zwaarste korf, clip strak, laag over het water gooien.";
        if (temp < 8) return "Koud water. Kleine aasjes, rustig vissen, langere pauzes. Geduld loont.";
        if (regen > 5) return "Regen verwacht. Vis zijn actief! Bindend voer aanbevolen bij troebel water.";
        if (temp >= 10 && temp <= 22 && wind < 12) return "Prima omstandigheden vandaag. Normale aanpak werkt uitstekend.";
        return "Gemiddelde omstandigheden. Pas aanpak aan op actuele situatie bij het water.";
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onRequestPermissionsResult(int req, @NonNull String[] perms, @NonNull int[] results) {
        if (req == 1 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) laadWeer();
    }
}

