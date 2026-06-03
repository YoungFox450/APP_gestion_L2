package com.example.nox_jael;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * ACTIVITÉ D'INSCRIPTION : Gère la saisie des informations et la prise de photo.
 * Cette classe permet de capturer une photo en direct au lieu de la choisir dans la galerie.
 */
public class RegistrationActivity extends BaseActivity {

    // --- Composants de l'Interface Utilisateur (UI) ---
    private ImageView imgStudent;
    private EditText editName, editPostName, editFirstName, editMatricule;
    private RadioGroup radioGroupSex;
    
    // --- Variables de données ---
    private String savedImagePath = ""; // Stocke le chemin local de la photo prise
    private StudentData dataManager; // Instance pour sauvegarder les données

    /**
     * LANCEUR DE CAMÉRA : Utilise l'API moderne pour capturer une photo.
     * Le résultat 'result' contient un objet Bitmap (une image miniature).
     */
    private final ActivityResultLauncher<Void> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            bitmap -> {
                if (bitmap != null) {
                    // 1. Afficher l'image dans l'ImageView pour confirmation visuelle
                    imgStudent.setImageBitmap(bitmap);
                    // 2. Enregistrer l'image dans le stockage privé de l'application
                    saveImageToInternalStorage(bitmap);
                }
            }
    );

    /**
     * GESTIONNAIRE DE PERMISSION : Demande l'accès à la caméra à l'utilisateur.
     */
    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    // Si l'utilisateur accepte, on lance la caméra
                    cameraLauncher.launch(null);
                } else {
                    // Si l'utilisateur refuse, on affiche un message d'explication
                    Toast.makeText(this, "L'accès à la caméra est nécessaire pour prendre une photo.", Toast.LENGTH_LONG).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);
        
        // Initialisation de la Toolbar (héritée de BaseActivity)
        // On passe la vue racine pour que setupToolbar gère les marges du clavier
        setupToolbar(findViewById(R.id.registration_root));

        // Initialisation du gestionnaire de données (SharedPreferences + Gson)
        dataManager = new StudentData(this);

        // Liaison des composants Java avec les éléments définis dans activity_registration.xml
        imgStudent = findViewById(R.id.imgStudent);
        editName = findViewById(R.id.editName);
        editPostName = findViewById(R.id.editPostName);
        editFirstName = findViewById(R.id.editFirstName);
        editMatricule = findViewById(R.id.editMatricule);
        radioGroupSex = findViewById(R.id.radioGroupSex);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        // Au clic sur l'icône de la caméra, on vérifie la permission avant de lancer
        imgStudent.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                // Permission déjà accordée, on lance la caméra
                cameraLauncher.launch(null);
            } else {
                // Demande de permission à l'utilisateur
                requestPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        // Gestion de la sauvegarde finale
        btnSubmit.setOnClickListener(v -> performSave());
    }

    /**
     * Enregistre le Bitmap capturé dans un fichier physique sur le téléphone.
     * Cela permet de conserver la photo même après avoir fermé l'application.
     */
    private void saveImageToInternalStorage(Bitmap bitmap) {
        // Créer un nom de fichier unique basé sur le temps actuel
        String fileName = "photo_" + System.currentTimeMillis() + ".jpg";
        File file = new File(getFilesDir(), fileName);
        
        try (FileOutputStream out = new FileOutputStream(file)) {
            // Compression et écriture du bitmap dans le fichier
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            savedImagePath = Uri.fromFile(file).toString();
        } catch (IOException e) {
            Log.e("RegistrationActivity", "Erreur sauvegarde image", e);
            Toast.makeText(this, "Erreur lors de l'enregistrement de l'image", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Valide les champs de saisie et enregistre l'objet Student dans la base locale.
     */
    private void performSave() {
        // Nettoyage des textes saisis (suppression des espaces inutiles)
        String nom = editName.getText().toString().trim();
        String pnom = editPostName.getText().toString().trim();
        String prenom = editFirstName.getText().toString().trim();
        String matSaisi = editMatricule.getText().toString().trim();

        // 1. Vérification du remplissage
        int sexId = radioGroupSex.getCheckedRadioButtonId();
        if (nom.isEmpty() || pnom.isEmpty() || prenom.isEmpty() || matSaisi.isEmpty() || sexId == -1) {
            Toast.makeText(this, "Veuillez remplir tous les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Vérification du format du matricule (Alpha-numérique avec '/')
        // Exemple valide : 23/00003878. On vérifie la présence du '/' et une longueur minimale.
        if (!matSaisi.contains("/") || matSaisi.indexOf('/') == 0 || matSaisi.indexOf('/') == matSaisi.length() - 1) {
            Toast.makeText(this, "Format matricule invalide. Exemple: 23/00003878", Toast.LENGTH_SHORT).show();
            return;
        }

        // Récupération du sexe via le bouton radio sélectionné
        RadioButton rb = findViewById(sexId);
        String sexe = rb.getText().toString();

        // 3. Création de l'objet étudiant avec le chemin de la photo prise
        Student nouveau = new Student(nom, pnom, prenom, sexe, matSaisi, savedImagePath);
        
        // 4. Sauvegarde via StudentData (SharedPreferences)
        dataManager.addStudent(nouveau);

        // Information utilisateur et retour à l'écran précédent
        Toast.makeText(this, "Étudiant enregistré avec succès !", Toast.LENGTH_SHORT).show();
        finish();
    }
}
