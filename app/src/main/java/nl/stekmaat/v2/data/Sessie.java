package nl.stekmaat.v2.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sessies")
public class Sessie {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String datum;
    public String water;
    public String afstand;
    public String korf;
    public String aas;
    public String vangst;       // tekst: "5 brasem, 2 blankvoorn"
    public int aantalVissen;
    public double zwaarsteVis;  // kg
    public String bodem;
    public String stek;
    public String wind;
    public String notitie;
    public String fotoPad;

    @androidx.room.ColumnInfo(defaultValue = "0.0")
    public double lat;

    @androidx.room.ColumnInfo(defaultValue = "0.0")
    public double lon;
}

