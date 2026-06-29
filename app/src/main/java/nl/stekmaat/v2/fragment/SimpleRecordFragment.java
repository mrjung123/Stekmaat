package nl.stekmaat.v2.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Herbruikbaar fragment voor Stekken, Voerrecepten en Materiaal.
 * Subklassen geven sleutel, titel, velden en preset-chips op.
 */
public abstract class SimpleRecordFragment extends Fragment {

    protected abstract String prefsSleutel();
    protected abstract String schermTitel();
    protected abstract String schermIntro();
    protected abstract VeldDef[] velden();

    private LinearLayout llRecords;
    private TextView tvAantal;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Context ctx = requireContext();
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF0F5F2);

        // Header
        LinearLayout header = new LinearLayout(ctx);
        header.setBackgroundColor(0xFF2E6B4F);
        header.setPadding(dp(16), dp(16), dp(16), dp(16));
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        Button btnTerug = new Button(ctx);
        btnTerug.setText("←");
        btnTerug.setTextColor(0xFFFFFFFF);
        btnTerug.setTextSize(18);
        btnTerug.setBackground(null);
        btnTerug.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        header.addView(btnTerug, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView tvTitel = new TextView(ctx);
        tvTitel.setText(schermTitel());
        tvTitel.setTextColor(0xFFFFFFFF);
        tvTitel.setTextSize(20);
        tvTitel.setTypeface(null, Typeface.BOLD);
        tvTitel.setPadding(dp(8), 0, 0, 0);
        header.addView(tvTitel);
        root.addView(header);

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout content = new LinearLayout(ctx);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12), dp(12), dp(12), dp(80));
        scroll.addView(content);

        // Intro
        TextView tvIntro = new TextView(ctx);
        tvIntro.setText(schermIntro());
        tvIntro.setTextSize(13);
        tvIntro.setTextColor(0xFF66736A);
        tvIntro.setPadding(0, 0, 0, dp(12));
        content.addView(tvIntro);

        // Toevoegen knop
        Button btnToevoegen = new Button(ctx);
        btnToevoegen.setText("+ Toevoegen");
        btnToevoegen.setTextColor(0xFFFFFFFF);
        btnToevoegen.setAllCaps(false);
        btnToevoegen.setBackground(rounded(0xFF2E6B4F, 24));
        btnToevoegen.setOnClickListener(v -> toonFormulier());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        btnLp.setMargins(0, 0, 0, dp(12));
        btnToevoegen.setLayoutParams(btnLp);
        content.addView(btnToevoegen);

        // Teller
        tvAantal = new TextView(ctx);
        tvAantal.setTextSize(12);
        tvAantal.setTextColor(0xFF66736A);
        tvAantal.setPadding(0, 0, 0, dp(8));
        content.addView(tvAantal);

        // Lijst
        llRecords = new LinearLayout(ctx);
        llRecords.setOrientation(LinearLayout.VERTICAL);
        content.addView(llRecords);

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        laadRecords();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        laadRecords();
    }

    private void laadRecords() {
        if (llRecords == null) return;
        llRecords.removeAllViews();
        List<JSONObject> records = laadUitPrefs();
        if (tvAantal != null) tvAantal.setText(records.size() + " opgeslagen");
        if (records.isEmpty()) {
            TextView tv = new TextView(requireContext());
            tv.setText("Nog niets opgeslagen. Tik op '+ Toevoegen'.");
            tv.setTextSize(13);
            tv.setTextColor(0xFF66736A);
            tv.setPadding(dp(4), dp(4), dp(4), dp(4));
            llRecords.addView(tv);
            return;
        }
        for (int i = 0; i < records.size(); i++) {
            final int idx = i;
            JSONObject obj = records.get(i);
            llRecords.addView(bouwKaart(obj, () -> toonFormulier(obj, idx), () -> verwijder(idx)));
        }
    }

    private View bouwKaart(JSONObject obj, Runnable onBewerk, Runnable onVerwijder) {
        LinearLayout kaart = new LinearLayout(requireContext());
        kaart.setOrientation(LinearLayout.VERTICAL);
        kaart.setBackground(rounded(0xFFFFFFFF, 12));
        kaart.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(8));
        kaart.setLayoutParams(lp);

        for (VeldDef veld : velden()) {
            String waarde = obj.optString(veld.sleutel, "");
            if (waarde.isEmpty()) continue;
            LinearLayout rij = new LinearLayout(requireContext());
            rij.setOrientation(LinearLayout.HORIZONTAL);
            rij.setPadding(0, dp(2), 0, dp(2));

            TextView tvLabel = new TextView(requireContext());
            tvLabel.setText(veld.label + ": ");
            tvLabel.setTextSize(12);
            tvLabel.setTypeface(null, Typeface.BOLD);
            tvLabel.setTextColor(0xFF2E6B4F);
            tvLabel.setMinWidth(dp(90));

            TextView tvWaarde = new TextView(requireContext());
            tvWaarde.setText(waarde);
            tvWaarde.setTextSize(13);
            tvWaarde.setTextColor(0xFF17231F);
            tvWaarde.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            rij.addView(tvLabel);
            rij.addView(tvWaarde);
            kaart.addView(rij);
        }

        LinearLayout acties = new LinearLayout(requireContext());
        acties.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actiesLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        actiesLp.setMargins(0, dp(6), 0, 0);
        acties.setLayoutParams(actiesLp);

        Button bewerkBtn = new Button(requireContext());
        bewerkBtn.setText("Bewerken");
        bewerkBtn.setTextColor(0xFF2E6B4F);
        bewerkBtn.setAllCaps(false);
        bewerkBtn.setTextSize(12);
        bewerkBtn.setBackground(rounded(0xFFEAF2EC, 20));
        bewerkBtn.setOnClickListener(v -> onBewerk.run());
        LinearLayout.LayoutParams bewerkLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(36));
        bewerkLp.setMargins(0, 0, dp(8), 0);
        bewerkBtn.setLayoutParams(bewerkLp);
        acties.addView(bewerkBtn);

        Button verwijderBtn = new Button(requireContext());
        verwijderBtn.setText("Verwijderen");
        verwijderBtn.setTextColor(0xFF2E6B4F);
        verwijderBtn.setAllCaps(false);
        verwijderBtn.setTextSize(12);
        verwijderBtn.setBackground(rounded(0xFFEAF2EC, 20));
        verwijderBtn.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Verwijderen?")
                .setPositiveButton("Verwijderen", (d, w) -> { onVerwijder.run(); laadRecords(); })
                .setNegativeButton("Annuleren", null)
                .show());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(36));
        verwijderBtn.setLayoutParams(btnLp);
        acties.addView(verwijderBtn);
        kaart.addView(acties);
        return kaart;
    }

    private void toonFormulier() {
        toonFormulier(null, -1);
    }

    private void toonFormulier(JSONObject bestaand, int index) {
        Context ctx = requireContext();
        ScrollView scroll = new ScrollView(ctx);
        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(16), dp(16), dp(16));
        scroll.addView(form);

        List<EditText> inputs = new ArrayList<>();
        for (VeldDef veld : velden()) {
            TextView lbl = new TextView(ctx);
            lbl.setText(veld.label);
            lbl.setTextSize(11);
            lbl.setTextColor(0xFF2E6B4F);
            lbl.setTypeface(null, Typeface.BOLD);
            LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lblLp.setMargins(0, dp(6), 0, dp(2));
            lbl.setLayoutParams(lblLp);
            form.addView(lbl);

            EditText et = new EditText(ctx);
            et.setHint(veld.hint);
            et.setTextSize(14);
            et.setTextColor(0xFF17231F);
            if (veld.multiline) et.setMinLines(2);
            LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            etLp.setMargins(0, 0, 0, dp(4));
            et.setLayoutParams(etLp);
            if (bestaand != null) et.setText(bestaand.optString(veld.sleutel, ""));
            form.addView(et);
            inputs.add(et);

            // Preset chips
            if (veld.chips != null && veld.chips.length > 0) {
                form.addView(chipsRij(ctx, et, veld.appendChips, veld.chips));
            }
        }

        new AlertDialog.Builder(ctx)
                .setTitle(bestaand == null ? schermTitel() + " toevoegen" : schermTitel() + " bewerken")
                .setView(scroll)
                .setPositiveButton("Opslaan", (dialog, which) -> {
                    VeldDef[] veldDefs = velden();
                    JSONObject obj = new JSONObject();
                    boolean heeftWaarde = false;
                    try {
                        for (int i = 0; i < veldDefs.length; i++) {
                            String waarde = inputs.get(i).getText().toString().trim();
                            obj.put(veldDefs[i].sleutel, waarde);
                            if (!waarde.isEmpty()) heeftWaarde = true;
                        }
                    } catch (Exception ignored) {}
                    if (!heeftWaarde) {
                        Toast.makeText(ctx, "Vul minimaal één veld in", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    slaOp(obj, index);
                })
                .setNegativeButton("Annuleren", null)
                .show();
    }

    private HorizontalScrollView chipsRij(Context ctx, EditText target, boolean append, String[] tags) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        hsv.addView(row);
        for (String tag : tags) {
            Button chip = new Button(ctx);
            chip.setText(tag);
            chip.setTextSize(11);
            chip.setTextColor(0xFF2E6B4F);
            chip.setAllCaps(false);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(0xFFE8F5EE);
            bg.setCornerRadius(dp(14));
            bg.setStroke(dp(1), 0xFFB0D4C0);
            chip.setBackground(bg);
            chip.setOnClickListener(v -> {
                String cur = target.getText().toString().trim();
                if (append && !cur.isEmpty()) target.setText(cur + ", " + tag);
                else target.setText(tag);
                target.setSelection(target.getText().length());
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(34));
            lp.setMargins(0, 0, dp(6), 0);
            chip.setLayoutParams(lp);
            row.addView(chip);
        }
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, 0, 0, dp(4));
        hsv.setLayoutParams(hlp);
        return hsv;
    }

    private void slaOp(JSONObject obj, int index) {
        List<JSONObject> records = laadUitPrefs();
        if (index >= 0 && index < records.size()) records.set(index, obj);
        else records.add(obj);
        slaOpInPrefs(records);
        Toast.makeText(requireContext(), "Opgeslagen!", Toast.LENGTH_SHORT).show();
        laadRecords();
    }

    private void verwijder(int index) {
        List<JSONObject> records = laadUitPrefs();
        if (index >= 0 && index < records.size()) records.remove(index);
        slaOpInPrefs(records);
    }

    private List<JSONObject> laadUitPrefs() {
        List<JSONObject> lijst = new ArrayList<>();
        String json = prefs().getString(prefsSleutel(), "[]");
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) lijst.add(arr.getJSONObject(i));
        } catch (Exception ignored) {}
        return lijst;
    }

    private void slaOpInPrefs(List<JSONObject> records) {
        JSONArray arr = new JSONArray();
        for (JSONObject obj : records) arr.put(obj);
        prefs().edit().putString(prefsSleutel(), arr.toString()).apply();
    }

    private SharedPreferences prefs() {
        return requireContext().getSharedPreferences("stekmaat_records", Context.MODE_PRIVATE);
    }

    private android.graphics.drawable.GradientDrawable rounded(int color, int r) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(r));
        return d;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    // --- VeldDef helper ---

    protected static class VeldDef {
        final String sleutel, label, hint;
        final boolean multiline, appendChips;
        final String[] chips;

        VeldDef(String sleutel, String label, String hint, boolean multiline, boolean appendChips, String... chips) {
            this.sleutel = sleutel;
            this.label = label;
            this.hint = hint;
            this.multiline = multiline;
            this.appendChips = appendChips;
            this.chips = chips;
        }
    }
}

