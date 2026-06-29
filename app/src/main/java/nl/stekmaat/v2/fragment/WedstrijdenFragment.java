package nl.stekmaat.v2.fragment;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;

public class WedstrijdenFragment extends Fragment {

    private static final int FILTER_VANDAAG = 0;
    private static final int FILTER_7DAGEN = 1;
    private static final int FILTER_ALLES = 2;
    private static final String PREF_WEDSTRIJDEN = "stekmaat_wedstrijden";
    private static final String KEY_CACHE_JSON = "cache_json";

    private int filter = FILTER_7DAGEN;
    private EditText etZoek;
    private TextView tvResultaat;
    private LinearLayout llLijst;
    private Button btnVandaag, btn7Dagen, btnAlles;

    private List<Wedstrijd> alleWedstrijden = new ArrayList<>();
    private boolean geladen = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF0F5F2);

        // Header
        LinearLayout header = new LinearLayout(requireContext());
        header.setBackgroundColor(0xFF2E6B4F);
        header.setPadding(dp(16), dp(16), dp(16), dp(16));
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);

        Button btnTerug = new Button(requireContext());
        btnTerug.setText("←");
        btnTerug.setTextColor(0xFFFFFFFF);
        btnTerug.setTextSize(18);
        btnTerug.setBackground(null);
        btnTerug.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        header.addView(btnTerug, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView tvTitel = new TextView(requireContext());
        tvTitel.setText("Wedstrijden");
        tvTitel.setTextColor(0xFFFFFFFF);
        tvTitel.setTextSize(20);
        tvTitel.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTitel.setPadding(dp(8), 0, 0, 0);
        header.addView(tvTitel);
        root.addView(header);

        ScrollView scroll = new ScrollView(requireContext());
        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12), dp(12), dp(12), dp(80));
        scroll.addView(content);

        // Zoek veld
        etZoek = new EditText(requireContext());
        etZoek.setHint("Zoek water, plaats, datum (13-6 of 13 juni)...");
        etZoek.setTextSize(14);
        etZoek.setPadding(dp(12), dp(12), dp(12), dp(12));
        etZoek.setBackground(rounded(0xFFFFFFFF, 10));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        searchLp.setMargins(0, 0, 0, dp(8));
        etZoek.setLayoutParams(searchLp);
        content.addView(etZoek);

        // Filter knoppen
        LinearLayout filterRow = new LinearLayout(requireContext());
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setWeightSum(3);
        btnVandaag = filterBtn("Vandaag", FILTER_VANDAAG);
        btn7Dagen = filterBtn("7 dagen", FILTER_7DAGEN);
        btnAlles = filterBtn("Heel jaar", FILTER_ALLES);
        filterRow.addView(btnVandaag, filterLp());
        filterRow.addView(btn7Dagen, filterLp());
        filterRow.addView(btnAlles, filterLp());
        LinearLayout.LayoutParams filterRowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        filterRowLp.setMargins(0, 0, 0, dp(8));
        filterRow.setLayoutParams(filterRowLp);
        content.addView(filterRow);
        updateFilterKnoppen();

        // Resultaat label
        tvResultaat = new TextView(requireContext());
        tvResultaat.setText("Wedstrijden laden...");
        tvResultaat.setTextSize(13);
        tvResultaat.setTextColor(0xFF66736A);
        tvResultaat.setPadding(dp(4), 0, 0, dp(8));
        content.addView(tvResultaat);

        // Lijst
        llLijst = new LinearLayout(requireContext());
        llLijst.setOrientation(LinearLayout.VERTICAL);
        content.addView(llLijst);

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        // Events
        etZoek.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { filterEnToon(); }
            public void afterTextChanged(Editable s) {}
        });

        btnVandaag.setOnClickListener(v -> { filter = FILTER_VANDAAG; updateFilterKnoppen(); filterEnToon(); });
        btn7Dagen.setOnClickListener(v -> { filter = FILTER_7DAGEN; updateFilterKnoppen(); filterEnToon(); });
        btnAlles.setOnClickListener(v -> { filter = FILTER_ALLES; updateFilterKnoppen(); filterEnToon(); });

        laadWedstrijden();
        return root;
    }

    private boolean apiFout = false;

    private void laadWedstrijden() {
        if (geladen) { filterEnToon(); return; }
        if (tvResultaat != null) tvResultaat.setText("Wedstrijden laden...");
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            boolean fout = false;
            List<Wedstrijd> opgehaald = new ArrayList<>();
            try {
                opgehaald = fetchVanApi();
            } catch (Exception e) {
                opgehaald = fetchUitCache();
                fout = opgehaald.isEmpty();
            }
            final boolean hadFout = fout;
            final List<Wedstrijd> resultaat = opgehaald;
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    apiFout = hadFout;
                    alleWedstrijden = resultaat;
                    geladen = !hadFout;
                    if (hadFout || resultaat.isEmpty() && !hadFout) {
                        toonFoutMelding(hadFout);
                    } else {
                        filterEnToon();
                    }
                });
            }
        });
        ex.shutdown();
    }

    private void toonFoutMelding(boolean internetFout) {
        if (llLijst == null) return;
        llLijst.removeAllViews();
        if (tvResultaat != null) tvResultaat.setText("");

        LinearLayout foutKaart = new LinearLayout(requireContext());
        foutKaart.setOrientation(LinearLayout.VERTICAL);
        foutKaart.setGravity(android.view.Gravity.CENTER);
        foutKaart.setBackgroundColor(0xFFFFFFFF);
        foutKaart.setPadding(dp(24), dp(32), dp(24), dp(32));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(12));
        foutKaart.setBackground(bg);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        klp.setMargins(0, dp(8), 0, 0);
        foutKaart.setLayoutParams(klp);

        TextView tvIcon = new TextView(requireContext());
        tvIcon.setText(internetFout ? "📡" : "🔍");
        tvIcon.setTextSize(40);
        tvIcon.setGravity(android.view.Gravity.CENTER);
        foutKaart.addView(tvIcon, mpwc());

        TextView tvTekst = new TextView(requireContext());
        tvTekst.setText(internetFout
                ? "Live wedstrijdservice niet bereikbaar\n\nDit komt meestal door geen verbinding, een time-out of een externe kalender die niet reageert. Je app is niet stuk; probeer opnieuw of controleer de wedstrijdkalender handmatig voor vertrek."
                : "Geen wedstrijden gevonden\n\nProbeer een andere zoekterm of filter.");
        tvTekst.setTextSize(14);
        tvTekst.setTextColor(0xFF17362C);
        tvTekst.setGravity(android.view.Gravity.CENTER);
        tvTekst.setPadding(0, dp(12), 0, dp(16));
        foutKaart.addView(tvTekst, mpwc());

        if (internetFout) {
            android.widget.Button btnHerprobeer = new android.widget.Button(requireContext());
            btnHerprobeer.setText("Opnieuw proberen");
            btnHerprobeer.setTextColor(0xFFFFFFFF);
            btnHerprobeer.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF2E6B4F));
            btnHerprobeer.setOnClickListener(v -> {
                geladen = false;
                llLijst.removeAllViews();
                laadWedstrijden();
            });
            foutKaart.addView(btnHerprobeer);
        }

        llLijst.addView(foutKaart);
    }

    private LinearLayout.LayoutParams mpwc() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private List<Wedstrijd> fetchVanApi() {
        List<Wedstrijd> lijst = new ArrayList<>();
        try {
            String urlStr = "https://api.foys.io/championship/public-api/v1/championships"
                    + "?federationId=c2d3e551-4b8a-4a8b-8ced-ef5d3dd8da53&container=spvu&pageSize=500";
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();

            String json = sb.toString();
            bewaarCache(json);
            JSONObject root = new JSONObject(json);
            JSONArray items = root.optJSONArray("content");
            if (items == null) items = root.optJSONArray("championships");
            if (items == null) items = root.optJSONArray("data");
            if (items == null) return lijst;

            for (int i = 0; i < items.length(); i++) {
                JSONObject obj = items.getJSONObject(i);
                Wedstrijd w = new Wedstrijd();
                w.naam = obj.optString("name", obj.optString("title", ""));
                w.organisatie = obj.optString("organisationName", obj.optString("organization", ""));
                w.locatie = obj.optString("location", obj.optString("locationName", ""));
                w.sport = obj.optString("sportName", "");
                w.niveau = obj.optString("levelName", "");
                w.startDatum = obj.optString("startDate", obj.optString("date", ""));
                w.eindDatum = obj.optString("endDate", w.startDatum);
                if (!isFeederWedstrijd(w)) continue;
                if (w.naam.isEmpty() && w.locatie.isEmpty()) continue;
                lijst.add(w);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return lijst;
    }

    private void bewaarCache(String json) {
        if (json == null || json.isEmpty() || getContext() == null) return;
        requireContext().getSharedPreferences(PREF_WEDSTRIJDEN, 0)
                .edit()
                .putString(KEY_CACHE_JSON, json)
                .apply();
    }

    private List<Wedstrijd> fetchUitCache() {
        List<Wedstrijd> lijst = new ArrayList<>();
        if (getContext() == null) return lijst;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_WEDSTRIJDEN, 0);
        String json = prefs.getString(KEY_CACHE_JSON, "");
        if (json == null || json.isEmpty()) return lijst;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray items = root.optJSONArray("content");
            if (items == null) items = root.optJSONArray("championships");
            if (items == null) items = root.optJSONArray("data");
            if (items == null) return lijst;

            for (int i = 0; i < items.length(); i++) {
                JSONObject obj = items.getJSONObject(i);
                Wedstrijd w = new Wedstrijd();
                w.naam = obj.optString("name", obj.optString("title", ""));
                w.organisatie = obj.optString("organisationName", obj.optString("organization", ""));
                w.locatie = obj.optString("location", obj.optString("locationName", ""));
                w.sport = obj.optString("sportName", "");
                w.niveau = obj.optString("levelName", "");
                w.startDatum = obj.optString("startDate", obj.optString("date", ""));
                w.eindDatum = obj.optString("endDate", w.startDatum);
                if (!isFeederWedstrijd(w)) continue;
                if (w.naam.isEmpty() && w.locatie.isEmpty()) continue;
                lijst.add(w);
            }
        } catch (Exception ignored) {
        }
        return lijst;
    }

    private boolean isFeederWedstrijd(Wedstrijd w) {
        String text = (w.naam + " " + w.sport + " " + w.niveau).toLowerCase(Locale.ROOT);
        if (text.contains("zee") || text.contains("kust") || text.contains("forel") || text.contains("roofvis")) return false;
        return true;
    }

    private void filterEnToon() {
        if (llLijst == null) return;
        llLijst.removeAllViews();
        String zoek = etZoek != null ? etZoek.getText().toString().toLowerCase(Locale.ROOT).trim() : "";
        LocalDate vandaag = LocalDate.now();
        LocalDate tot = filter == FILTER_VANDAAG ? vandaag : filter == FILTER_7DAGEN ? vandaag.plusDays(7) : vandaag.plusDays(365);

        List<Wedstrijd> zichtbaar = new ArrayList<>();
        for (Wedstrijd w : alleWedstrijden) {
            if (!zoek.isEmpty()) {
                String hay = (w.naam + " " + w.locatie + " " + w.organisatie + " " + w.startDatum).toLowerCase(Locale.ROOT);
                if (!hay.contains(zoek)) continue;
            }
            LocalDate wDatum = parseDatum(w.startDatum);
            if (wDatum != null) {
                if (wDatum.isBefore(vandaag)) continue;
                if (wDatum.isAfter(tot)) continue;
            }
            zichtbaar.add(w);
        }

        String periodeLabel = filter == FILTER_VANDAAG ? "vandaag" : filter == FILTER_7DAGEN ? "komende 7 dagen" : "heel jaar";
        if (alleWedstrijden.isEmpty() && !geladen) {
            tvResultaat.setText("Laden...");
        } else if (alleWedstrijden.isEmpty()) {
            tvResultaat.setText(apiFout ? "Live wedstrijdservice niet bereikbaar." : "Geen wedstrijden gevonden.");
        } else {
            tvResultaat.setText(zichtbaar.size() + " wedstrijden – " + periodeLabel);
        }

        if (zichtbaar.isEmpty() && geladen && !alleWedstrijden.isEmpty()) {
            TextView tv = new TextView(requireContext());
            tv.setText("Geen resultaten. Zoek op water, plaats of datum (bijv. 13-6 of 13 juni).");
            tv.setTextSize(13);
            tv.setTextColor(0xFF66736A);
            tv.setPadding(dp(8), dp(8), dp(8), dp(8));
            llLijst.addView(tv);
        }

        for (Wedstrijd w : zichtbaar) llLijst.addView(wedstrijdKaart(w));
    }

    private View wedstrijdKaart(Wedstrijd w) {
        LinearLayout kaart = new LinearLayout(requireContext());
        kaart.setOrientation(LinearLayout.VERTICAL);
        kaart.setBackground(rounded(0xFFFFFFFF, 12));
        kaart.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(8));
        kaart.setLayoutParams(lp);

        if (!w.naam.isEmpty()) {
            TextView tvNaam = new TextView(requireContext());
            tvNaam.setText(w.naam);
            tvNaam.setTextSize(16);
            tvNaam.setTypeface(null, android.graphics.Typeface.BOLD);
            tvNaam.setTextColor(0xFF17231F);
            kaart.addView(tvNaam);
        }
        if (!w.organisatie.isEmpty()) {
            TextView tv = new TextView(requireContext());
            tv.setText(w.organisatie);
            tv.setTextSize(12);
            tv.setTextColor(0xFF66736A);
            kaart.addView(tv);
        }

        LinearLayout pills = new LinearLayout(requireContext());
        pills.setOrientation(LinearLayout.HORIZONTAL);
        pills.setPadding(0, dp(6), 0, dp(4));
        if (!w.startDatum.isEmpty()) pills.addView(pill(w.startDatum.equals(w.eindDatum) || w.eindDatum.isEmpty()
                ? w.startDatum : w.startDatum + " – " + w.eindDatum, 0xFF2E6B4F));
        if (!w.sport.isEmpty()) pills.addView(pill(w.sport, 0xFF2E6B4F));
        if (!w.niveau.isEmpty()) pills.addView(pill(w.niveau, 0xFF66736A));
        kaart.addView(pills);

        if (!w.locatie.isEmpty()) {
            TextView tv = new TextView(requireContext());
            tv.setText("📍 " + w.locatie);
            tv.setTextSize(12);
            tv.setTextColor(0xFF555555);
            kaart.addView(tv);
        }
        return kaart;
    }

    private TextView pill(String tekst, int kleur) {
        TextView tv = new TextView(requireContext());
        tv.setText(tekst);
        tv.setTextSize(11);
        tv.setTextColor(0xFFFFFFFF);
        tv.setBackground(rounded(kleur, 12));
        tv.setPadding(dp(8), dp(3), dp(8), dp(3));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(6), 0);
        tv.setLayoutParams(lp);
        return tv;
    }

    private Button filterBtn(String label, int mode) {
        Button b = new Button(requireContext());
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(13);
        return b;
    }

    private LinearLayout.LayoutParams filterLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        lp.setMargins(dp(2), 0, dp(2), 0);
        return lp;
    }

    private void updateFilterKnoppen() {
        int actief = 0xFF2E6B4F, inactief = 0xFFEAF2EC;
        int[] modes = {FILTER_VANDAAG, FILTER_7DAGEN, FILTER_ALLES};
        Button[] btns = {btnVandaag, btn7Dagen, btnAlles};
        for (int i = 0; i < btns.length; i++) {
            if (btns[i] == null) continue;
            boolean sel = filter == modes[i];
            btns[i].setBackgroundTintList(ColorStateList.valueOf(sel ? actief : inactief));
            btns[i].setTextColor(sel ? 0xFFFFFFFF : 0xFF2E6B4F);
        }
    }

    private android.graphics.drawable.GradientDrawable rounded(int color, int r) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(r));
        return d;
    }

    private LocalDate parseDatum(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return LocalDate.parse(s.substring(0, 10), DateTimeFormatter.ISO_LOCAL_DATE); } catch (Exception e) { return null; }
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    static class Wedstrijd {
        String naam = "", organisatie = "", locatie = "", sport = "", niveau = "", startDatum = "", eindDatum = "";
    }
}

