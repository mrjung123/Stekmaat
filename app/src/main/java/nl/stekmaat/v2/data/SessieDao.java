package nl.stekmaat.v2.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SessieDao {

    @Insert
    void insert(Sessie sessie);

    @Delete
    void delete(Sessie sessie);

    @Update
    void update(Sessie sessie);

    @Query("SELECT * FROM sessies ORDER BY datum DESC, id DESC")
    List<Sessie> getAll();

    @Query("SELECT * FROM sessies WHERE water LIKE '%' || :zoek || '%' OR vangst LIKE '%' || :zoek || '%' OR aas LIKE '%' || :zoek || '%' ORDER BY datum DESC")
    List<Sessie> zoek(String zoek);

    @Query("SELECT * FROM sessies WHERE water = :water ORDER BY datum DESC")
    List<Sessie> getVoorWater(String water);

    @Query("SELECT COUNT(*) FROM sessies")
    int totaalSessies();

    @Query("SELECT COUNT(*) FROM sessies WHERE datum LIKE :jaar || '%'")
    int sessiesDitJaar(String jaar);

    @Query("SELECT SUM(aantalVissen) FROM sessies")
    int totaalVissen();

    @Query("SELECT SUM(aantalVissen) FROM sessies WHERE datum LIKE :jaar || '%'")
    int vissenDitJaar(String jaar);

    @Query("SELECT MAX(zwaarsteVis) FROM sessies WHERE zwaarsteVis > 0")
    double zwaarste();

    @Query("SELECT MAX(zwaarsteVis) FROM sessies WHERE zwaarsteVis > 0 AND datum LIKE :jaar || '%'")
    double zwaarsteDitJaar(String jaar);

    @Query("SELECT AVG(zwaarsteVis) FROM sessies WHERE zwaarsteVis > 0")
    double gemiddeld();

    @Query("SELECT COUNT(DISTINCT water) FROM sessies WHERE water != ''")
    int aantalWateren();

    @Query("SELECT vangst FROM sessies WHERE vangst != '' AND water = :water ORDER BY datum DESC LIMIT 5")
    List<String> recenteVangstenVoorWater(String water);

    @Query("SELECT SUM(zwaarsteVis) FROM sessies WHERE zwaarsteVis > 0")
    double totaalGewicht();

    @Query("SELECT vangst FROM sessies WHERE vangst != '' AND vangst NOT LIKE '%geen%' ORDER BY datum DESC")
    List<String> alleVangstTeksten();

    @Query("DELETE FROM sessies")
    void deleteAll();
}

