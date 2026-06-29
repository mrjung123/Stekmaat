package nl.stekmaat.v2;

import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import nl.stekmaat.v2.fragment.HomeFragment;
import nl.stekmaat.v2.fragment.LogboekFragment;
import nl.stekmaat.v2.fragment.MeerFragment;
import nl.stekmaat.v2.fragment.StatistiekenFragment;
import nl.stekmaat.v2.fragment.WeerFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView nav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        nav = findViewById(R.id.bottom_nav);

        if (savedInstanceState == null) {
            laadFragment(new HomeFragment());
        }

        nav.setOnItemSelectedListener(item -> {
            // Verwijder backstack bij tab-wissel
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            int id = item.getItemId();
            if (id == R.id.nav_home) laadFragment(new HomeFragment());
            else if (id == R.id.nav_planning) laadFragment(new WeerFragment());
            else if (id == R.id.nav_logboek) laadFragment(new LogboekFragment());
            else if (id == R.id.nav_statistieken) laadFragment(new StatistiekenFragment());
            else if (id == R.id.nav_meer) laadFragment(new MeerFragment());
            return true;
        });

        // Luister naar backstack om bottomnav te verbergen bij sub-schermen
        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            boolean isSubScreen = getSupportFragmentManager().getBackStackEntryCount() > 0;
            nav.setVisibility(isSubScreen ? android.view.View.GONE : android.view.View.VISIBLE);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void laadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}

