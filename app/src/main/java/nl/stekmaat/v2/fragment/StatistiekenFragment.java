package nl.stekmaat.v2.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import nl.stekmaat.v2.R;
import nl.stekmaat.v2.data.AppDatabase;
import nl.stekmaat.v2.data.SessieDao;

public class StatistiekenFragment extends Fragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistieken, container, false);
        laadStats(view);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) laadStats(getView());
    }

    private void laadStats(View view) {
        TextView tvTotaal        = view.findViewById(R.id.tv_totaal_vangsten);
        TextView tvZwaarste      = view.findViewById(R.id.tv_zwaarste_ooit);
        TextView tvGemiddeld     = view.findViewById(R.id.tv_gemiddeld_ooit);
        TextView tvTotaalGewicht = view.findViewById(R.id.tv_totaal_gewicht);
        TextView tvWateren       = view.findViewById(R.id.tv_aantal_wateren);
        TextView tvMeest         = view.findViewById(R.id.tv_meest_gevangen);
        TextView tvJaarLabel     = view.findViewById(R.id.tv_dit_jaar_label);
        TextView tvJaarVangsten  = view.findViewById(R.id.tv_jaar_vangsten);
        TextView tvJaarZwaarste  = view.findViewById(R.id.tv_jaar_zwaarste);

        int jaar = LocalDate.now().getYear();
        if (tvJaarLabel != null) tvJaarLabel.setText("DIT JAAR (" + jaar + ")");

        ExecutorService ex = Executors.newSingleThreadExecutor();
        ex.execute(() -> {
            SessieDao dao = AppDatabase.get(requireContext()).sessieDao();
            int totaalVissen    = dao.totaalVissen();
            int totaalSessies   = dao.totaalSessies();
            double zwaarste     = dao.zwaarste();
            double gemiddeld    = dao.gemiddeld();
            double totaalGewicht = dao.totaalGewicht();
            int wateren         = dao.aantalWateren();
            int jaarVissen      = dao.vissenDitJaar(String.valueOf(jaar));
            int jaarSessies     = dao.sessiesDitJaar(String.valueOf(jaar));
            double jaarZwaarste = dao.zwaarsteDitJaar(String.valueOf(jaar));

            // Meest gevangen vissoort uit vangst-teksten tellen
            List<String> vangstTeksten = dao.alleVangstTeksten();
            String meestGevangen = bepaalMeestGevangen(vangstTeksten);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (tvTotaal != null)
                        tvTotaal.setText(totaalVissen + " vis / " + totaalSessies + " sessies");
                    if (tvZwaarste != null)
                        tvZwaarste.setText(zwaarste > 0 ? String.format(Locale.getDefault(), "%.2f kg", zwaarste) : "-");
                    if (tvGemiddeld != null)
                        tvGemiddeld.setText(gemiddeld > 0 ? String.format(Locale.getDefault(), "%.2f kg", gemiddeld) : "-");
                    if (tvTotaalGewicht != null)
                        tvTotaalGewicht.setText(totaalGewicht > 0 ? String.format(Locale.getDefault(), "%.1f kg", totaalGewicht) : "-");
                    if (tvWateren != null)
                        tvWateren.setText(String.valueOf(wateren));
                    if (tvMeest != null)
                        tvMeest.setText(meestGevangen);
                    if (tvJaarVangsten != null)
                        tvJaarVangsten.setText(jaarVissen + " vis / " + jaarSessies + " sessies");
                    if (tvJaarZwaarste != null)
                        tvJaarZwaarste.setText(jaarZwaarste > 0 ? String.format(Locale.getDefault(), "%.2f kg", jaarZwaarste) : "-");
                });
            }
        });
        ex.shutdown();
    }

    private static final String[] SOORTEN = {
        "brasem", "karper", "voorn", "baars", "blankvoorn",
        "snoekbaars", "snoek", "pos", "zeelt", "kolblei", "winde"
    };

    private String bepaalMeestGevangen(List<String> teksten) {
        if (teksten == null || teksten.isEmpty()) return "-";
        Map<String, Integer> teller = new HashMap<>();
        for (String tekst : teksten) {
            String lower = tekst.toLowerCase(Locale.getDefault());
            for (String soort : SOORTEN) {
                if (lower.contains(soort)) {
                    teller.put(soort, teller.getOrDefault(soort, 0) + 1);
                }
            }
        }
        if (teller.isEmpty()) return "-";
        String beste = null;
        int max = 0;
        for (Map.Entry<String, Integer> e : teller.entrySet()) {
            if (e.getValue() > max) { max = e.getValue(); beste = e.getKey(); }
        }
        if (beste == null) return "-";
        // Eerste letter hoofdletter
        return beste.substring(0, 1).toUpperCase(Locale.getDefault()) + beste.substring(1);
    }
}

