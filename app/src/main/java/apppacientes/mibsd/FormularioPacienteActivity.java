package apppacientes.mibsd;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class FormularioPacienteActivity extends AppCompatActivity {

    private EditText etNombre, etApellidos;
    private Spinner spinnerGrupo;
    private TextView tvTitulo, tvNuhsa;
    private Button btnGuardar;
    private DatabaseReference raiz;

    private String nuhsaEdicion;
    private Paciente pacienteOriginal;
    private boolean modoEdicion;
    private boolean guardando = false;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_paciente);

        etNombre = findViewById(R.id.etNombre);
        etApellidos = findViewById(R.id.etApellidos);
        spinnerGrupo = findViewById(R.id.spinnerGrupo);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvNuhsa = findViewById(R.id.tvNuhsa);
        btnGuardar = findViewById(R.id.btnGuardar);

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, Constantes.grupo);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGrupo.setAdapter(adaptador);

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://apppacientes-3e424-default-rtdb.europe-west1.firebasedatabase.app"
        );
        raiz = database.getReference();

        // Con NUHSA recibido: editar datos del paciente
        // Sin NUHSA: crear un paciente nuevo con esos datos
        nuhsaEdicion = getIntent().getStringExtra(Constantes.nuhsa);
        modoEdicion = nuhsaEdicion != null && !nuhsaEdicion.trim().isEmpty();

        if (modoEdicion) {
            tvTitulo.setText(R.string.editar_paciente);
            tvNuhsa.setText(nuhsaEdicion);
            btnGuardar.setEnabled(false);
            cargarPaciente();
        } else {
            tvTitulo.setText(R.string.crear_paciente);
            tvNuhsa.setText(R.string.nuhsa_automatico);
        }
    }

    private void cargarPaciente() {
        raiz.child(Constantes.pacientes).child(nuhsaEdicion)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        pacienteOriginal = snapshot.getValue(Paciente.class);
                        if (pacienteOriginal == null) {
                            Toast.makeText(FormularioPacienteActivity.this,
                                    R.string.paciente_no_encontrado,
                                    Toast.LENGTH_LONG).show();
                            finish();
                            return;
                        }

                        etNombre.setText(pacienteOriginal.getNombre());
                        etApellidos.setText(pacienteOriginal.getApellidos());
                        int indice = Arrays.asList(Constantes.grupo)
                                .indexOf(pacienteOriginal.getGrupoSanguineo());
                        if (indice >= 0) spinnerGrupo.setSelection(indice);
                        btnGuardar.setEnabled(true);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(FormularioPacienteActivity.this,
                                R.string.error_busqueda, Toast.LENGTH_LONG).show();
                    }
                });
    }

    public void guardarPaciente(View view) {
        if (guardando) return;

        String nombre = etNombre.getText().toString().trim();
        String apellidos = etApellidos.getText().toString().trim();
        String grupo = spinnerGrupo.getSelectedItem().toString();

        if (nombre.isEmpty()) {
            etNombre.setError(getString(R.string.campo_obligatorio));
            return;
        }
        if (apellidos.isEmpty()) {
            etApellidos.setError(getString(R.string.campo_obligatorio));
            return;
        }

        guardando = true;
        btnGuardar.setEnabled(false);

        if (modoEdicion) {
            if (pacienteOriginal == null) {
                restaurarBoton();
                return;
            }
            Paciente modificado = new Paciente(nombre, apellidos, grupo, nuhsaEdicion);
            guardarEnFirebase(modificado, pacienteOriginal.getGrupoSanguineo());
        } else {
            // Se genera aleatoriamente un NUHSA para el paciente creado
            crearConNuhsaAleatorio(nombre, apellidos, grupo, 0);
        }
    }

    private void crearConNuhsaAleatorio(String nombre, String apellidos,
                                        String grupo, int intentos) {
        if (intentos >= 12) {
            Toast.makeText(this, R.string.error_generar_nuhsa, Toast.LENGTH_LONG).show();
            restaurarBoton();
            return;
        }

        // Nuhsa con seis cifras aleatorias segudas de "Nuhsa"
        String id = Constantes.nuhsa + (100000 + random.nextInt(900000));

        // Comprobación para no asignar un Nuhsa bajo el que ya hay identificado un paciente
        raiz.child(Constantes.pacientes).child(id).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        crearConNuhsaAleatorio(nombre, apellidos, grupo, intentos + 1);
                    } else {
                        Paciente nuevo = new Paciente(nombre, apellidos, grupo, id);
                        guardarEnFirebase(nuevo, null);
                    }
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(this, R.string.error_operacion,
                            Toast.LENGTH_LONG).show();
                    restaurarBoton();
                });
    }

    private void guardarEnFirebase(Paciente paciente, String grupoAnterior) {
        String id = paciente.getNuhsa();
        String grupoActual = paciente.getGrupoSanguineo();

        Map<String, Object> cambios = new HashMap<>();
        cambios.put(Constantes.pacientes + "/" + id, paciente);
        cambios.put(grupoActual + "/" + id, paciente);

        // Eliminar la copia antigua si cambia el grupo sanguíneo (en caso de error al introducirlo)
        if (grupoAnterior != null && !grupoAnterior.equals(grupoActual)) {
            cambios.put(grupoAnterior + "/" + id, null);
        }

        raiz.updateChildren(cambios).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (modoEdicion) {
                    Toast.makeText(this, R.string.paciente_modificado,
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    // Muestra en pantalla el NUHSA del paciente para poder buscarlo posteriormente
                    tvNuhsa.setText(id);
                    etNombre.setEnabled(false);
                    etApellidos.setEnabled(false);
                    spinnerGrupo.setEnabled(false);
                    Toast.makeText(this, R.string.paciente_guardado,
                            Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, R.string.error_operacion,
                        Toast.LENGTH_LONG).show();
                restaurarBoton();
            }
        });
    }

    private void restaurarBoton() {
        guardando = false;
        btnGuardar.setEnabled(true);
    }

    public void volver(View view) {
        finish();
    }
}
