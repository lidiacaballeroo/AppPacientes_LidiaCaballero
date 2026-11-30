package apppacientes.mibsd;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import android.view.View;
import android.widget.Toast;
import java.util.Random;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    // EditText para introducir el NUHSA del paciente
    EditText ETnuhsa;

    FirebaseDatabase database;
    DatabaseReference puntoAcceso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        // Vincular el EditText del XML con Java
        ETnuhsa = findViewById(R.id.editText);


        database = FirebaseDatabase.getInstance(
                "https://apppacientes-3e424-default-rtdb.europe-west1.firebasedatabase.app"
        );

        puntoAcceso = database.getReference();


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    // Apertura del formulario para introducir los datos del paciente que se va a crear (en vez de crear datos aleatorios)
    public void insertaPaciente(View view) {
        Intent intent = new Intent(MainActivity.this, FormularioPacienteActivity.class);
        startActivity(intent);
    }

    public void buscaPaciente(View view) {
        String nuhsa = ETnuhsa.getText().toString().trim();

        if (nuhsa.isEmpty()) {
            ETnuhsa.setError(getString(R.string.nuhsa_obligatorio));
            return;
        }

        Intent intent = new Intent(MainActivity.this, BuscaActivity.class);
        intent.putExtra(Constantes.nuhsa, nuhsa);
        startActivity(intent);
    }
}


    // Funcion anterior por la que se generaba aleatoriamente pacientes tomando un nombre y dos apellidos de los arrays dados
    /**
    private Paciente generaPacienteAleatorio() {

        final Random random = new Random();

        // Genera un identificador aleatorio
        String nuhsa = Constantes.nuhsa + random.nextInt(9999);

        // Selecciona un grupo sanguíneo aleatorio
        String grupo = Constantes.grupo[
                random.nextInt(Constantes.grupo.length)
                ];

        // Selecciona un nombre aleatorio
        String nombre = Constantes.nombre[
                random.nextInt(Constantes.nombre.length)
                ];

        // Selecciona dos apellidos aleatorios
        String apellidos = Constantes.apellido[
                random.nextInt(Constantes.apellido.length)
                ] + " " + Constantes.apellido[
                random.nextInt(Constantes.apellido.length)
                ];

        return new Paciente(nombre, apellidos, grupo, nuhsa);
    }


    public void insertaPaciente(View view) {

        // Genera un paciente aleatorio
        Paciente paciente = generaPacienteAleatorio();

        // Guardam el paciente en Firebase
        puntoAcceso.child(Constantes.pacientes)
                .child(paciente.getNuhsa())
                .setValue(paciente);

        // Guarda el paciente según su grupo sanguíneo
        puntoAcceso.child(paciente.getGrupoSanguineo())
                .child(paciente.getNuhsa())
                .setValue(paciente);

        // Mouestra los datos del paciente generado
        Toast.makeText(
                this,
                paciente.toString(),
                Toast.LENGTH_LONG
        ).show();
    }


    public void buscaPaciente(View view) {

        // Recupera el NUHSA introducido
        String nuhsa = ETnuhsa.getText().toString();

        // Crea el Intent hacia BuscaActivity
        Intent intent = new Intent(
                MainActivity.this,
                BuscaActivity.class
        );

        // Envia el NUHSA
        intent.putExtra(Constantes.nuhsa, nuhsa);

        // Abre la segunda pantalla
        startActivity(intent);
    }


} **/