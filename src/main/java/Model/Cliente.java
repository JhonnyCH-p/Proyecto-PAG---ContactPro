package Model;

public class Cliente extends Contacto {
    private String ruc;

    public Cliente(int id, String nombre, String telefono, String correo, boolean activo, String ruc) {
        super(id, nombre, telefono, correo, "Cliente", activo);
        this.ruc = ruc;
    }

    public String getRuc() {
        return this.ruc;
    }
}
