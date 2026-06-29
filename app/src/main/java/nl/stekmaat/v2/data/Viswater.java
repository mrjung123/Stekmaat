package nl.stekmaat.v2.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "viswateren")
public class Viswater {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String naam;
    public String type;      // kanaal, rivier, plas, put, vaart
    public String diepte;    // "1.5-3.0 m"
    public String breedte;   // "20-35 m" of "open plas"
    public double lat;
    public double lon;
    public String hengel;    // "medium feeder 30-60g"
    public String korf;      // "25-40g"
    public String aas;       // "maden, casters, mais"
    public String stekTip;   // tip voor goede stek
    public boolean ingebouwd; // true = onderdeel van de vaste lijst
    public boolean favoriet;  // door gebruiker als favoriet gemarkeerd
}

