package nl.stekmaat.v2.data;

import java.util.ArrayList;
import java.util.List;

public class ViswaterData {

    public static void zorgIngebouwdeWateren(AppDatabase db) {
        db.viswaterDao().verwijderDubbeleIngebouwdeWateren();
        for (Viswater water : ingebouwdeWateren()) {
            if (db.viswaterDao().countIngebouwdMetNaam(water.naam) == 0) {
                db.viswaterDao().insert(water);
            }
        }
    }

    public static List<Viswater> ingebouwdeWateren() {
        List<Viswater> lijst = new ArrayList<>();

        // ===== ORIGINELE STEKMAAT WATEREN =====
        lijst.add(w("Leidsevaart", "kanaal", "2.0-3.5 m", "15-25 m", 52.233, 4.520, "medium feeder 30-60g", "25-40g", "maden, casters, mais", "Vis bij brug of bocht, duurt even voor de vis reageert"));
        lijst.add(w("Amstel-Drechtkanaal Nieuwveen", "kanaal", "2.5-4.0 m", "20-30 m", 52.205, 4.755, "medium feeder 40-80g", "30-60g", "maden, wormen, casters", "Zoek rustig water buiten de vaargeul"));
        lijst.add(w("Nes aan de Amstel", "rivier", "2.0-3.0 m", "25-40 m", 52.273, 4.880, "medium feeder 30-60g", "20-40g", "maden, casters, brood", "Vis stroomafwaarts, korf in lichte stroom"));
        lijst.add(w("Grutto", "plas", "1.5-2.5 m", "open plas", 52.155, 4.770, "lichte feeder 15-40g", "15-25g", "maden, casters, mais", "Vis richting riet of overhangende struiken"));
        lijst.add(w("Oude Rijn Alphen", "rivier", "2.0-3.5 m", "30-50 m", 52.129, 4.658, "medium feeder 40-80g", "30-60g", "maden, wormen, casters", "Vis bij kade of steiger, stroom houdt in"));
        lijst.add(w("Oude Rijn Zwammerdam", "rivier", "2.0-4.0 m", "25-40 m", 52.105, 4.731, "medium feeder 40-80g", "25-50g", "maden, casters, wormen", "Zoek rustige hoek buiten hoofdstroom"));

        // ===== NOORD-HOLLAND =====
        lijst.add(w("Ringvaart Haarlemmermeer", "kanaal", "2.0-3.5 m", "20-30 m", 52.310, 4.680, "medium feeder 30-60g", "25-40g", "maden, casters, mais", "Vis bij bruggen en sluizen voor brasem"));
        lijst.add(w("Noord-Hollands Kanaal Amsterdam", "kanaal", "3.0-5.0 m", "40-60 m", 52.430, 4.840, "zware feeder 60-120g", "40-80g", "maden, wormen, maïs", "Clip strak, vis bij sluishoofden"));
        lijst.add(w("Noord-Hollands Kanaal Alkmaar", "kanaal", "3.0-5.0 m", "35-50 m", 52.630, 4.760, "zware feeder 60-120g", "40-80g", "maden, wormen, mais", "Vis langs oever bij talud voor voorn"));
        lijst.add(w("Zijkanaal C Haarlem", "kanaal", "2.5-4.0 m", "25-35 m", 52.375, 4.620, "medium feeder 40-80g", "30-60g", "maden, casters", "Druk vaarwater, vis vroeg of laat op de dag"));
        lijst.add(w("Purmerringvaart", "kanaal", "1.5-2.5 m", "15-20 m", 52.510, 4.970, "lichte feeder 15-40g", "15-25g", "maden, casters", "Rustig water, goede brasemstand"));
        lijst.add(w("Schermerboezem", "polder", "1.5-2.5 m", "10-25 m", 52.570, 4.810, "lichte feeder 15-30g", "15-20g", "maden, brood", "Vis langs rietkant, voorn en brasem"));
        lijst.add(w("Alkmaardermeer", "meer", "2.0-4.0 m", "open meer", 52.640, 4.780, "lichte feeder 20-40g", "15-30g", "maden, casters, mais", "Vis in luwte bij oever, snoekbaars aanwezig"));
        lijst.add(w("Markermeer Noord-Holland", "meer", "3.0-4.5 m", "open meer", 52.500, 5.100, "zware feeder 60-100g", "40-70g", "wormen, maden, maïs", "Open water, vis bij dijktalud"));
        lijst.add(w("IJmeer Amsterdam", "meer", "2.5-4.0 m", "open meer", 52.360, 4.990, "zware feeder 60-120g", "40-80g", "maden, wormen, maïs", "Vis langs IJburgoever of bij steiger"));
        lijst.add(w("Westeinderplassen", "plas", "1.5-3.0 m", "open plas", 52.255, 4.700, "lichte feeder 15-35g", "15-25g", "maden, casters", "Goede karperstand, vissen bij maaisel"));
        lijst.add(w("Vinkeveensche Plassen", "plas", "2.0-5.0 m", "open plas", 52.218, 4.932, "lichte feeder 20-40g", "15-30g", "maden, casters, mais", "Vis in smalle arm tussen plassen voor brasem"));
        lijst.add(w("Loosdrechtsche Plassen", "plas", "1.5-2.5 m", "open plas", 52.200, 5.053, "lichte feeder 15-30g", "15-20g", "maden, casters, brood", "Vis in windluwe hoek, voorn en brasem"));

        // ===== ZUIDHOLLAND =====
        lijst.add(w("Gouwe Gouda", "kanaal", "2.5-4.0 m", "25-35 m", 52.015, 4.718, "medium feeder 40-80g", "30-60g", "maden, casters, maïs", "Vis bij brug voor grote brasem"));
        lijst.add(w("Hollandsche IJssel Gouda", "rivier", "3.0-5.0 m", "40-60 m", 51.989, 4.698, "zware feeder 60-120g", "40-80g", "wormen, maden, maïs", "Getijdenrivier, vis bij kentering"));
        lijst.add(w("Hollandsche IJssel Capelle", "rivier", "3.0-5.0 m", "40-60 m", 51.935, 4.582, "zware feeder 60-120g", "40-80g", "wormen, maden", "Vis bij stilliggende ponton of steiger"));
        lijst.add(w("Lek Schoonhoven", "rivier", "5.0-10.0 m", "150-200 m", 51.945, 4.853, "zware feeder 80-150g", "60-100g", "wormen, maïs", "Vis vlak bij de kade, stroom is sterk"));
        lijst.add(w("Noord Dordrecht", "rivier", "5.0-10.0 m", "200-300 m", 51.837, 4.653, "zware feeder 80-150g", "60-100g", "wormen, maden, maïs", "Getijdenrivier, vis bij kentering in rustige buitenbocht"));
        lijst.add(w("Braassemermeer", "meer", "2.0-3.5 m", "open meer", 52.168, 4.649, "lichte feeder 20-40g", "15-25g", "maden, casters, mais", "Vis vanuit boot of bij steigers"));
        lijst.add(w("Bergse Plassen Rotterdam", "plas", "2.5-5.0 m", "open plas", 51.961, 4.511, "lichte feeder 20-40g", "20-35g", "maden, casters", "Vis bij oeverbegroeiing voor voorn en karper"));
        lijst.add(w("Rottemeren", "plas", "1.5-2.5 m", "open plas", 51.994, 4.524, "lichte feeder 15-30g", "15-20g", "maden, brood, casters", "Goede karperstand, vis 's ochtends vroeg"));
        lijst.add(w("Nieuwe Maas Rotterdam", "rivier", "5.0-10.0 m", "200-300 m", 51.909, 4.481, "zware feeder 100-150g", "60-120g", "wormen, mais", "Zware stroom, vis vlak bij kade"));
        lijst.add(w("Reeuwijkse Plassen", "plas", "2.5-5.0 m", "open plas", 52.040, 4.720, "lichte feeder 20-40g", "15-30g", "maden, casters, mais", "Vis langs rietkant voor brasem"));
        lijst.add(w("Kagerplassen", "plas", "1.5-3.0 m", "open plas", 52.190, 4.558, "lichte feeder 15-30g", "15-20g", "maden, brood", "Vis in smalle verbinding tussen plassen"));
        lijst.add(w("Vliet Den Haag", "kanaal", "2.0-3.5 m", "15-20 m", 52.073, 4.360, "medium feeder 30-60g", "20-40g", "maden, casters", "Vis bij sluis of brug, voorn en brasem"));
        lijst.add(w("Dobbeplas Zoetermeer", "plas", "3.0-6.0 m", "open plas", 52.069, 4.471, "lichte feeder 15-30g", "15-25g", "maden, casters", "Vis in stilte vroeg in de ochtend"));

        // ===== UTRECHT =====
        lijst.add(w("Amsterdam-Rijnkanaal Utrecht", "kanaal", "4.0-6.0 m", "60-80 m", 52.084, 5.125, "zware feeder 60-120g", "40-80g", "maden, wormen, maïs", "Druk vaarwater, vis na zonsondergang"));
        lijst.add(w("Lekkanaal Vianen", "kanaal", "3.0-6.0 m", "50-80 m", 51.988, 5.081, "zware feeder 60-120g", "40-80g", "maden, wormen", "Clip strak, vaarwater houdt brasem weg overdag"));
        lijst.add(w("Vecht Maarssen", "rivier", "1.5-2.5 m", "15-25 m", 52.131, 5.043, "lichte feeder 15-35g", "15-25g", "maden, casters, brood", "Vis bij oude brug of kade, goede voornstand"));
        lijst.add(w("Vecht Weesp", "rivier", "1.5-3.0 m", "20-30 m", 52.307, 5.036, "lichte feeder 15-35g", "15-25g", "maden, casters", "Langzame stroom, vis bij binnenbocht"));
        lijst.add(w("Angstel Abcoude", "rivier", "1.5-2.5 m", "10-15 m", 52.265, 4.978, "lichte feeder 15-25g", "10-20g", "maden, brood", "Klein water, vis rustig op voorn"));
        lijst.add(w("Merwedekanaal Utrecht", "kanaal", "3.0-5.0 m", "30-50 m", 52.060, 5.108, "medium feeder 40-80g", "30-60g", "maden, maïs", "Vis bij sluiskolk voor grote brasem"));

        // ===== GELDERLAND =====
        lijst.add(w("Waal Nijmegen", "rivier", "5.0-12.0 m", "250-350 m", 51.860, 5.866, "zware feeder 100-200g", "80-150g", "wormen, maïs, pellets", "Sterke stroom, vis vlak bij kade in luwte"));
        lijst.add(w("Waal Tiel", "rivier", "5.0-12.0 m", "250-350 m", 51.890, 5.432, "zware feeder 100-200g", "80-150g", "wormen, maïs", "Vis bij haven of laad/loskade"));
        lijst.add(w("Rijn Arnhem", "rivier", "4.0-10.0 m", "200-300 m", 51.982, 5.913, "zware feeder 80-150g", "60-120g", "wormen, maïs, maden", "Vis bij veer of brug, getijdeninvloed beperkt"));
        lijst.add(w("IJssel Zutphen", "rivier", "3.0-8.0 m", "100-150 m", 52.138, 6.198, "zware feeder 60-120g", "50-100g", "wormen, maïs, maden", "Vis bij haveningang of bocht in de rivier"));
        lijst.add(w("IJssel Doesburg", "rivier", "3.0-7.0 m", "80-120 m", 52.018, 6.130, "zware feeder 60-120g", "50-100g", "wormen, maïs", "Vis bij steiger in rustige binnenbocht"));
        lijst.add(w("Maas Heusden", "rivier", "4.0-8.0 m", "100-200 m", 51.730, 5.136, "zware feeder 60-120g", "50-100g", "wormen, maïs, maden", "Vis bij haven of sluis voor grote brasem"));
        lijst.add(w("Maas Venlo", "rivier", "4.0-8.0 m", "100-200 m", 51.368, 6.172, "zware feeder 60-120g", "50-100g", "wormen, maïs", "Vis bij strekdam of steiger"));
        lijst.add(w("Oude IJssel Doetinchem", "rivier", "1.5-3.0 m", "15-25 m", 51.963, 6.303, "medium feeder 30-60g", "25-40g", "maden, casters, wormen", "Vis bij sluis of krib voor karper en brasem"));
        lijst.add(w("Veluwemeer", "meer", "2.0-4.0 m", "open meer", 52.433, 5.617, "lichte feeder 20-40g", "15-30g", "maden, casters, mais", "Vis langs oever bij dijktalud"));
        lijst.add(w("Randmeren Nijkerk", "meer", "2.0-4.0 m", "open meer", 52.221, 5.490, "lichte feeder 15-40g", "15-30g", "maden, casters", "Vis in luwte bij palen of strekdam"));

        // ===== OVERIJSSEL =====
        lijst.add(w("IJssel Deventer", "rivier", "3.0-7.0 m", "100-150 m", 52.254, 6.162, "zware feeder 60-120g", "50-100g", "wormen, maïs, maden", "Vis bij brug of veer, stroom wisselt per seizoen"));
        lijst.add(w("IJssel Kampen", "rivier", "3.0-7.0 m", "100-150 m", 52.556, 5.915, "zware feeder 60-120g", "50-100g", "wormen, maïs", "Vis bij haven voor grote brasem en snoekbaars"));
        lijst.add(w("Zwarte Water Hasselt", "rivier", "2.0-4.0 m", "30-50 m", 52.598, 6.094, "medium feeder 40-80g", "30-60g", "maden, wormen, mais", "Vis bij sluis of brug, goede brasemstand"));
        lijst.add(w("Vecht Ommen", "rivier", "1.5-3.0 m", "20-35 m", 52.519, 6.421, "lichte feeder 15-40g", "15-25g", "maden, casters, brood", "Vis in binnenbocht bij overhangende bomen"));
        lijst.add(w("Twentekanaal Almelo", "kanaal", "3.0-5.0 m", "30-50 m", 52.359, 6.659, "medium feeder 40-80g", "30-60g", "maden, maïs, wormen", "Vis bij sluis of brug voor grote brasem"));
        lijst.add(w("Twentekanaal Hengelo", "kanaal", "3.0-5.0 m", "30-50 m", 52.266, 6.821, "medium feeder 40-80g", "30-60g", "maden, maïs", "Vis bij haven voor snoekbaars en brasem"));
        lijst.add(w("Beulakerplas Giethoorn", "plas", "1.5-3.0 m", "open plas", 52.722, 5.991, "lichte feeder 15-30g", "10-20g", "maden, casters, brood", "Rustig schilderachtig water, goede visstand"));

        // ===== FLEVOLAND =====
        lijst.add(w("Veluwemeer Harderwijk", "meer", "2.5-4.0 m", "open meer", 52.342, 5.617, "lichte feeder 20-40g", "15-30g", "maden, casters, mais", "Vis bij havendam of strekdam"));
        lijst.add(w("Gooimeer Almere", "meer", "2.0-4.0 m", "open meer", 52.375, 5.215, "lichte feeder 20-40g", "15-30g", "maden, casters, maïs", "Vis langs oever bij overgangswater"));
        lijst.add(w("Oostvaardersplassen", "plas", "0.5-2.0 m", "open plas", 52.468, 5.408, "lichte feeder 10-25g", "10-15g", "maden, brood", "Ondiepe plas, veel voorn en brasem"));

        // ===== FRIESLAND =====
        lijst.add(w("Princes Margrietkanaal", "kanaal", "3.0-5.0 m", "30-50 m", 52.980, 5.850, "medium feeder 40-80g", "30-60g", "maden, wormen, maïs", "Vaarwater, vis vroeg/laat voor brasem"));
        lijst.add(w("Van Harinxmakanaal", "kanaal", "3.0-5.0 m", "30-50 m", 53.130, 5.680, "medium feeder 40-80g", "30-60g", "maden, mais", "Vis bij sluishoofden voor grote brasem"));
        lijst.add(w("Sneekermeer", "meer", "1.5-2.5 m", "open meer", 53.030, 5.720, "lichte feeder 15-30g", "10-20g", "maden, brood, casters", "Vis vanuit boot of kade bij riet"));
        lijst.add(w("Fluessen", "meer", "1.5-3.0 m", "open meer", 52.932, 5.521, "lichte feeder 15-30g", "10-20g", "maden, casters", "Ondiepe plas, goede brasemstand"));
        lijst.add(w("Tjeukemeer", "meer", "1.5-2.5 m", "open meer", 52.836, 5.749, "lichte feeder 15-30g", "10-20g", "maden, brood", "Groot meer, vis in windluwe hoek"));
        lijst.add(w("Lauwersmeer", "meer", "1.5-3.0 m", "open meer", 53.348, 6.218, "lichte feeder 15-30g", "10-20g", "maden, casters, wormen", "Vis bij haven of strekdam"));

        // ===== GRONINGEN =====
        lijst.add(w("Van Starkenborghkanaal", "kanaal", "3.0-5.0 m", "25-40 m", 53.250, 6.480, "medium feeder 40-80g", "30-60g", "maden, mais, wormen", "Vis bij havendam, goede brasemstand"));
        lijst.add(w("Winschoterdiep", "kanaal", "2.0-4.0 m", "20-30 m", 53.105, 6.832, "medium feeder 30-60g", "25-40g", "maden, casters", "Vis bij brug of aanlegplaats"));
        lijst.add(w("Eemskanaal Groningen", "kanaal", "3.0-5.0 m", "30-50 m", 53.200, 6.892, "medium feeder 40-80g", "30-60g", "wormen, maden", "Vis bij sluis voor snoekbaars en brasem"));
        lijst.add(w("Reitdiep Groningen", "rivier", "2.0-3.5 m", "20-30 m", 53.228, 6.397, "medium feeder 30-60g", "20-40g", "maden, casters, brood", "Vis bij kade voor voorn en brasem"));

        // ===== DRENTHE =====
        lijst.add(w("Drentsche Hoofdvaart", "kanaal", "2.0-3.5 m", "15-25 m", 52.780, 6.380, "medium feeder 30-60g", "20-40g", "maden, casters, mais", "Vis bij instroom zijkanaal voor brasem"));
        lijst.add(w("Oranjekanaal Drenthe", "kanaal", "1.5-3.0 m", "15-20 m", 52.750, 6.700, "lichte feeder 15-35g", "15-25g", "maden, brood", "Vis bij sluis, goede voornstand"));
        lijst.add(w("Hoogeveensche Vaart", "kanaal", "1.5-2.5 m", "10-20 m", 52.694, 6.490, "lichte feeder 15-30g", "15-20g", "maden, casters", "Vis bij instroom poldertje"));

        // ===== NOORD-BRABANT =====
        lijst.add(w("Mark Bergen op Zoom", "rivier", "1.5-3.0 m", "15-25 m", 51.498, 4.286, "medium feeder 30-60g", "20-40g", "maden, casters, wormen", "Vis bij brug of instroom voor brasem"));
        lijst.add(w("Maas Grave", "rivier", "4.0-8.0 m", "100-180 m", 51.762, 5.739, "zware feeder 60-120g", "50-100g", "wormen, maïs, maden", "Vis bij strekdam of haven"));
        lijst.add(w("Wilhelminakanaal Tilburg", "kanaal", "3.0-5.0 m", "25-40 m", 51.557, 5.085, "medium feeder 40-80g", "30-60g", "maden, maïs, wormen", "Vis bij brug of kade voor brasem"));
        lijst.add(w("Zuid-Willemsvaart Den Bosch", "kanaal", "3.0-5.0 m", "25-40 m", 51.706, 5.316, "medium feeder 40-80g", "30-60g", "maden, maïs", "Vis bij sluis voor grote brasem"));
        lijst.add(w("Biesbosch Drimmelen", "rivier", "2.0-5.0 m", "open water", 51.729, 4.769, "medium feeder 40-80g", "30-60g", "wormen, maden, maïs", "Getijde-invloed, vis bij kentering"));
        lijst.add(w("Dommel Eindhoven", "rivier", "0.5-1.5 m", "5-15 m", 51.441, 5.465, "lichte feeder 10-20g", "8-12g", "maden, brood", "Klein water, vis voor grote voorn en brasem"));
        lijst.add(w("Bergsche Maas Waalwijk", "rivier", "3.0-6.0 m", "100-150 m", 51.690, 5.074, "zware feeder 60-120g", "40-80g", "wormen, maïs, maden", "Getijde-effect, vis bij kentering"));

        // ===== ZEELAND =====
        lijst.add(w("Kanaal door Walcheren", "kanaal", "3.0-5.0 m", "30-50 m", 51.503, 3.619, "medium feeder 40-80g", "30-60g", "maden, wormen, maïs", "Vis bij sluiskolk voor grote brasem"));
        lijst.add(w("Veerse Meer", "meer", "2.0-5.0 m", "open meer", 51.571, 3.745, "lichte feeder 20-40g", "15-30g", "maden, casters, mais", "Vis in luwte bij dijk of oever"));
        lijst.add(w("Grevelingenmeer", "meer", "4.0-10.0 m", "open meer", 51.737, 3.978, "lichte feeder 20-40g", "15-30g", "maden, wormen, zeepier", "Diep zout meer, vis bij dijktalud"));

        // ===== LIMBURG =====
        lijst.add(w("Maas Roermond", "rivier", "4.0-8.0 m", "100-200 m", 51.196, 5.985, "zware feeder 60-120g", "50-100g", "wormen, maïs, maden", "Vis bij strekdam of haven"));
        lijst.add(w("Maas Maastricht", "rivier", "4.0-8.0 m", "80-150 m", 50.851, 5.695, "zware feeder 60-120g", "50-100g", "wormen, maïs", "Vis bij kade of steiger in stadshaven"));
        lijst.add(w("Julianameer Roermond", "meer", "3.0-6.0 m", "open meer", 51.175, 5.948, "lichte feeder 15-35g", "15-25g", "maden, casters, mais", "Zandwinplas, goede karper- en baarsstand"));
        lijst.add(w("Maasplassen Venlo", "plas", "3.0-8.0 m", "open plas", 51.360, 6.183, "lichte feeder 15-35g", "15-25g", "maden, wormen, mais", "Meerdere plassen, vis bij diepteovergang"));
        lijst.add(w("Lateraalkanaal Limburg", "kanaal", "3.0-5.0 m", "30-40 m", 51.400, 6.050, "medium feeder 40-80g", "30-60g", "maden, maïs", "Vis bij sluiskolk voor snoekbaars"));

        return lijst;
    }

    private static Viswater w(String naam, String type, String diepte, String breedte,
                               double lat, double lon,
                               String hengel, String korf, String aas, String stekTip) {
        Viswater v = new Viswater();
        v.naam = naam;
        v.type = type;
        v.diepte = diepte;
        v.breedte = breedte;
        v.lat = lat;
        v.lon = lon;
        v.hengel = hengel;
        v.korf = korf;
        v.aas = aas;
        v.stekTip = stekTip;
        v.ingebouwd = true;
        v.favoriet = false;
        return v;
    }
}

