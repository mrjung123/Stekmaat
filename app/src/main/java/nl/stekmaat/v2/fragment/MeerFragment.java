package nl.stekmaat.v2.fragment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.Sessie;

public class MeerFragment extends Fragment {

    private static final String PREF_UI       = "stekmaat_ui";
    private static final String PREF_EENHEID  = "eenheid_gewicht";
    private static final String PREF_AFSTAND  = "eenheid_afstand";
    private static final String PREF_MELDINGEN = "meldingen";

    private TextView tvEenheidWaarde, tvAfstandWaarde, tvMeldingenWaarde;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meer, container, false);

        tvEenheidWaarde   = view.findViewById(R.id.tv_eenheid_waarde);
        tvAfstandWaarde   = view.findViewById(R.id.tv_afstand_waarde);
        tvMeldingenWaarde = view.findViewById(R.id.tv_meldingen_waarde);

        updateInstellingenLabels();

        // Gereedschappen
        view.findViewById(R.id.item_wedstrijden).setOnClickListener(v -> openFragment(new WedstrijdenFragment()));
        view.findViewById(R.id.item_stekken).setOnClickListener(v -> openFragment(new StekkenFragment()));
        view.findViewById(R.id.item_recepten).setOnClickListener(v -> openFragment(new VoerreceptenFragment()));
        view.findViewById(R.id.item_materiaal).setOnClickListener(v -> openFragment(new MateriaalFragment()));
        view.findViewById(R.id.item_timer).setOnClickListener(v -> openFragment(new StekTimerFragment()));
        view.findViewById(R.id.item_encyclopedie).setOnClickListener(v -> openFragment(new VisEncyclopedieFragment()));
        view.findViewById(R.id.item_viswateren).setOnClickListener(v -> openFragment(new ViswaterenFragment()));

        // Instellingen
        view.findViewById(R.id.item_eenheden).setOnClickListener(v -> kiesEenheid());
        view.findViewById(R.id.item_afstand).setOnClickListener(v -> kiesAfstand());
        view.findViewById(R.id.item_meldingen).setOnClickListener(v -> toggleMeldingen());

        // Persoonlijk
        view.findViewById(R.id.item_profiel).setOnClickListener(v -> toonVisserprofiel());
        view.findViewById(R.id.item_export).setOnClickListener(v -> exporteerCsv());

        // Beheer
        /* Oude Over-dialog vervangen door toonOverDialog().
        view.findViewById(R.id.item_over).setOnClickListener(v ->
            new AlertDialog.Builder(requireContext())
                .setTitle("Over StekMaat")
                .setMessage("StekMaat · Versie 2.0\n\nJouw persoonlijke visvriend voor feeder én vaste stok.\n" +
                    "Gebouwd met Open-Meteo, OSMDroid en Sportvisunie API.\n\n" +
                    "Gratis · Geen account nodig · Alles lokaal opgeslagen.")
                .setPositiveButton("OK", null)
                .show()); */

        view.findViewById(R.id.item_over).setOnClickListener(v -> toonOverDialog());

        view.findViewById(R.id.item_data).setOnClickListener(v ->
            new AlertDialog.Builder(requireContext())
                .setTitle("Alle gegevens verwijderen?")
                .setMessage("Dit verwijdert alle sessies en logboekgegevens. Viswateren blijven bewaard. Dit kan niet ongedaan worden gemaakt.")
                .setPositiveButton("Verwijderen", (d, w) -> verwijderData())
                .setNegativeButton("Annuleren", null)
                .show());

        return view;
    }

    private void exporteerCsv() {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            try {
                AppDatabase db = AppDatabase.get(requireContext());
                List<Sessie> sessies = db.sessieDao().getAll();

                if (sessies == null || sessies.isEmpty()) {
                    requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Geen sessies om te exporteren", Toast.LENGTH_SHORT).show());
                    return;
                }

                // Bestandsnaam met datum
                String datumStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                File dir = requireContext().getExternalFilesDir(null);
                if (dir != null && !dir.exists()) dir.mkdirs();
                File csvFile = new File(dir, "stekmaat_export_" + datumStr + ".csv");

                // CSV schrijven
                try (FileWriter fw = new FileWriter(csvFile)) {
                    // Header
                    fw.write("datum,water,afstand,korf,aas,vangst,aantalVissen,zwaarsteVis,bodem,stek,wind,notitie\n");
                    for (Sessie s : sessies) {
                        fw.write(escapeCsv(s.datum) + ",");
                        fw.write(escapeCsv(s.water) + ",");
                        fw.write(escapeCsv(s.afstand) + ",");
                        fw.write(escapeCsv(s.korf) + ",");
                        fw.write(escapeCsv(s.aas) + ",");
                        fw.write(escapeCsv(s.vangst) + ",");
                        fw.write(s.aantalVissen + ",");
                        fw.write(s.zwaarsteVis + ",");
                        fw.write(escapeCsv(s.bodem) + ",");
                        fw.write(escapeCsv(s.stek) + ",");
                        fw.write(escapeCsv(s.wind) + ",");
                        fw.write(escapeCsv(s.notitie) + "\n");
                    }
                }

                // Delen via FileProvider
                Uri uri = FileProvider.getUriForFile(
                        requireContext(),
                        "nl.stekmaat.v2.fileprovider",
                        csvFile);

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/csv");
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "StekMaat export " + datumStr);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                requireActivity().runOnUiThread(() -> {
                    startActivity(Intent.createChooser(shareIntent, "Exporteer naar CSV"));
                });

            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                    Toast.makeText(getContext(), "Export mislukt: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
        ex.shutdown();
    }

    /** Pakt een waarde in aanhalingstekens en escapet interne aanhalingstekens. */
    private String escapeCsv(String waarde) {
        if (waarde == null || waarde.isEmpty()) return "";
        // Als de waarde komma's, aanhalingstekens of newlines bevat, omring met quotes
        if (waarde.contains(",") || waarde.contains("\"") || waarde.contains("\n")) {
            return "\"" + waarde.replace("\"", "\"\"") + "\"";
        }
        return waarde;
    }

    private static final String PREF_NAAM     = "visserprofiel_naam";
    private static final String PREF_CLUB     = "visserprofiel_club";
    private static final String PREF_LICENTIE = "visserprofiel_licentie";
    private static final String PREF_THUISWATER = "visserprofiel_thuiswater";

    private void toonVisserprofiel() {
        android.content.SharedPreferences prefs = requireContext().getSharedPreferences(PREF_UI, 0);
        android.widget.LinearLayout form = new android.widget.LinearLayout(requireContext());
        form.setOrientation(android.widget.LinearLayout.VERTICAL);
        int p = Math.round(16 * requireContext().getResources().getDisplayMetrics().density);
        form.setPadding(p, p, p, p);

        android.widget.EditText etNaam = new android.widget.EditText(requireContext());
        etNaam.setHint("Jouw naam");
        etNaam.setText(prefs.getString(PREF_NAAM, ""));
        etNaam.setTextSize(14);

        android.widget.EditText etClub = new android.widget.EditText(requireContext());
        etClub.setHint("Visclub (optioneel)");
        etClub.setText(prefs.getString(PREF_CLUB, ""));
        etClub.setTextSize(14);

        android.widget.EditText etLicentie = new android.widget.EditText(requireContext());
        etLicentie.setHint("VISpas / licentienummer");
        etLicentie.setText(prefs.getString(PREF_LICENTIE, ""));
        etLicentie.setTextSize(14);

        android.widget.EditText etThuiswater = new android.widget.EditText(requireContext());
        etThuiswater.setHint("Thuiswater (favoriete plek)");
        etThuiswater.setText(prefs.getString(PREF_THUISWATER, ""));
        etThuiswater.setTextSize(14);

        form.addView(profielLabel("Naam"));
        form.addView(etNaam);
        form.addView(profielLabel("Visclub"));
        form.addView(etClub);
        form.addView(profielLabel("VISpas / licentie"));
        form.addView(etLicentie);
        form.addView(profielLabel("Thuiswater"));
        form.addView(etThuiswater);

        new AlertDialog.Builder(requireContext())
            .setTitle("👤 Mijn vissersprofiel")
            .setView(form)
            .setPositiveButton("Opslaan", (d, w) -> {
                prefs.edit()
                    .putString(PREF_NAAM, etNaam.getText().toString().trim())
                    .putString(PREF_CLUB, etClub.getText().toString().trim())
                    .putString(PREF_LICENTIE, etLicentie.getText().toString().trim())
                    .putString(PREF_THUISWATER, etThuiswater.getText().toString().trim())
                    .apply();
                Toast.makeText(getContext(), "Profiel opgeslagen", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Annuleren", null)
            .show();
    }

    private android.widget.TextView profielLabel(String tekst) {
        android.widget.TextView tv = new android.widget.TextView(requireContext());
        tv.setText(tekst);
        tv.setTextSize(11);
        tv.setTextColor(0xFF2E6B4F);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        int marge = Math.round(4 * requireContext().getResources().getDisplayMetrics().density);
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, marge * 2, 0, marge / 2);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void updateInstellingenLabels() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_UI, 0);
        tvEenheidWaarde.setText(prefs.getString(PREF_EENHEID, "kg"));
        tvAfstandWaarde.setText(prefs.getString(PREF_AFSTAND, "meter"));
        tvMeldingenWaarde.setText(prefs.getString(PREF_MELDINGEN, "Aan"));
    }

    private void toonOverDialog() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Over StekMaat")
            .setMessage("StekMaat\n\nJouw persoonlijke vismaat voor feedervissen en vaste stok.\n\n" +
                "Kies je water, weer-dag en dagdeel. Home en Weer gebruiken dezelfde selectie.\n\n" +
                "Geen account nodig. Je gegevens blijven lokaal opgeslagen.")
            .setPositiveButton("OK", null)
            .show();
    }

    private void kiesEenheid() {
        String huidig = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_EENHEID, "kg");
        new AlertDialog.Builder(requireContext())
            .setTitle("Gewichtseenheid")
            .setSingleChoiceItems(new String[]{"Kilogram (kg)", "Pond (lb)"}, huidig.equals("kg") ? 0 : 1, (d, which) -> {
                String keuze = which == 0 ? "kg" : "pond";
                requireContext().getSharedPreferences(PREF_UI, 0).edit().putString(PREF_EENHEID, keuze).apply();
                tvEenheidWaarde.setText(keuze);
                d.dismiss();
            })
            .setNegativeButton("Annuleren", null)
            .show();
    }

    private void kiesAfstand() {
        String huidig = requireContext().getSharedPreferences(PREF_UI, 0).getString(PREF_AFSTAND, "meter");
        new AlertDialog.Builder(requireContext())
            .setTitle("Afstandseenheid")
            .setSingleChoiceItems(new String[]{"Meter", "Wraps"}, huidig.equals("meter") ? 0 : 1, (d, which) -> {
                String keuze = which == 0 ? "meter" : "wraps";
                requireContext().getSharedPreferences(PREF_UI, 0).edit().putString(PREF_AFSTAND, keuze).apply();
                tvAfstandWaarde.setText(keuze);
                d.dismiss();
            })
            .setNegativeButton("Annuleren", null)
            .show();
    }

    private void toggleMeldingen() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_UI, 0);
        String huidig = prefs.getString(PREF_MELDINGEN, "Aan");
        String nieuw = huidig.equals("Aan") ? "Uit" : "Aan";
        prefs.edit().putString(PREF_MELDINGEN, nieuw).apply();
        tvMeldingenWaarde.setText(nieuw);
        Toast.makeText(getContext(), "Wedstrijdmeldingen: " + nieuw, Toast.LENGTH_SHORT).show();
    }

    private void verwijderData() {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            AppDatabase db = AppDatabase.get(requireContext());
            db.sessieDao().deleteAll();
            db.vangstDao().deleteAll();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() ->
                    Toast.makeText(getContext(), "Alle sessie- en vangstgegevens verwijderd.", Toast.LENGTH_LONG).show());
            }
        });
        ex.shutdown();
    }

    private void openFragment(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
            .commit();
    }
}

