package nl.stekmaat.v2.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "vangsten")
public class Vangst {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String datum;       // yyyy-MM-dd
    public String vissoort;
    public double gewicht;     // kg
    public String water;
    public String aas;
    public String notitie;
}

