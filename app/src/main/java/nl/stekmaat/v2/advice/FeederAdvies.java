package nl.stekmaat.v2.advice;

import java.util.Locale;

import nl.stekmaat.v2.data.Viswater;
import nl.stekmaat.v2.weather.WeatherService;

public class FeederAdvies {

    public final String dagdeelTip;
    public final String hengelAdvies;
    public final String korfAdvies;
    public final String aasAdvies;
    public final String weerReactie;
    public final String voerplek;
    public final String techniek;

    private FeederAdvies(String dagdeelTip, String hengelAdvies, String korfAdvies,
                         String aasAdvies, String weerReactie, String voerplek, String techniek) {
        this.dagdeelTip = dagdeelTip;
        this.hengelAdvies = hengelAdvies;
        this.korfAdvies = korfAdvies;
        this.aasAdvies = aasAdvies;
        this.weerReactie = weerReactie;
        this.voerplek = voerplek;
        this.techniek = techniek;
    }

    // Backward-compatible variant zonder techniek
    public static FeederAdvies genereer(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        return genereer(water, weer, dagdeel, "feeder");
    }

    public static FeederAdvies genereer(Viswater water, WeatherService.WeatherResult weer, String dagdeel, String techniek) {
        if ("stok".equals(techniek)) {
            return genereerStok(water, weer, dagdeel);
        }
        return genereerFeeder(water, weer, dagdeel);
    }

    // ===== FEEDER LOGICA (ongewijzigd) =====

    private static FeederAdvies genereerFeeder(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        String hengel = water != null && !water.hengel.isEmpty() ? water.hengel : "medium feeder 30-60g";
        String korf = bepaalKorf(water, weer);
        String aas = bepaalAas(water, weer, dagdeel);
        String reactie = bepaalWeerReactie(weer, dagdeel);
        String voer = bepaalVoerplek(water);
        String tip = dagdeelTip(dagdeel, weer);
        return new FeederAdvies(tip, hengel, korf, aas, reactie, voer, "feeder");
    }

    private static String bepaalKorf(Viswater water, WeatherService.WeatherResult weer) {
        String basis = water != null && !water.korf.isEmpty() ? water.korf : "25-40g";
        if (weer == null) return basis;
        if (weer.windNu > 30) return basis + " → verhoog 20g i.v.m. harde wind. Overweeg inline flat method.";
        if (weer.windNu > 20) return basis + " → verhoog 10-15g i.v.m. wind. Houd lijn strak.";
        if (weer.windNu < 8) return basis + " → weinig wind, lichtere korf kan ook goed werken.";
        return basis + " → normale windconditie.";
    }

    private static String bepaalAas(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        String basis = water != null && !water.aas.isEmpty() ? water.aas : "maden, casters, mais";
        if (weer == null) return basis;
        double temp = weer.tempNu;
        StringBuilder sb = new StringBuilder(basis);
        if (temp < 8) {
            sb.append("\n🌡️ Koud water: gebruik kleine aasjes (pinkies, rode maden). Vis traag en geduldig.");
        } else if (temp > 22) {
            sb.append("\n🌡️ Warm water: kleinere brokjes aas. Worm kan goed werken bij warmte.");
        }
        if (weer.codeNu >= 61 && weer.codeNu <= 82) {
            sb.append("\n🌧️ Regen: worm en rode maden extra effectief.");
        }
        if ("Ochtend".equals(dagdeel)) {
            sb.append("\n🌅 Ochtend: begin met maden, schakel bij activiteit over op casters.");
        } else if ("Avond".equals(dagdeel)) {
            sb.append("\n🌆 Avond: grotere aasjes (mais, worm) selecteren op grotere vis.");
        }
        return sb.toString();
    }

    private static String bepaalWeerReactie(WeatherService.WeatherResult weer, String dagdeel) {
        if (weer == null) return "Weerdata niet beschikbaar.";
        StringBuilder sb = new StringBuilder();
        double temp = weer.tempNu;
        if (temp < 5) sb.append("Zeer koud: verwacht trage beten. Kleine aasjes, geduldig vissen. ");
        else if (temp < 12) sb.append("Koud: vis trager actief. Bouw voer langzaam op. ");
        else if (temp <= 20) sb.append("Ideale temperatuur: vissen actief. Normale aanpak werkt goed. ");
        else if (temp <= 25) sb.append("Warm: vis vroeg en laat. Kies schaduwzijde bij mogelijk. ");
        else sb.append("Erg warm: activiteit laag overdag. Focus op ochtend/avond. ");

        if (weer.windNu > 25) sb.append("Harde wind: beschutte stek cruciaal. Lijn strak houden.");
        else if (weer.windNu > 15) sb.append("Matige wind: let op drift. Clip gebruiken aanbevolen.");
        else sb.append("Weinig wind: ideaal om te vissen.");

        if (weer.codeNu >= 95) sb.append(" Onweer: vissen niet veilig.");
        return sb.toString();
    }

    private static String bepaalVoerplek(Viswater water) {
        if (water == null || water.type.isEmpty()) return "Zoek brugpijler, bocht of overgang in diepte.";
        String type = water.type.toLowerCase(Locale.ROOT);
        if (type.contains("kanaal") || type.contains("vaart")) {
            return water.stekTip.isEmpty()
                    ? "Kanaal/vaart: zoek brugpijler, bocht, verbreding of kantlijn met talud."
                    : water.stekTip;
        }
        if (type.contains("rivier")) {
            return water.stekTip.isEmpty()
                    ? "Rivier: zoek kade, boog, gebroken stroming of luwte achter obstakel."
                    : water.stekTip;
        }
        if (type.contains("plas") || type.contains("put") || type.contains("meer")) {
            return water.stekTip.isEmpty()
                    ? "Plas/put: zoek onderwaterbank, taludrand, rietkant of diepteovergang."
                    : water.stekTip;
        }
        return water.stekTip.isEmpty() ? "Zoek brugpijler, bocht of overgang in diepte." : water.stekTip;
    }

    private static String dagdeelTip(String dagdeel, WeatherService.WeatherResult weer) {
        switch (dagdeel) {
            case "Ochtend":
                return "🌅 Ochtend: vis intensief in het eerste uur bij opkomende activiteit. Begin met licht voeren en schaal op bij beten.";
            case "Middag":
                double temp = weer != null ? weer.tempNu : 15;
                if (temp > 22) return "☀️ Warme middag: verwacht minder activiteit. Vis dieper, gebruik worm. Kleine porties voer.";
                return "🌤️ Middag: bouw voerpatroon rustig op. Bijvoeren elke 15-20 minuten. Wissel van aas bij stilte.";
            case "Avond":
                return "🌆 Avond: activiteit stijgt bij vallend licht. Start met een voerboost. Grotere aasjes selecteren op betere vis.";
            default:
                return "Vis methodisch: regelmatig voeren, bijhouden wat werkt.";
        }
    }

    // ===== VASTE STOK LOGICA =====

    private static FeederAdvies genereerStok(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        String hengel = bepaalHengelStok(water);
        String korf = "Voerpot of kleine pot rig. Losse voer (casters, maden, kleine pellets). Cupping voor nauwkeurig voeren.";
        String aas = bepaalAasStok(water, weer, dagdeel);
        String reactie = bepaalWeerReactieStok(weer);
        String voer = "Dop voerpot recht op de stekplek. Begin met 3-5 potten vol, daarna onderhoud elke 4-6 minuten.";
        String tip = dagdeelTipStok(dagdeel, weer);
        return new FeederAdvies(tip, hengel, korf, aas, reactie, voer, "stok");
    }

    private static String bepaalHengelStok(Viswater water) {
        if (water != null && water.hengel != null && !water.hengel.isEmpty()) {
            String h = water.hengel.toLowerCase(Locale.ROOT);
            if (h.contains("stok") || h.contains("pole")) {
                return water.hengel;
            }
        }
        return "Vaste stok 4-7m. Elastiek #4-8 voor brasem/voorn. Gebruik dunne lijn (0.08-0.12mm onderlijn).";
    }

    private static String bepaalAasStok(Viswater water, WeatherService.WeatherResult weer, String dagdeel) {
        String basis = water != null && water.aas != null && !water.aas.isEmpty() ? water.aas : "maden, casters, mais";
        StringBuilder sb = new StringBuilder(basis);
        sb.append("\n🎯 Stok: kleine presentatie (1-2 maden), lichte vlotter 0.1-0.3g");
        if (weer != null) {
            double temp = weer.tempNu;
            if (temp < 8) {
                sb.append("\n🌡️ Koud water: gebruik pinkies of rode maden. Vis traag met kleine vlotter.");
            } else if (temp > 22) {
                sb.append("\n🌡️ Warm water: casters of kleine mais. Vis iets dieper.");
            }
            if (weer.codeNu >= 61 && weer.codeNu <= 82) {
                sb.append("\n🌧️ Regen: rode maden extra effectief op de stok.");
            }
        }
        if ("Ochtend".equals(dagdeel)) {
            sb.append("\n🌅 Ochtend: begin met maden, schakel bij activiteit over op casters.");
        } else if ("Avond".equals(dagdeel)) {
            sb.append("\n🌆 Avond: casters of kleine worm voor selectievere vis.");
        }
        return sb.toString();
    }

    private static String bepaalWeerReactieStok(WeatherService.WeatherResult weer) {
        if (weer == null) return "Weerdata niet beschikbaar.";
        StringBuilder sb = new StringBuilder();
        double temp = weer.tempNu;
        if (temp < 5) sb.append("Zeer koud: verwacht trage beten. Kleine presentatie, geduldig vissen. ");
        else if (temp < 12) sb.append("Koud: vis trager actief. Begin rustig en bouw op. ");
        else if (temp <= 20) sb.append("Ideale temperatuur: vissen actief. Normale stok-aanpak werkt goed. ");
        else if (temp <= 25) sb.append("Warm: vis vroeg en laat. Kies schaduwzijde bij mogelijk. ");
        else sb.append("Erg warm: activiteit laag overdag. Focus op ochtend/avond. ");

        if (weer.windNu > 25) sb.append("Harde wind: beschutte stek cruciaal. (stok-tip: bij sterke wind korter steken of windluwe kant)");
        else if (weer.windNu > 15) sb.append("Matige wind: let op vlotterdrift. (stok-tip: bij sterke wind korter steken of windluwe kant)");
        else sb.append("Weinig wind: ideaal voor de vaste stok.");

        if (weer.codeNu >= 95) sb.append(" Onweer: vissen niet veilig.");
        return sb.toString();
    }

    private static String dagdeelTipStok(String dagdeel, WeatherService.WeatherResult weer) {
        switch (dagdeel) {
            case "Ochtend":
                return "🌅 Ochtend: vis intensief in het eerste uur. Zwaar incuppen (5 potten) om snel een stek op te bouwen.";
            case "Middag":
                double temp = weer != null ? weer.tempNu : 15;
                if (temp > 22) return "☀️ Warme middag: vis dieper en gebruik kleinere presentatie. Onderhoud de stek regelmatig maar rustig.";
                return "🌤️ Middag: houd ritme aan met voerpot. Elke 4-6 min bijvoeren. Wissel van aas bij stilte.";
            case "Avond":
                return "🌆 Avond: activiteit stijgt bij vallend licht. Start met voerboost (3 potten). Casters werken goed op dit moment.";
            default:
                return "Vis methodisch: regelmatig voeren met de pot, bijhouden wat werkt.";
        }
    }
}

