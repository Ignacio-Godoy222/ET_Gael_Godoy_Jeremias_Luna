package org.example.et_gaelgodoy_jeremiasluna.MODEL;

public class Cliente {


    public static final int DIGITOS_TELEFONO = 9;

    //atributos
    private int id;
    private String nombreCompleto;
    private String telefono;


    //constructor
    public Cliente(int id, String nombreCompleto, String telefono) {
        this.setNombreCompleto(nombreCompleto);
        this.setTelefono(telefono);
    }




    //getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0){
            throw new IllegalArgumentException("El identificador del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()){
            throw new IllegalArgumentException("El nombre completo del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (!esTelefonoValido(telefono)){
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }


    //validación de telefono
    public static boolean esTelefonoValido (String telefono){
        if(telefono == null){
            return false;
        }
        String limpio =telefono.trim();
        if (limpio.length() != DIGITOS_TELEFONO){
            return false;
        }
        for (int i = 0; i < limpio.length(); i++){
            char letra = limpio.charAt(i);
            if (letra < '0' || letra > '9'){
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString(){return nombreCompleto +  " (" + telefono + ")"; }

}
