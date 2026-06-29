package nl.stekmaat.v2.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface VangstDao {

    @Insert
    void insert(Vangst vangst);

    @Delete
    void delete(Vangst vangst);

    @Query("SELECT * FROM vangsten ORDER BY datum DESC, id DESC")
    List<Vangst> getAll();

    @Query("SELECT * FROM vangsten WHERE water LIKE '%' || :zoek || '%' ORDER BY datum DESC, id DESC")
    List<Vangst> zoekOpWater(String zoek);

    @Query("SELECT COUNT(*) FROM vangsten")
    int totaalAantal();

    @Query("SELECT MAX(gewicht) FROM vangsten")
    double zwaarste();

    @Query("SELECT AVG(gewicht) FROM vangsten")
    double gemiddeld();

    @Query("SELECT SUM(gewicht) FROM vangsten")
    double totaalGewicht();

    @Query("SELECT COUNT(DISTINCT water) FROM vangsten")
    int aantalWateren();

    @Query("SELECT COUNT(*) FROM vangsten WHERE datum LIKE :jaar || '%'")
    int aantalDitJaar(String jaar);

    @Query("SELECT MAX(gewicht) FROM vangsten WHERE datum LIKE :jaar || '%'")
    double zwaarsteDitJaar(String jaar);

    @Query("SELECT vissoort FROM vangsten GROUP BY vissoort ORDER BY COUNT(*) DESC LIMIT 1")
    String meestGevangen();

    @Query("DELETE FROM vangsten")
    void deleteAll();
}

