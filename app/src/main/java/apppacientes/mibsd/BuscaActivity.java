
package apppacientes.mibsd;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import android.content.Intent;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;

import java.util.HashMap;
import java.util.Map;

public class BuscaActivity extends AppCompatActivity {

    // Atributos de la clase
    String nuhsa;
    TextView nombre, apellidos, grupoSanguineo;
    FirebaseDatabase database;
    DatabaseReference puntoAcceso;

    // Variables añadidas para editar y eliminar.
    private DatabaseReference raiz;
    private ValueEventListener listenerPaciente;
    private Paciente pacienteActual;
    private Button btnEditar, btnEliminar;
    private boolean eliminando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busca);

        // Recupera el NUHSA de la Activity anterior
        nuhsa = getIntent().getStringExtra(Constantes.nuhsa);

        // Recupera las vistas del XML
        nombre = findViewById(R.id.tvNombre);
        apellidos = findViewById(R.id.tvApellidos);
        grupoSanguineo = findViewById(R.id.tvGrupoSanguineo);

        // Edita o elimina el registro encontrado
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);

        // Comprueba que hay un NUHSA
        if (nuhsa == null || nuhsa.trim().isEmpty()) {
            Toast.makeText(this,
                    R.string.paciente_no_encontrado,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        database = FirebaseDatabase.getInstance(
                "https://apppacientes-3e424-default-rtdb.europe-west1.firebasedatabase.app"
        );

        // Referencia a la raíz de la base de datos
        raiz = database.getReference();

        // Referencia al paciente buscado
        puntoAcceso = raiz.child(Constantes.pacientes).child(nuhsa);

        // Listener de lectura del paciente, comprobando que no se ha eliminado
        listenerPaciente = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()) {
                    if (!eliminando) {
                        Toast.makeText(BuscaActivity.this,
                                R.string.paciente_no_encontrado, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    return;
                }

                pacienteActual = dataSnapshot.getValue(Paciente.class);
                if (pacienteActual != null) {
                    nombre.setText(pacienteActual.getNombre());
                    apellidos.setText(pacienteActual.getApellidos());
                    grupoSanguineo.setText(pacienteActual.getGrupoSanguineo());
                    btnEditar.setEnabled(true);
                    btnEliminar.setEnabled(true);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(BuscaActivity.this,
                        R.string.error_busqueda, Toast.LENGTH_LONG).show();
            }
        };
        puntoAcceso.addValueEventListener(listenerPaciente);
    }

    // Mismo formulario que el de alta, pero en modo edición
    public void editarPaciente(View view) {
        if (pacienteActual == null) return;

        Intent intent = new Intent(BuscaActivity.this, FormularioPacienteActivity.class);
        intent.putExtra(Constantes.nuhsa, nuhsa);
        startActivity(intent);
    }

    // Confirmación antes de borrar
    public void eliminarPaciente(View view) {
        if (pacienteActual == null || eliminando) return;

        new AlertDialog.Builder(this)
                .setTitle(R.string.eliminar_paciente)
                .setMessage(R.string.confirmar_eliminacion)
                .setNegativeButton(R.string.cancelar, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    eliminando = true;
                    btnEditar.setEnabled(false);
                    btnEliminar.setEnabled(false);

                    Map<String, Object> cambios = new HashMap<>();
                    cambios.put(Constantes.pacientes + "/" + nuhsa, null);
                    cambios.put(pacienteActual.getGrupoSanguineo() + "/" + nuhsa, null);

                    raiz.updateChildren(cambios).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, R.string.paciente_eliminado,
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            eliminando = false;
                            btnEditar.setEnabled(true);
                            btnEliminar.setEnabled(true);
                            Toast.makeText(this, R.string.error_operacion,
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        if (puntoAcceso != null && listenerPaciente != null) {
            puntoAcceso.removeEventListener(listenerPaciente);
        }
        super.onDestroy();
    }
}
