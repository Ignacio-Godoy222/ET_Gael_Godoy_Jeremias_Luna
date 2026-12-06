package org.example.et_gaelgodoy_jeremiasluna.MODEL;

public class Montanna extends Bicicleta{


    //constantes

    public static final String TIPO = "Montaña";
    public static final String PREFIJO = "M";

    public static final String SUSPENSION_RIGIDA ="Rígido";
    public static final String SUSPENSION_DELANTERA = "Delantera";
    public static final String SUSPENSION_DOBLE = "Doble";

    public static final double VALOR_BASE = 12000;
    public static final double RECARGO_DOBLE = 3000;

    //atributo propio

    private String suspension;



    //constructor

    private Montanna(String codigo, String marca, String modelo, int anioFabricacion, String estado, String suspension) {
        super(codigo, marca, modelo, anioFabricacion, estado);
        this.setSuspension(suspension);
    }


    //métodos abstractos implementados

    @Override
    public String getTipo() {return TIPO;}

    @Override
    public String getPrefijo() {return PREFIJO;}

    @Override
    public double calcularValorDiario() {
        double valor = VALOR_BASE;
        if (SUSPENSION_DOBLE.equals(getSuspension())){
            valor = valor + RECARGO_DOBLE;
        }
        return  valor;
    }

    @Override
    public String getDetalle() {
        return "Suspensión" + getSuspension();
    }


    //getters y setters

    public String getSuspension() {
        return suspension;
    }

    public void setSuspension(String suspension) {
        if (SUSPENSION_RIGIDA.equals(suspension) || SUSPENSION_DELANTERA.equals(suspension)|| SUSPENSION_DOBLE.equals(suspension)){
            this.suspension = suspension;
        }else{
            throw new IllegalArgumentException("Debe seleccionar la suspension (rígida, delantera, doble).") ;
        }
    }


}
