package nl.stekmaat.v2.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ViswaterDao {

    @Insert
    void insert(Viswater water);

    @Delete
    void delete(Viswater water);

    @Update
    void update(Viswater water);

    @Query("SELECT * FROM viswateren ORDER BY favoriet DESC, naam ASC")
    List<Viswater> getAll();

    @Query("SELECT * FROM viswateren WHERE favoriet = 1 ORDER BY naam ASC")
    List<Viswater> getFavorieten();

    @Query("SELECT naam FROM viswateren ORDER BY naam ASC")
    List<String> getNamen();

    @Query("SELECT COUNT(*) FROM viswateren")
    int count();

    @Query("SELECT COUNT(*) FROM viswateren WHERE ingebouwd = 1 AND naam = :naam")
    int countIngebouwdMetNaam(String naam);

    @Query("DELETE FROM viswateren WHERE ingebouwd = 1 AND id NOT IN (SELECT MIN(id) FROM viswateren WHERE ingebouwd = 1 GROUP BY naam)")
    void verwijderDubbeleIngebouwdeWateren();

    @Query("DELETE FROM viswateren")
    void deleteAll();
}

