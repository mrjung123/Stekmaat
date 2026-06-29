package nl.stekmaat.v2.fragment;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.Sessie;
import nl.stekmaat.v2.data.Viswater;

public class LogboekFragment extends Fragment {

    private static final String PREF_UI = "stekmaat_ui";
    private static final String PREF_WATER = "home_water";
    private static final String PREF_WEER_DAG = "weer_dag";
    private static final String PREF_DAGDEEL = "home_dagdeel";
    private static final String PREF_TECHNIEK = "vistechniek";
    private static final String PREF_EENHEID = "eenheid_gewicht";

    private RecyclerView rv;
    private TextView tvGeen;
    private EditText etZoek;
    private SessieAdapter adapter;
    private List<Sessie> sessies = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_logboek, container, false);

        rv = view.findViewById(R.id.rv_sessies);
        tvGeen = view.findViewById(R.id.tv_geen_sessies);
        etZoek = view.findViewById(R.id.et_zoek);

        adapter = new SessieAdapter(sessies, this::toonBewerkDialog, this::verwijderSessie);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(adapter);

        etZoek.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { laadSessies(s.toString()); }
            public void afterTextChanged(Editable s) {}
        });

        FloatingActionButton fab = view.findViewById(R.id.fab_toevoegen);
        fab.setOnClickListener(v -> toonSessieDialog(null));

        laadSessies("");
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        laadSessies(etZoek != null ? etZoek.getText().toString() : "");
    }

    private void laadSessies(String zoek) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            List<Sessie> lijst = zoek.isEmpty()
                    ? AppDatabase.get(requireContext()).sessieDao().getAll()
                    : AppDatabase.get(requireContext()).sessieDao().zoek(zoek);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    sessies.clear();
                    sessies.addAll(lijst);
                    adapter.notifyDataSetChanged();
                    boolean leeg = sessies.isEmpty();
                    tvGeen.setVisibility(leeg ? View.VISIBLE : View.GONE);
                    rv.setVisibility(leeg ? View.GONE : View.VISIBLE);
                });
            }
        });
        ex.shutdown();
    }

    private void toonSessieDialog(Sessie bewerken) {
        Context ctx = requireContext();
        ScrollView scroll = new ScrollView(ctx);
        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        int p = dp(ctx, 16);
        form.setPadding(p, p, p, p);
        scroll.addView(form);

        SharedPreferences prefs = ctx.getSharedPreferences(PREF_UI, 0);
        String standaardWater = prefs.getString(PREF_WATER, "");
        String standaardDatum = prefs.getString(PREF_WEER_DAG, "");
        if (standaardDatum == null || standaardDatum.isEmpty()) standaardDatum = LocalDate.now().toString();
        String standaardTechniek = prefs.getString(PREF_TECHNIEK, "feeder");
        String standaardDagdeel = prefs.getString(PREF_DAGDEEL, "Ochtend");
        String gewichtEenheid = prefs.getString(PREF_EENHEID, "kg");
        String standaardNotitie = "Techniek: " + ("stok".equals(standaardTechniek) ? "vaste stok" : "feeder")
                + ". Dagdeel: " + standaardDagdeel + ". ";

        // Datum: klikbaar veld dat een DatePickerDialog opent
        final String[] gekozenDatum = {bewerken == null || bewerken.datum == null || bewerken.datum.isEmpty() ? standaardDatum : bewerken.datum};
        TextView etDatum = new TextView(ctx);
        etDatum.setText(gekozenDatum[0]);
        etDatum.setTextSize(14);
        etDatum.setTextColor(0xFF17231F);
        etDatum.setPadding(dp(ctx, 12), dp(ctx, 12), dp(ctx, 12), dp(ctx, 12));
        etDatum.setBackground(datumVeldBg(ctx));
        etDatum.setClickable(true);
        etDatum.setFocusable(true);
        LinearLayout.LayoutParams datumLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        datumLp.setMargins(0, 0, 0, dp(ctx, 8));
        etDatum.setLayoutParams(datumLp);
        etDatum.setOnClickListener(vv -> {
            LocalDate d = LocalDate.parse(gekozenDatum[0]);
            new DatePickerDialog(ctx, (picker, y, m, day) -> {
                gekozenDatum[0] = String.format(Locale.ROOT, "%04d-%02d-%02d", y, m + 1, day);
                etDatum.setText(gekozenDatum[0]);
            }, d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth()).show();
        });

        EditText etWater = veld(ctx, "Water *", bewerken == null ? standaardWater : bewerken.water);
        EditText etAfstand = veld(ctx, "Afstand / clip", bewerken == null ? "bijv. 28m, clip 3 wraps" : bewerken.afstand);
        EditText etKorf = veld(ctx, "Korf / montage", bewerken == null ? "bijv. 30g inline flat" : bewerken.korf);
        EditText etAas = veld(ctx, "Aas", bewerken == null ? "bijv. maden + casters" : bewerken.aas);
        EditText etVangst = veld(ctx, "Vangst", bewerken == null ? "bijv. 5 brasem, 2 blankvoorn" : bewerken.vangst);
        EditText etAantal = veld(ctx, "Aantal vissen", bewerken == null ? "0" : String.valueOf(bewerken.aantalVissen));
        EditText etZwaarste = veld(ctx, "Zwaarste (" + gewichtEenheid + ")", bewerken == null ? "0.0" : formatGewichtInput(bewerken.zwaarsteVis, gewichtEenheid));
        EditText etBodem = veld(ctx, "Bodem", bewerken == null ? "bijv. harde klei, modder, grind" : bewerken.bodem);
        EditText etStek = veld(ctx, "Stek", bewerken == null ? "bijv. bij brug, talud, bocht" : bewerken.stek);
        EditText etWind = veld(ctx, "Wind op stek", bewerken == null ? "bijv. zijwind links, beschut" : bewerken.wind);
        EditText etNotitie = veld(ctx, "Notitie / volgende keer", bewerken == null ? standaardNotitie : bewerken.notitie);

        form.addView(label(ctx, "📅 Datum (tik om te kiezen)"));
        form.addView(etDatum);
        form.addView(label(ctx, "Water *"));
        form.addView(etWater);

        form.addView(label(ctx, "Afstand / clip"));
        form.addView(etAfstand);
        form.addView(chips(ctx, etAfstand, false, "12 m", "20 m", "28 m", "35 m", "overzijde"));

        form.addView(label(ctx, "Korf / montage"));
        form.addView(etKorf);
        form.addView(chips(ctx, etKorf, false, "25g open", "35g open", "40g plat", "method", "inline"));

        form.addView(label(ctx, "Aas"));
        form.addView(etAas);
        form.addView(chips(ctx, etAas, true, "maden", "casters", "mais", "worm", "pinkies"));
        form.addView(chips(ctx, etAas, true, "dubbele made", "caster+made", "mais+worm", "rode made"));

        form.addView(label(ctx, "Vangst"));
        form.addView(etVangst);
        form.addView(chips(ctx, etVangst, true, "geen beet", "voorn", "brasem", "goed gevangen"));
        form.addView(chips(ctx, etVangst, true, "kleine vis", "lijners", "voorzichtige tikken", "zuigende beet"));
        form.addView(chips(ctx, etVangst, true, "0-30 min", "30-60 min", "laatste uur", "na aaswissel"));

        form.addView(label(ctx, "Aantal vissen"));
        form.addView(etAantal);
        form.addView(label(ctx, "Zwaarste (kg)"));
        form.addView(etZwaarste);

        form.addView(label(ctx, "Bodem / diepte"));
        form.addView(etBodem);
        form.addView(chips(ctx, etBodem, false, "harde bodem", "modder", "talud", "mosselbank", "wier"));

        form.addView(label(ctx, "Stek"));
        form.addView(etStek);
        form.addView(chips(ctx, etStek, false, "overzijde", "kantlijn", "brug", "bocht", "luwte"));
        form.addView(chips(ctx, etStek, false, "kom", "taludrand", "parkeerplek dichtbij", "windkant"));

        form.addView(label(ctx, "Wind op stek"));
        form.addView(etWind);
        form.addView(chips(ctx, etWind, false, "wind in de rug", "wind op kop", "zijwind links", "zijwind rechts"));
        form.addView(chips(ctx, etWind, false, "luwe kant", "beschut", "top laag", "werpen lastig"));

        form.addView(label(ctx, "Notitie / volgende keer"));
        form.addView(etNotitie);
        form.addView(chips(ctx, etNotitie, true, "onderlijn 50 cm", "onderlijn 70 cm", "haak 14", "haak 16"));
        form.addView(chips(ctx, etNotitie, true, "volgende keer korter starten", "minder voer", "haakmaat aanpassen"));
        form.addView(chips(ctx, etNotitie, true, "brasemlijn bewaren", "voorn actief houden", "aas groter"));

        new AlertDialog.Builder(ctx)
                .setTitle(bewerken == null ? "Sessie loggen" : "Sessie bewerken")
                .setView(scroll)
                .setPositiveButton(bewerken == null ? "Opslaan" : "Bijwerken", (dialog, which) -> {
                    String water = etWater.getText().toString().trim();
                    if (water.isEmpty()) {
                        Toast.makeText(ctx, "Vul minimaal het water in", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Sessie s = bewerken == null ? new Sessie() : bewerken;
                    s.datum = gekozenDatum[0];
                    if (s.datum.isEmpty()) s.datum = LocalDate.now().toString();
                    s.water = water;
                    s.afstand = etAfstand.getText().toString().trim();
                    s.korf = etKorf.getText().toString().trim();
                    s.aas = etAas.getText().toString().trim();
                    s.vangst = etVangst.getText().toString().trim();
                    s.bodem = etBodem.getText().toString().trim();
                    s.stek = etStek.getText().toString().trim();
                    s.wind = etWind.getText().toString().trim();
                    s.notitie = etNotitie.getText().toString().trim();
                    try { s.aantalVissen = Integer.parseInt(etAantal.getText().toString().trim()); } catch (Exception e) { s.aantalVissen = 0; }
                    s.zwaarsteVis = parseGewichtNaarKg(etZwaarste.getText().toString(), gewichtEenheid);
                    slaOp(s);
                })
                .setNegativeButton("Annuleren", null)
                .show();
    }

    private void toonBewerkDialog(Sessie sessie) {
        toonSessieDialog(sessie);
    }

    // --- Helpers ---

    private android.graphics.drawable.GradientDrawable datumVeldBg(Context ctx) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFFF5FAF7);
        bg.setStroke(dp(ctx, 1), 0xFF2E6B4F);
        bg.setCornerRadius(dp(ctx, 6));
        return bg;
    }

    private EditText veld(Context ctx, String hint, String defaultText) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setText(defaultText == null ? "" : defaultText);
        et.setTextSize(14);
        et.setTextColor(0xFF17231F);
        et.setHintTextColor(0xFF999999);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(ctx, 8));
        et.setLayoutParams(lp);
        return et;
    }

    private TextView label(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(11);
        tv.setTextColor(0xFF2E6B4F);
        tv.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(ctx, 6), 0, dp(ctx, 2));
        tv.setLayoutParams(lp);
        return tv;
    }

    /** Row of tappable chips that append/set text on an EditText */
    private HorizontalScrollView chips(Context ctx, EditText target, boolean append, String... tags) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        hsv.addView(row);
        for (String tag : tags) {
            android.widget.Button chip = new android.widget.Button(ctx);
            chip.setText(tag);
            chip.setTextSize(11);
            chip.setTextColor(0xFF2E6B4F);
            chip.setAllCaps(false);
            chip.setBackground(chipDrawable(ctx));
            chip.setOnClickListener(v -> {
                String current = target.getText().toString().trim();
                if (append && !current.isEmpty()) {
                    target.setText(current + ", " + tag);
                } else {
                    target.setText(tag);
                }
                target.setSelection(target.getText().length());
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(ctx, 36));
            lp.setMargins(0, 0, dp(ctx, 6), 0);
            chip.setLayoutParams(lp);
            row.addView(chip);
        }
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, 0, 0, dp(ctx, 4));
        hsv.setLayoutParams(hlp);
        return hsv;
    }

    private android.graphics.drawable.GradientDrawable chipDrawable(Context ctx) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(0xFFE8F5EE);
        d.setCornerRadius(dp(ctx, 16));
        d.setStroke(dp(ctx, 1), 0xFFB0D4C0);
        return d;
    }

    private int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    private String formatGewichtInput(double kg, String eenheid) {
        if (kg <= 0) return "0.0";
        double waarde = "pond".equals(eenheid) ? kg * 2.20462 : kg;
        return String.format(Locale.getDefault(), "%.1f", waarde);
    }

    private double parseGewichtNaarKg(String tekst, String eenheid) {
        try {
            double waarde = Double.parseDouble(tekst.trim().replace(",", "."));
            return "pond".equals(eenheid) ? waarde / 2.20462 : waarde;
        } catch (Exception e) {
            return 0;
        }
    }

    private static String formatGewichtWeergave(Context ctx, double kg) {
        String eenheid = ctx.getSharedPreferences(PREF_UI, 0).getString(PREF_EENHEID, "kg");
        if ("pond".equals(eenheid)) {
            return String.format(Locale.getDefault(), "%.1f pond", kg * 2.20462);
        }
        return String.format(Locale.getDefault(), "%.1f kg", kg);
    }

    // --- Opslaan ---

    private void slaOp(Sessie s) {
        Context appContext = requireContext().getApplicationContext();
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            vulWaterCoords(appContext, s);
            if (s.id > 0) {
                AppDatabase.get(appContext).sessieDao().update(s);
            } else {
                AppDatabase.get(appContext).sessieDao().insert(s);
            }
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), s.id > 0 ? "Sessie bijgewerkt!" : "Sessie opgeslagen!", Toast.LENGTH_SHORT).show();
                    laadSessies("");
                });
            }
        });
        ex.shutdown();
    }

    private void vulWaterCoords(Context appContext, Sessie s) {
        try {
            List<Viswater> wateren = AppDatabase.get(appContext).viswaterDao().getAll();
            for (Viswater water : wateren) {
                if (water.naam != null && water.naam.equals(s.water)) {
                    s.lat = water.lat;
                    s.lon = water.lon;
                    return;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void verwijderSessie(Sessie s) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Sessie verwijderen?")
                .setMessage(s.datum + " · " + s.water)
                .setPositiveButton("Verwijderen", (d, w) -> {
                    ExecutorService ex = Executors.newSingleThreadExecutor();
                    ex.execute(() -> {
                        AppDatabase.get(requireContext()).sessieDao().delete(s);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> laadSessies(""));
                        }
                    });
                    ex.shutdown();
                })
                .setNegativeButton("Annuleren", null)
                .show();
    }

    // --- Adapter ---

    static class SessieAdapter extends RecyclerView.Adapter<SessieAdapter.VH> {
        private final List<Sessie> lijst;
        private final OnBewerk bewerkListener;
        private final OnVerwijder verwijderListener;

        interface OnVerwijder { void onVerwijder(Sessie s); }
        interface OnBewerk { void onBewerk(Sessie s); }

        SessieAdapter(List<Sessie> lijst, OnBewerk bewerkListener, OnVerwijder verwijderListener) {
            this.lijst = lijst;
            this.bewerkListener = bewerkListener;
            this.verwijderListener = verwijderListener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sessie, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Sessie s = lijst.get(pos);
            h.tvAantal.setText(String.valueOf(s.aantalVissen));
            h.tvWater.setText(s.water);
            h.tvVangst.setText(s.vangst == null || s.vangst.isEmpty() ? "Geen vangst genoteerd" : s.vangst);
            h.tvAas.setText(s.aas == null || s.aas.isEmpty() ? "" : "🪱 " + s.aas);
            h.tvDatum.setText(s.datum);
            h.tvZwaarste.setText(s.zwaarsteVis > 0
                    ? formatGewichtWeergave(h.itemView.getContext(), s.zwaarsteVis) : "");
            h.btnBewerk.setOnClickListener(v -> bewerkListener.onBewerk(s));
            h.btnVerwijder.setOnClickListener(v -> verwijderListener.onVerwijder(s));
            h.itemView.setOnClickListener(v -> bewerkListener.onBewerk(s));
            h.itemView.setOnLongClickListener(v -> { verwijderListener.onVerwijder(s); return true; });
        }

        @Override
        public int getItemCount() { return lijst.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvAantal, tvWater, tvVangst, tvAas, tvDatum, tvZwaarste, btnBewerk, btnVerwijder;
            VH(View v) {
                super(v);
                tvAantal = v.findViewById(R.id.tv_aantal);
                tvWater = v.findViewById(R.id.tv_water);
                tvVangst = v.findViewById(R.id.tv_vangst);
                tvAas = v.findViewById(R.id.tv_aas);
                tvDatum = v.findViewById(R.id.tv_datum);
                tvZwaarste = v.findViewById(R.id.tv_zwaarste);
                btnBewerk = v.findViewById(R.id.btn_bewerk);
                btnVerwijder = v.findViewById(R.id.btn_verwijder);
            }
        }
    }
}

