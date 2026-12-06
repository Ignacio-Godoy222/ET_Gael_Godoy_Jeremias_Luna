package org.example.et_gaelgodoy_jeremiasluna.MODEL;

public class Urbana extends Bicicleta  {

    //constantes
    public static final String TIPO = "Urbana";
    public static final String PREFIJO = "U";

    public static final double VALOR_BASE = 8000;
    public static final double RECARGO_CAMBIOS = 2000;

    public static final int CAMBIOS_MINIMO =1;
    public static final int CAMBIOS_MAXIMO =7;

    public static final int UMBRAL_CAMBIOS = 5;


    //atributo propio
    private int cambios;

    //constructor

    private Urbana(String codigo, String marca, String modelo, int anioFabricacion, String estado, int cambios) {
        super(codigo, marca, modelo, anioFabricacion, estado);
        this.setCambios(cambios);
    }


    //metodos abstractos

    @Override
    public String getTipo() {return TIPO;}

    @Override
    public String getPrefijo() {return PREFIJO;}

    @Override
    public double calcularValorDiario() {
        double valor = VALOR_BASE;
        if (getCambios() > UMBRAL_CAMBIOS) {
            valor = valor + RECARGO_CAMBIOS;
        }
        return valor;
    }

    @Override
    public String getDetalle() {return getCambios() + " cambios";}



//getters y setters

public int getCambios() {
    return cambios;
}

public void setCambios(int cambios) {
    if (cambios < CAMBIOS_MINIMO || cambios > CAMBIOS_MAXIMO){
        throw new IllegalArgumentException("Los cambios deben estar entre (" +
                CAMBIOS_MINIMO + " y " + CAMBIOS_MAXIMO);
        }
        this.cambios = cambios ;
    }

}