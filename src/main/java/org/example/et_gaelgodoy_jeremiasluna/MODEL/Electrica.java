package org.example.et_gaelgodoy_jeremiasluna.MODEL;

public class Electrica extends Bicicleta {

    //constantes
    public static final String TIPO = "Electrica";
    public static final String PREFIJO = "E";

    public static final int AUTONOMIA_MINIMA=20;
    public static final int AUTONOMIA_MAXIMA =120;

    public static final double VALOR_BASE = 20000;
    public static final double RECARGO_AUTONOMIA = 4000;

    public static final int UMBRAL_AUTONOMIA = 80;



    //atributo propio
    private int autonomiaKm;



    //constructor


    private Electrica(String codigo, String marca, String modelo, int anioFabricacion, String estado, int autonomiaKm) {
        super(codigo, marca, modelo, anioFabricacion, estado);
        this.setAutonomiaKm(autonomiaKm);
    }


    //Métodos Abstractos Implementados

    @Override
    public String getTipo() {return TIPO;}

    @Override
    public String getPrefijo() {return PREFIJO;}

    @Override
    public double calcularValorDiario() {
        double valor = VALOR_BASE;
        if (getAutonomiaKm() > UMBRAL_AUTONOMIA){
            valor = valor + RECARGO_AUTONOMIA;
        }
        return  valor;
    }

    @Override
    public String getDetalle() {return getAutonomiaKm() +  " km de autonomia";}



    //getters y setters
    public int getAutonomiaKm() {
        return autonomiaKm;
    }

    public void setAutonomiaKm(int autonomiaKm) {
        if (autonomiaKm < AUTONOMIA_MAXIMA || autonomiaKm > AUTONOMIA_MAXIMA){
            throw new IllegalArgumentException("La autonomía debe estar estar entre ("
            + AUTONOMIA_MINIMA + " y "+ AUTONOMIA_MAXIMA + "). ");
        }
        this.autonomiaKm = autonomiaKm ;
    }



}
