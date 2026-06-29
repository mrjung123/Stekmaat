package nl.stekmaat.v2.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.Executors;

@Database(entities = {Vangst.class, Sessie.class, Viswater.class}, version = 6, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract VangstDao vangstDao();
    public abstract SessieDao sessieDao();
    public abstract ViswaterDao viswaterDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "stekmaat.db"
                    )
                    .fallbackToDestructiveMigration()
                    .addCallback(new RoomDatabase.Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            // Voeg ingebouwde wateren toe bij eerste aanmaak
                            Executors.newSingleThreadExecutor().execute(() -> {
                                ViswaterData.zorgIngebouwdeWateren(get(context));
                            });
                        }
                    })
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}

