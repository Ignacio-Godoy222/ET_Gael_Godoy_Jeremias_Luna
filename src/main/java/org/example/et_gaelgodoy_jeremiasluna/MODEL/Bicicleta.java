package org.example.et_gaelgodoy_jeremiasluna.MODEL;

public abstract class Bicicleta implements Arrendable{

    //atributos
    private String codigo;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private String estado;
    private Cliente cliente;
    private int diasArriendo;

    //constructor


    protected Bicicleta(String codigo, String marca, String modelo, int anioFabricacion, String estado) {
        this.setCodigo(codigo);
        this.setMarca(marca);
        this.setModelo(modelo);
        this.setAnioFabricacion(anioFabricacion);
        this.setEstado(estado);

    }

    //Setter y Getters
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        this.anioFabricacion = anioFabricacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        this.diasArriendo = diasArriendo;
    }


    //clase abstracta
    @Override
    public abstract double calcularValorArriendo(int diasArriendo);


}
