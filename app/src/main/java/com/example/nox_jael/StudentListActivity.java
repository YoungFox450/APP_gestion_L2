package com.example.nox_jael;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * ======================================================================================
 * ACTIVITÉ DE LISTE : StudentListActivity
 * Affiche la liste complète des étudiants stockés. Permet également la suppression.
 * Contient son propre adaptateur pour centraliser le code dans un seul fichier.
 * ======================================================================================
 */
public class StudentListActivity extends BaseActivity {

    private StudentData dataStorage; // Gestionnaire de stockage (lecture/écriture)
    private List<Student> studentsList; // Liste des étudiants chargée en mémoire
    private ListAdapter listAdapter; // Lien entre les données et le RecyclerView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);
        
        // 1. Initialise la barre de titre et adapte l'écran aux barres système (Insets)
        setupToolbar(findViewById(R.id.list_root));

        // 2. Charge les données depuis la mémoire interne du téléphone (SharedPreferences)
        dataStorage = new StudentData(this);
        studentsList = dataStorage.getStudents();

        // 3. Configure le RecyclerView (la liste visuelle déroulante)
        RecyclerView rv = findViewById(R.id.recyclerViewStudents);
        // Utilise un gestionnaire de mise en page linéaire (un élément sous l'autre)
        rv.setLayoutManager(new LinearLayoutManager(this));
        
        // 4. Crée l'adaptateur et le branche au RecyclerView
        listAdapter = new ListAdapter();
        rv.setAdapter(listAdapter);
    }

    /**
     * ADAPTATEUR INTERNE : Gère la création et le remplissage de chaque ligne d'étudiant.
     * Cette classe transforme les objets "Student" en éléments graphiques réels.
     */
    private class ListAdapter extends RecyclerView.Adapter<ListAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // "Gonfle" le layout XML d'un élément étudiant pour créer la vue
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            // Récupère les données de l'étudiant à la position demandée
            Student s = studentsList.get(position);
            
            // Remplit les champs textes de la ligne
            holder.txtPos.setText(String.valueOf(position + 1));
            // Affiche le Nom Complet formaté
            holder.txtName.setText(s.getName().toUpperCase() + " " + s.getPostName() + " " + s.getFirstName());
            holder.txtMat.setText("Matricule : " + s.getMatricule());
            holder.txtSex.setText("Sexe : " + s.getSex());

            // Chargement de l'image de l'étudiant
            if (s.getPhotoUri() != null && !s.getPhotoUri().isEmpty()) {
                // Si une photo existe, on utilise son chemin de fichier
                holder.img.setImageURI(Uri.parse(s.getPhotoUri()));
            } else {
                // Sinon, on met une icône de galerie par défaut
                holder.img.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // GESTION DU BOUTON SUPPRIMER
            holder.btnDel.setOnClickListener(v -> {
                // Utilisation de getBindingAdapterPosition() pour avoir la position réelle au moment du clic
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    // 1. Supprime l'étudiant de la sauvegarde permanente sur le disque
                    dataStorage.deleteStudent(currentPos);
                    // 2. Retire l'étudiant de la liste active en mémoire vive
                    studentsList.remove(currentPos);
                    // 3. Notifie l'adaptateur pour rafraîchir l'affichage visuel
                    notifyItemRemoved(currentPos);
                    // Met à jour les numéros des éléments restants
                    notifyItemRangeChanged(currentPos, studentsList.size() - currentPos);
                    
                    Toast.makeText(StudentListActivity.this, "Étudiant supprimé avec succès.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override
        public int getItemCount() {
            // Retourne le nombre total d'étudiants à afficher
            return studentsList.size();
        }

        /**
         * ViewHolder : Mémorise les vues d'une ligne pour accélérer l'affichage.
         */
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtPos, txtName, txtMat, txtSex;
            ImageView img;
            ImageButton btnDel;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                // Recherche et lie les composants graphiques du fichier XML
                txtPos = itemView.findViewById(R.id.txtNumber);
                txtName = itemView.findViewById(R.id.txtNameItem);
                txtMat = itemView.findViewById(R.id.txtMatriculeItem);
                txtSex = itemView.findViewById(R.id.txtSexItem);
                img = itemView.findViewById(R.id.imgStudentItem);
                btnDel = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}
