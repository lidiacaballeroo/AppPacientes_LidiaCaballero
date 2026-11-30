package apppacientes.mibsd;
import com.google.firebase.database.Exclude;

public class Paciente {

    //Atributos del paciente
    private String nombre;
    private String apellidos;
    private String grupoSanguineo;
    private String nuhsa;

    //Constructor vacío necesario para Firebase
    public Paciente() {
    }

    //Constructor con los datos del paciente
    public Paciente(String nombre, String apellidos,
                    String grupoSanguineo, String nuhsa) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.grupoSanguineo = grupoSanguineo;
        this.nuhsa = nuhsa;
    }

    //Métodos para consultar los atributos (get)
    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getGrupoSanguineo() {
        return grupoSanguineo;
    }

    public String getNuhsa() {
        return nuhsa;
    }

    //Métodos para modificar los atributos (set)
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public void setGrupoSanguineo(String grupoSanguineo) {
        this.grupoSanguineo = grupoSanguineo;
    }

    public void setNuhsa(String nuhsa) {
        this.nuhsa = nuhsa;
    }

    @Exclude
    @Override
    public String toString() {
        return "Paciente{" +
                "nombre='" + nombre + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", grupoSanguineo='" + grupoSanguineo + '\'' +
                ", nuhsa='" + nuhsa + '\'' +
                '}';
    }

}
