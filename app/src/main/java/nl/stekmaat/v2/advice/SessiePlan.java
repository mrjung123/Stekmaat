package nl.stekmaat.v2.advice;

import java.util.Locale;

import nl.stekmaat.v2.data.Viswater;
import nl.stekmaat.v2.weather.WeatherService;

public class SessiePlan {

    public final String samenvatting;
    public final String startAfstand;
    public final String tweedeLijn;
    public final String clip;
    public final String timing;
    public final String rig;
    public final String korfSet;
    public final String hooklength;
    public final String bait;
    public final String doelvis;
    public final String eersteUur;
    public final String voeropbouw;
    public final String brasemAanpak;
    public final String voornAanpak;
    public final String ritme;
    public final String planB;
    public final String checklist;

    private SessiePlan(Builder b) {
        this.samenvatting = b.samenvatting;
        this.startAfstand = b.startAfstand;
        this.tweedeLijn = b.tweedeLijn;
        this.clip = b.clip;
        this.timing = b.timing;
        this.rig = b.rig;
        this.korfSet = b.korfSet;
        this.hooklength = b.hooklength;
        this.bait = b.bait;
        this.doelvis = b.doelvis;
        this.eersteUur = b.eersteUur;
        this.voeropbouw = b.voeropbouw;
        this.brasemAanpak = b.brasemAanpak;
        this.voornAanpak = b.voornAanpak;
        this.ritme = b.ritme;
        this.planB = b.planB;
        this.checklist = b.checklist;
    }

    // Backward-compatible variant zonder techniek
    public static SessiePlan maak(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        return maak(water, weer, dagdeel, "feeder");
    }

    public static SessiePlan maak(Viswater water, WeatherService.WeatherResult weer, String dagdeel, String techniek) {
        if ("stok".equals(techniek)) {
            return maakStok(water, weer, dagdeel);
        }
        return maakFeeder(water, weer, dagdeel);
    }

    // ===== FEEDER PLAN (originele logica) =====

    private static SessiePlan maakFeeder(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        Builder b = new Builder();
        String type = water != null ? water.type.toLowerCase(Locale.ROOT) : "kanaal";
        double temp = weer != null ? weer.tempNu : 15;
        double wind = weer != null ? weer.windNu : 10;
        String korf = water != null && !water.korf.isEmpty() ? water.korf : "25-40g";
        String naam = water != null ? water.naam : "dit water";

        // Afstanden
        if (type.contains("rivier")) {
            b.startAfstand = "15-25m (inwaarts)";
            b.tweedeLijn = "25-35m (dieper/verder)";
            b.doelvis = "Brasem, karper, winde, barbeel";
        } else if (type.contains("plas") || type.contains("put") || type.contains("meer")) {
            b.startAfstand = "25-40m";
            b.tweedeLijn = "15-20m (korter als stilte)";
            b.doelvis = "Karper, brasem, snoekbaars";
        } else {
            b.startAfstand = "25-35m (overkant/talud)";
            b.tweedeLijn = "15-20m (korter bij stilte)";
            b.doelvis = "Brasem, blankvoorn, baars, kolblei";
        }

        // Clip
        b.clip = "Clip markeren op haspel. Controleer elke cast op zijwind.";

        // Rig
        if (wind > 20 || type.contains("rivier")) {
            b.rig = "Inline flat method (stabiel in stroming/wind). Alternatief: helicopter rig.";
        } else if (type.contains("plas") || type.contains("put")) {
            b.rig = "Helicopter rig of paternoster. In-line flat bij golfslag.";
        } else {
            b.rig = "Standaard paternoster. Bij wind: inline flat method.";
        }

        // Korfset
        if (wind > 20) {
            b.korfSet = korf + " (basis) → verhoog 10-20g bij wind. Method feeder als alternatief.";
        } else {
            b.korfSet = korf + " (start) → wissel naar zwaarder bij moeilijke cast of drift.";
        }

        // Hooklength
        if (temp < 8) {
            b.hooklength = "15-20cm, maat 18-20 haak, fijn fluorocarbon 0.10-0.12mm. Kleine aasjes.";
        } else if (temp > 20) {
            b.hooklength = "30-40cm, maat 16-18 haak. Langere onderlijnen bij warme condities.";
        } else {
            b.hooklength = "20-30cm, maat 14-16 haak, 0.12-0.16mm nylon of FC.";
        }

        // Bait
        String basisbait = water != null && !water.aas.isEmpty() ? water.aas : "maden, casters, mais";
        if (temp < 10) {
            b.bait = basisbait + "\nVoer: klein en fijn. Groundbait droog en licht. Weinig voer per cast.";
        } else {
            b.bait = basisbait + "\nVoer: gevuld vuistje per cast. Groundbait vochtig gemengd. Voer hetzelfde aas als haak.";
        }

        // Timing
        switch (dagdeel) {
            case "Ochtend": b.timing = "Eerste uur intensief vissen. Voer elke 10 min."; break;
            case "Avond": b.timing = "Start met voerboost. Bouw 30 min op, dan onderhoud."; break;
            default: b.timing = "Geleidelijk opbouwen. Voer elke 15-20 min."; break;
        }

        // Eerste uur
        b.eersteUur = "Cast 1: controleer bodem (peil met lood). Cast 2-5: voer opbouwen op één punt. "
                + "Na 20 min: eerste beet verwachten. Wissel haak-aas als na 30 min geen actie.";

        // Voeropbouw
        b.voeropbouw = "Start: 6-8 volle kasten om stek te laden. Onderhoud: elke cast 1 volle korf. "
                + "Bij beten: onderhoud ritme. Bij stilte: rust 5 min dan verse cast.";

        // Brasem
        b.brasemAanpak = "Brasem: traag bijten, lang houden tot lijn strak staat. "
                + "Korf zwaar genoeg dat hij niet beweegt. Haak mais of rood maden. Voer: donkere groundbait + casters.";

        // Voorn
        b.voornAanpak = "Blankvoorn/kolblei: snelle tipbewegingen. Fijne aanpak (maat 18-20). "
                + "Rood maden of pinkies op haak. Voer: licht en fijn, niet te veel.";

        // Ritme
        b.ritme = "Houd een constante castritmiek aan: elke 10-15 min als geen beet. "
                + "Na beet: direct opnieuw casten. Voer = beet = voer.";

        // Plan B
        if (type.contains("kanaal") || type.contains("vaart")) {
            b.planB = "Geen beten op overkant: vis 5m dichter bij. Nog steeds niets: probeer kantlijn 2m van oever.";
        } else {
            b.planB = "Geen beten: probeer andere afstand (5m minder). Wissel van aas. Probeer worm als niets werkt.";
        }

        // Samenvatting
        b.samenvatting = naam + " · " + dagdeel + " · " + (int) temp + "°C · wind " + (int) wind + " km/u";

        // Checklist
        b.checklist = "✓ Hengel gemonteerd en tip gecontroleerd\n"
                + "✓ Korf(ven) geselecteerd en lood gecontroleerd\n"
                + "✓ Haak scherp, onderlijn gecontroleerd\n"
                + "✓ Aas vers en voldoende\n"
                + "✓ Groundbait gemengd (30 min van tevoren)\n"
                + "✓ Clip gezet / afstand gemeten\n"
                + "✓ Bankstick en beetmelder klaar\n"
                + "✓ Schepnet bereikbaar\n"
                + "✓ VISpas bij de hand";

        return new SessiePlan(b);
    }

    // ===== VASTE STOK PLAN =====

    private static SessiePlan maakStok(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        Builder b = new Builder();
        double temp = weer != null ? weer.tempNu : 15;
        double wind = weer != null ? weer.windNu : 10;
        String naam = water != null ? water.naam : "dit water";

        b.startAfstand = "Stok 4-6m uit. Begin op halve waterdiepte.";
        b.tweedeLijn = "Reserve stok op 7-8m voor als vis dieper zit.";
        b.clip = "Geen clip. Gebruik lijnmarkeringen op de stok.";
        b.rig = "Ronddrijvende vlotter 0.2-0.4g, kleine haak #16-20, onderlijn 0.10mm";
        b.korfSet = "Voerpot: casters + maden + fijn bindvoer. Kleine potten, frequenter voeren.";
        b.hooklength = "Onderlijn 10-15cm voor actieve vis, verleng naar 20-25cm bij schuw gedrag.";

        String basisbait = water != null && water.aas != null && !water.aas.isEmpty() ? water.aas : "maden, casters";
        b.bait = basisbait + "\nBegin met 2 maden, schakel bij beet op 1 made. Casters als het rustiger wordt.";

        b.doelvis = "Blankvoorn, brasem, karper, ruisvoorn";

        b.eersteUur = "Eerste 15 min: zwaar incuppen (5 potten). Daarna elke 4-5 min onderhoud.";
        b.voeropbouw = "Snel opbouwen met pot, tempo laag houden. Kleine hoeveelheden, hoge frequentie.";
        b.ritme = "Elke 4-6 min voeren, tenzij je constant beten hebt. Pas tempo aan op activiteit.";

        b.brasemAanpak = "Brasem op stok: gebruik elastiek #8-10, vlotter 0.5g. Maden of worm op haak maat #16.";
        b.voornAanpak = "Voorn op stok: fijne aanpak, maat 18-20 haak, 1 made. Vlotter 0.1-0.2g. Snel aanslaan.";

        b.planB = "Geen beten op 4m: probeer 6-7m. Nog niets: controleer diepte en pas vlotterset aan.";

        // Timing per dagdeel
        switch (dagdeel) {
            case "Ochtend": b.timing = "Eerste uur intensief incuppen. Stek snel opbouwen."; break;
            case "Avond": b.timing = "Start met voerpotboost. Bouw 20 min op, dan onderhoud."; break;
            default: b.timing = "Geleidelijk opbouwen. Voerpot elke 4-6 min."; break;
        }

        b.samenvatting = naam + " · Stok · " + dagdeel + " · " + (int) temp + "°C · wind " + (int) wind + " km/u";

        b.checklist = "✓ Stok(ken) gemonteerd en elastiek gecontroleerd\n"
                + "✓ Vlotter correct gezet op juiste diepte\n"
                + "✓ Haak scherp, onderlijn gecontroleerd (0.08-0.12mm)\n"
                + "✓ Aas vers en voldoende (maden, casters)\n"
                + "✓ Voerpotten gevuld (bindvoer + lokaas)\n"
                + "✓ Cupping kit gereed\n"
                + "✓ Schepnet bereikbaar\n"
                + "✓ VISpas bij de hand";

        return new SessiePlan(b);
    }

    private static class Builder {
        String samenvatting = "", startAfstand = "", tweedeLijn = "", clip = "", timing = "";
        String rig = "", korfSet = "", hooklength = "", bait = "", doelvis = "";
        String eersteUur = "", voeropbouw = "", brasemAanpak = "", voornAanpak = "", ritme = "";
        String planB = "", checklist = "";
    }
}

