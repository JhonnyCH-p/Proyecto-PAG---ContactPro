package Model;

public class Proveedor extends Contacto {
    private String empresa;
    private String ruc;

    // Constructor con empresa y ruc
    public Proveedor(int id, String nombre, String telefono, String correo, boolean activo, String empresa, String ruc) {
        super(id, nombre, telefono, correo, "Proveedor", activo);
        this.empresa = empresa;
        this.ruc = ruc;
    }

    // Constructor solo con empresa (compatibilidad con código antiguo)
    public Proveedor(int id, String nombre, String telefono, String correo, boolean activo, String empresa) {
        super(id, nombre, telefono, correo, "Proveedor", activo);
        this.empresa = empresa;
        this.ruc = "";
    }

    public String getEmpresa() {
        return this.empresa;
    }

    public String getRuc() {
        return this.ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }
}