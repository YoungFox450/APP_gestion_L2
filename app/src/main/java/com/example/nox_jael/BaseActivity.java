package com.example.nox_jael;

import android.content.Context;
import android.content.Intent;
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
import androidx.room.Dao;
import androidx.room.Database;
import androidx.room.Delete;
import androidx.room.Entity;
import androidx.room.Insert;
import androidx.room.PrimaryKey;
import androidx.room.Query;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASSE MODÈLE : Student
 * J'ai transformé cette classe en une "Entité" Room pour qu'elle puisse être stockée en base de données.
 * Chaque étudiant a désormais un ID unique auto-généré.
 */
@Entity(tableName = "students")
class Student implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name, postName, firstName, sex, matricule, photoUri;

    public Student(String name, String postName, String firstName, String sex, String matricule, String photoUri) {
        this.name = name; this.postName = postName; this.firstName = firstName;
        this.sex = sex; this.matricule = matricule; this.photoUri = photoUri;
    }

    // Accesseurs (Getters) et Mutateurs (Setters) nécessaires pour Room
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPostName() { return postName; }
    public void setPostName(String postName) { this.postName = postName; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }
}

/**
 * INTERFACE DAO : StudentDao
 * J'ai créé cette interface pour définir les actions possibles sur ma base de données (Lire, Insérer, Supprimer).
 */
@Dao
interface StudentDao {
    @Query("SELECT * FROM students")
    List<Student> getAll();

    @Insert
    void insert(Student student);

    @Delete
    void delete(Student student);
}

/**
 * BASE DE DONNÉES : AppDatabase
 * C'est ici que je définis la configuration globale de ma base de données Room.
 * J'utilise un singleton pour éviter d'ouvrir plusieurs fois la base de données.
 */
@Database(entities = {Student.class}, version = 1, exportSchema = false)
abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract StudentDao studentDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "nox_jael_db")
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}

/**
 * GESTIONNAIRE DE DONNÉES : StudentData
 * J'ai réécrit ce gestionnaire pour qu'il utilise Room au lieu de SharedPreferences.
 * C'est beaucoup plus robuste et performant pour gérer ma liste d'étudiants.
 */
class StudentData {
    private final StudentDao dao;

    public StudentData(Context context) {
        // J'utilise le singleton pour récupérer mon DAO
        this.dao = AppDatabase.getInstance(context).studentDao();
    }

    // Je récupère tous les étudiants. Je les enveloppe dans une ArrayList
    // pour que l'interface puisse les modifier (suppression) sans bug.
    public List<Student> getStudents() {
        return new ArrayList<>(dao.getAll());
    }

    // J'ajoute un étudiant de manière propre
    public void addStudent(Student s) {
        dao.insert(s);
    }

    // Je supprime un étudiant en le récupérant par sa position.
    public void deleteStudent(int pos) {
        List<Student> list = getStudents();
        if (pos >= 0 && pos < list.size()) {
            dao.delete(list.get(pos));
        }
    }
}

/**
 * ACTIVITÉ DE BASE : BaseActivity
 * Je garde cette classe intacte car elle gère la navigation et l'apparence commune.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // J'active le mode plein écran moderne
        EdgeToEdge.enable(this);
    }

    protected void setupToolbar(View rootView) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) setSupportActionBar(toolbar);

        if (rootView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.nav_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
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
