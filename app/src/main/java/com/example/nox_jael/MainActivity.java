package com.example.nox_jael;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

/**
 * ======================================================================================
 * ACTIVITÉ PRINCIPALE : MainActivity
 * C'est le point d'entrée de l'application. Elle affiche le message de bienvenue,
 * la description de l'application et les boutons pour accéder aux fonctionnalités.
 * ======================================================================================
 */
public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Associe le code Java au fichier de design XML activity_main
        setContentView(R.layout.activity_main);
        
        // 1. Initialise la barre d'outils et gère l'affichage bord-à-bord (Edge-to-Edge)
        // 'main_root' est l'identifiant de la vue racine du fichier XML
        setupToolbar(findViewById(R.id.main_root));

        // 2. Récupère les boutons d'action via leurs identifiants
        Button btnRegister = findViewById(R.id.btnRegisterCTA);
        Button btnViewList = findViewById(R.id.btnViewListSecondary);

        // 3. Configure l'action lors du clic sur le bouton "Ajouter un étudiant"
        btnRegister.setOnClickListener(v -> {
            // Création d'une intention (Intent) pour ouvrir l'activité d'inscription
            Intent intent = new Intent(MainActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });

        // 4. Configure l'action lors du clic sur le bouton de consultation de la liste
        btnViewList.setOnClickListener(v -> {
            // Création d'une intention pour ouvrir l'activité d'affichage de la liste
            Intent intent = new Intent(MainActivity.this, StudentListActivity.class);
            startActivity(intent);
        });
    }
}
