package com.example.nox_jael;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * ======================================================================================
 * CLASSE MODÈLE : Student
 * Cette classe définit les propriétés d'un étudiant (Nom, Prénom, Matricule, etc.).
 * Elle est "Serializable" pour pouvoir être convertie en JSON et sauvegardée.
 * ======================================================================================
 */
class Student implements Serializable {
    private String name, postName, firstName, sex, matricule, photoUri;

    public Student(String name, String postName, String firstName, String sex, String matricule, String photoUri) {
        this.name = name; this.postName = postName; this.firstName = firstName;
        this.sex = sex; this.matricule = matricule; this.photoUri = photoUri;
    }

    // Accesseurs (Getters) pour lire les données de l'étudiant
    public String getName() { return name; }
    public String getPostName() { return postName; }
    public String getFirstName() { return firstName; }
    public String getSex() { return sex; }
    public String getMatricule() { return matricule; }
    public String getPhotoUri() { return photoUri; }
}

/**
 * ======================================================================================
 * GESTIONNAIRE DE DONNÉES : StudentData
 * Responsable de la lecture et de l'écriture des données sur le stockage du téléphone.
 * Utilise SharedPreferences pour la base de données et GSON pour transformer les objets.
 * ======================================================================================
 */
class StudentData {
    private static final String PREF_NAME = "nox_jael_prefs";
    private static final String KEY_STUDENTS = "students_list";
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public StudentData(Context context) {
        // Initialisation de l'accès aux préférences privées du téléphone
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Récupère la liste complète des étudiants depuis le stockage
    public List<Student> getStudents() {
        String json = prefs.getString(KEY_STUDENTS, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<ArrayList<Student>>() {}.getType();
        return gson.fromJson(json, type);
    }

    // Ajoute un étudiant à la fin de la liste existante
    public void addStudent(Student s) {
        List<Student> list = getStudents();
        list.add(s);
        save(list);
    }

    // Supprime un étudiant à une position précise et met à jour le stockage
    public void deleteStudent(int pos) {
        List<Student> list = getStudents();
        if (pos >= 0 && pos < list.size()) {
            list.remove(pos);
            save(list);
        }
    }

    // Transforme la liste d'objets en texte JSON et l'enregistre physiquement
    private void save(List<Student> list) {
        prefs.edit().putString(KEY_STUDENTS, gson.toJson(list)).apply();
    }
}

/**
 * ======================================================================================
 * ACTIVITÉ DE BASE : BaseActivity
 * Toutes les activités de l'application héritent de cette classe.
 * Elle centralise la barre d'outils, la navigation et le design plein écran.
 * ======================================================================================
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Active le mode plein écran moderne (Edge-to-Edge)
        EdgeToEdge.enable(this);
    }

    /**
     * Configure la barre supérieure et s'assure que le contenu s'adapte au clavier.
     * @param rootView La vue principale du layout de l'activité.
     */
    protected void setupToolbar(View rootView) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) setSupportActionBar(toolbar);

        if (rootView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                // Calcule les marges pour la barre système et le clavier (IME)
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
                // Applique le rembourrage pour que les zones de texte ne soient pas cachées par le clavier
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        // Charge le fichier nav_menu.xml dans la barre supérieure
        getMenuInflater().inflate(R.menu.nav_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Gère les clics sur les éléments du menu (les options sans icônes)
        int id = item.getItemId();
        if (id == R.id.nav_home && !(this instanceof MainActivity)) {
            startActivity(new Intent(this, MainActivity.class));
        } else if (id == R.id.nav_registration && !(this instanceof RegistrationActivity)) {
            startActivity(new Intent(this, RegistrationActivity.class));
        } else if (id == R.id.nav_list && !(this instanceof StudentListActivity)) {
            startActivity(new Intent(this, StudentListActivity.class));
        } else if (id == R.id.nav_about) {
            Toast.makeText(this, "Nox Jael - Gestion Étudiants L2 Info", Toast.LENGTH_SHORT).show();
        }
        return super.onOptionsItemSelected(item);
    }
}
