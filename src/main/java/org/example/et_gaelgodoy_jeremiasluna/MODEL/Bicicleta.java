package org.example.et_gaelgodoy_jeremiasluna.MODEL;

public abstract class Bicicleta implements Arrendable{

    //Constantantes

    public static final int ANIO_MINIMO = 2015;
    public static final int ANIO_ACTUAL = 2026;

    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_ARRENDADA = "Arrendada";
    public static final String ESTADO_EN_MANTENCION = "En mantencion";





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

        this.estado = ESTADO_DISPONIBLE;
        this.cliente = null;
        this.diasArriendo = 0;
    }

    //Setter y Getters
    public String getCodigo() {return codigo;}

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank() ){
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        if(!esCodigoValido(codigo, getPrefijo())){
            throw new IllegalArgumentException("El código de una bicicleta " + getTipo()
                                                + " debe ser la  letra " + getPrefijo() +
                                                " seguida de tres dígitos (ej: "+ getPrefijo()
                                                + "104).");
        }
        this.codigo = codigo.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()){
            throw  new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca =marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()){
            throw  new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < ANIO_MINIMO || anioFabricacion > ANIO_ACTUAL){
            throw new IllegalArgumentException("El año de fabricación debe estar entre " +
                                                ANIO_MINIMO + " y " + ANIO_ACTUAL + ".");
        }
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


    //clase abstracta de la interfaz y de Bicicleta

    public abstract String getTipo();
    public abstract String getPrefijo();

    public abstract double calcularValorDiario();

    public abstract String getDetalle();

    @Override
    public double calcularValorArriendo(int dias){
        if(dias < 1){
            throw new IllegalArgumentException("La cantidad de días debe ser  1 o mas.");
        }
        return  calcularValorDiario() * dias;
    }


    //Cambios de estado

    public void arrendar(Cliente cliente, int dias){

        if (!ESTADO_DISPONIBLE.equals(estado)){
                throw new IllegalArgumentException("Solo se puede arrendar una bicicleta Disponible (está "+ estado+ ").");
        }
        if (cliente == null){
            throw new IllegalArgumentException("Debe indicar el cliente que arrienda.");
        }
        if(dias <1){
            throw new IllegalArgumentException("La cantidad de días debe ser 1 o más.");
        }
        this.cliente = cliente;
        this.diasArriendo = dias;
        this.estado = ESTADO_ARRENDADA;
    }

    public void devolve(){
        if(!ESTADO_ARRENDADA.equals(estado)){
            throw new IllegalArgumentException("Solo se puede devolver una bicicleta Arrendada (está " + estado+ ").");
        }
        this.cliente = null;
        this.diasArriendo = 0;
        this.estado = ESTADO_DISPONIBLE;
    }

    public void enviarAMantencion(){
        if (!ESTADO_DISPONIBLE.equals(estado)){
            throw new IllegalArgumentException("Solo se puede enviar a mantención una bicicleta Disponible (está "+ estado + ").");
        }
        this.estado = ESTADO_EN_MANTENCION;
    }

    public void terminarMantencion(){
        if(!ESTADO_EN_MANTENCION.equals(estado)){
            throw  new IllegalArgumentException("La bicicleta no está En Mantención (esta "+ estado+").");
        }
        this.estado = ESTADO_DISPONIBLE;
    }


    //Solo lo lee el dao
    public void restaurarEstado(String estado, Cliente cliente, int dias){
        if (ESTADO_ARRENDADA.equals(estado)){
            if (cliente == null || dias < 1) {
                throw new IllegalArgumentException("Una bicicleta Arrendada debe tener Cliente y Días.");
            }
            this.estado = estado;
            this.cliente = cliente;
            this.diasArriendo = dias;
        } else if (ESTADO_DISPONIBLE.equals(estado) || ESTADO_EN_MANTENCION.equals(estado)){
            this.estado = estado;
            this.cliente = null;
            this.diasArriendo = 0;
        }else{
            throw new IllegalArgumentException("Estado desconocido: "+ estado);
        }

    }


    //Validación codigo

    public static boolean esCodigoValido(String codigo, String prefijo){
        if(codigo == null){
            return false;
        }
        String limpio = codigo.trim();
        if (limpio.length() != 4){
            return false;
        }
        if (!limpio.startsWith(prefijo)){
            return false;
        }
        for (int i = 1; i < limpio.length(); i++){
            char letra = limpio.charAt(i);
            if (letra < '0' || letra > '9'){
                return false;
            }
        }
        return true;
    }
    @Override
    public String toString(){return codigo +" (" +getTipo()+") "+ marca +" "+ modelo; }
}
