package Model;

public class Contacto {
    protected int id;
    protected String nombre;
    protected String telefono;
    protected String correo;
    protected String categoria;
    protected boolean activo;
    protected boolean favorito = false;

    public Contacto(int id, String nombre, String telefono, String correo, String categoria, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.categoria = categoria;
        this.activo = activo;
    }

    // Getters
    public int getId() {
        return this.id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public String getTelefono() {
        return this.telefono;
    }

    public String getCorreo() {
        return this.correo;
    }

    public String getCategoria() {
        return this.categoria;
    }

    public boolean isActivo() {
        return this.activo;
    }

    public boolean isFavorito() {
        return favorito;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }
}