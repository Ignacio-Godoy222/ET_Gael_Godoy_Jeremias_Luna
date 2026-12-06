package org.example.et_gaelgodoy_jeremiasluna.SERVICE;

import org.example.et_gaelgodoy_jeremiasluna.DAO.BicicletaDAO;
import org.example.et_gaelgodoy_jeremiasluna.DAO.BicicletaDAOImpl;
import org.example.et_gaelgodoy_jeremiasluna.DAO.ClienteDAO;
import org.example.et_gaelgodoy_jeremiasluna.DAO.ClienteDAOImpl;
import org.example.et_gaelgodoy_jeremiasluna.MODEL.*;
import org.example.et_gaelgodoy_jeremiasluna.bbdd.PersistenciaException;

import java.util.ArrayList;
import java.util.List;

public class BicicletaService {

    public static final String URBANA = Urbana.TIPO;
    public static final String MONTANA = Montanna.TIPO;
    public static final String ELECTRICA = Electrica.TIPO;

    public static final int MAX_ARRENDADAS_POR_CLIENTE = 4;

    public static final int MAX_URBANAS = 10;
    public static final int MAX_MOTANA = 6;
    public static final int MAX_ELECTRICA = 4;

    public static final int ARRIENDOS_PARA_DESCUENTO = 3;
    public static final double DESCUENTO = 0.10;

    //atributos
    private final BicicletaDAO bicicletaDAO = new BicicletaDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();


    private final List<Bicicleta> bicicletas = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();

    //Carga
    public void cargar() throws PersistenciaException {
        List<Cliente> clientesLeidos = clienteDAO.obtenerTodos();
        List<Bicicleta> bicicletasLeidas = bicicletaDAO.obtenerTodos();

        clientes.clear();
        clientes.addAll(clientesLeidos);
        bicicletas.clear();
        bicicletas.addAll(bicicletasLeidas);
    }

    public List<Bicicleta> getBicicletas() {
        return new ArrayList<>(bicicletas);
    }

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes);
    }

    //Clientes

    public void registrarCliente(String nombre, String telefono) throws PersistenciaException {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("nombreCliente " , " Nombre del cliente: no puede estar vacio.");
        }
        if (!Cliente.esTelefonoValido(telefono)) {
            throw new ValidacionException("telefono " , " Teléfono: debe tener exactamente 9 dígitos (ej: 923719479)");
        }

        Cliente cliente = new Cliente(nombre, telefono);
        try {
            clienteDAO.insertar(cliente);
        } catch (PersistenciaException e) {
            recargarSinFallar();
            throw e;
        }
        cargar();
    }

    //Bicicletas

    public void registrarBicicleta(String tipo, String codigo, String marca, String modelo, String anioTexto,
                                   Integer cambios, String suspension, String autonomiaTexto) throws PersistenciaException {
        //Tipo
        if (!URBANA.equals(tipo) && !MONTANA.equals(tipo) && !ELECTRICA.equals(tipo)) {
            throw new ValidacionException("tipo " , " Tipo: debe seleccionar Urbana, Montaña o Eléctrica.");
        }


        //Codigo
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("codigo " , " Código: no puede estar vació.");
        }
        String prefijo = prefijoDe(tipo);
        if (!Bicicleta.esCodigoValido(codigo, prefijo)) {
            throw new ValidacionException("codigo " , "Código: para " + tipo + " debe ser la letra " + prefijo
                    + " seguida de tres dígitos (ej: " + prefijo + "104).");
        }
        if (buscarPorCodigo(codigo.trim()) != null){
            throw new ValidacionException("codigo" , "Codigo: ya existe una bicicleta con el código " + codigo.trim() + ".");
        }


        //marca y modelo
        if (marca == null || marca.isBlank()) {
            throw new ValidacionException("marca " , "Marca: este campo no puede estar vacio.");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new ValidacionException("modelo " , "Modelo: este campo no puede estar vacio.");
        }

        //anio
        int anio = leerEntero(anioTexto, "anio", "Año: debe ser un número entero (ej: 2022).");
        if (anio < Bicicleta.ANIO_MINIMO || anio > Bicicleta.ANIO_ACTUAL) {
            throw new ValidacionException("anio" , "Año: debe estar entre (" + Bicicleta.ANIO_MINIMO + " y " + Bicicleta.ANIO_ACTUAL + ").");
        }
        validarCapacidad(tipo);

        Bicicleta bicicleta;
        if (URBANA.equals(tipo)) {
            if (cambios == null || cambios < Urbana.CAMBIOS_MINIMO || cambios > Urbana.CAMBIOS_MAXIMO) {
                throw new ValidacionException("cambios " , "Cambios: Este campo debe estar entre (" + Urbana.CAMBIOS_MINIMO + " y " + Urbana.CAMBIOS_MAXIMO + ").");
            }
            bicicleta = new Urbana(codigo, marca, modelo, anio, cambios);

        } else if (MONTANA.equals(tipo)) {
            if (suspension == null || suspension.isBlank()) {
                throw new ValidacionException("suspension" , "Suspensión: seleccione rígida, delantera o doble. ");
            }
            bicicleta = new Montanna(codigo, marca, modelo, anio, suspension);
        } else {
            int autonomia = leerEntero(autonomiaTexto, "autonomia", "Autonomia: debe ser un número de km (ej: 60).");
            if (autonomia < Electrica.AUTONOMIA_MINIMA || autonomia > Electrica.AUTONOMIA_MAXIMA) {
                throw new ValidacionException("autonomia" , "Autonomia: debe estar entre (" + Electrica.AUTONOMIA_MINIMA + " y " + Electrica.AUTONOMIA_MAXIMA + ").");
            }
            bicicleta = new Electrica(codigo, marca, modelo, anio, autonomia);
        }

        //guardar
        try {
            bicicletaDAO.insertar(bicicleta);
        } catch (PersistenciaException e) {
            recargarSinFallar();
            throw e;
        }
        cargar();
    }

    //arriendo y estados

    public void arrendar(Bicicleta bicicleta, Cliente cliente, String diasTexto) throws PersistenciaException {
        validarSeleccion(bicicleta);
        if (!Bicicleta.ESTADO_DISPONIBLE.equals(bicicleta.getEstado())) {
            throw new ValidacionException("tabla " , "Solo se puede arrendar una bicicleta Disponible (" + bicicleta.getCodigo() + " está " + bicicleta.getEstado() + ").");
        }
        if (cliente == null){

            throw new ValidacionException("cliente " , "Cliente: Seleccione el cliente que arrienda.");
        }
        int dias =leerEntero(diasTexto, "dias", "Días: debe ser un número entero (ej: 12).");
        if (dias < 1){
            throw new ValidacionException("dias " , "Días: debe ser 1 o mas.");
        }
        if(contarArrendadas(cliente) >= MAX_ARRENDADAS_POR_CLIENTE){
            throw new ValidacionException("cliente" , " Cliente: " + cliente.getNombreCompleto() + " ya tiene " + MAX_ARRENDADAS_POR_CLIENTE + " bicicletas arrendadas (máximo permitido).");
        }

        bicicleta.arrendar(cliente, dias);
        guardarCambio(bicicleta);
    }



    public void devolver(Bicicleta bicicleta) throws PersistenciaException{
        validarSeleccion(bicicleta);
        if (!Bicicleta.ESTADO_ARRENDADA.equals(bicicleta.getEstado())){
            throw new ValidacionException("tabla " ,"Solo se puede devolver una Bicicleta Arrendada (" + bicicleta.getCodigo() + " está " + bicicleta.getEstado()+").");

        }
        bicicleta.devolver();
        guardarCambio(bicicleta);
    }

    public void enviarAMantencion(Bicicleta bicicleta) throws PersistenciaException{
        validarSeleccion(bicicleta);
        if (!Bicicleta.ESTADO_DISPONIBLE.equals(bicicleta.getEstado())){
            throw new ValidacionException("tabla" , " Solo se puede enviar a mantención una bicicleta Disponible (" + bicicleta.getCodigo() + " está "+ bicicleta.getEstado() + ").");
        }
        bicicleta.enviarAMantencion();
        guardarCambio(bicicleta);
    }

    public void terminarMantencion(Bicicleta bicicleta)throws PersistenciaException{
        validarSeleccion(bicicleta);
        if (!Bicicleta.ESTADO_EN_MANTENCION.equals(bicicleta.getEstado())){
            throw new ValidacionException("tabla" , " La bicicleta " + bicicleta.getCodigo() + " no esta en Mantención (está " + bicicleta.getEstado() +").");

        }
        validarCapacidad(bicicleta.getTipo());
        bicicleta.terminarMantencion();
        guardarCambio(bicicleta);
    }



    public void eliminar(Bicicleta bicicleta)throws PersistenciaException {
        validarSeleccion(bicicleta);
        if (Bicicleta.ESTADO_ARRENDADA.equals(bicicleta.getEstado())){
            throw new ValidacionException("tabla " , "No se puede eliminar " + bicicleta.getCodigo() + ": está arrendada. Regístrela como devuelta primero.");
        }
        try {
            bicicletaDAO.eliminar(bicicleta.getCodigo());
        }catch (PersistenciaException e){
            recargarSinFallar();
            throw e;
        }
        cargar();
    }

    //valores

    public boolean tieneDescuento(Bicicleta bicicleta){
        return Bicicleta.ESTADO_ARRENDADA.equals(bicicleta.getEstado())
                && bicicleta.getCliente() != null
                && contarArrendadas(bicicleta.getCliente()) >= ARRIENDOS_PARA_DESCUENTO;
    }


    public double valorCalculado(Bicicleta bicleta){
        double valor = bicleta.calcularValorDiario();
        if (tieneDescuento(bicleta)){
            valor = valor*(1 - DESCUENTO);
        }
        return valor;
    }

    public double valorTotalArriendo(Bicicleta bicicleta){
        if (!Bicicleta.ESTADO_ARRENDADA.equals(bicicleta.getEstado())){
            return 0;
        }
        double total = bicicleta.calcularValorArriendo(bicicleta.getDiasArriendo());
        if (tieneDescuento(bicicleta)){
            total = total *(1 - DESCUENTO);
        }
        return total;
    }


    //Indicadores
    public int cantidadBicicletas(){return bicicletas.size();}

    public double sumaValoresCalculados(){
        double suma = 0;
        for(Bicicleta bicicleta : bicicletas){
            suma= suma + valorCalculado(bicicleta);
        }
        return suma;
    }

    //conteos



    public int contarArrendadas(Cliente cliente){
        int cantidad = 0;
        for (Bicicleta bicicleta :bicicletas){
            if (Bicicleta.ESTADO_ARRENDADA.equals(bicicleta.getEstado())
                && bicicleta.getCliente() != null
                && bicicleta.getCliente().getId() == cliente.getId()){cantidad ++;}
        }return cantidad;
    }

    public int contarActivasPorTipo(String tipo){
        int cantidadad = 0;
        for (Bicicleta bicicleta : bicicletas){
            if (bicicleta.getTipo().equals(tipo)
            && !Bicicleta.ESTADO_EN_MANTENCION.equals(bicicleta.getEstado())){
                cantidadad++;
            }
        }
        return cantidadad;
    }

    public int capacidadMaxima(String tipo){
        if (URBANA.equals(tipo)){
            return MAX_URBANAS;
        }else if (MONTANA.equals(tipo)){
            return MAX_MOTANA;
        } else {
            return MAX_ELECTRICA;
        }
    }

    //auxiliares

    private void validarCapacidad(String tipo){
        if (contarActivasPorTipo(tipo) >= capacidadMaxima(tipo)){
            throw new ValidacionException("tipo " , "Capacidad: ya hay " + capacidadMaxima(tipo) + " bicicletas de tipo " +tipo+ " activas (maximo perimitido)." );
        }
    }


    private void validarSeleccion(Bicicleta bicicleta){
        if (bicicleta == null){ throw new ValidacionException("tabla " , "Seleccione una bicicleta en la tabla.");
        }
    }

    private void guardarCambio(Bicicleta bicicleta)throws PersistenciaException{
        try {
            bicicletaDAO.actualizar(bicicleta);
        }catch (PersistenciaException e){
            recargarSinFallar();
            throw e;
        }
        cargar();
    }

    private void recargarSinFallar(){
        try {
            cargar();
        }catch (PersistenciaException e){
            bicicletas.clear();
            clientes.clear();
        }
    }

    private Bicicleta buscarPorCodigo(String codigo){
        for (Bicicleta bicicleta : bicicletas){
            if (bicicleta.getCodigo().equals(codigo)){return bicicleta;
            }
        }
        return null;
    }

    private String prefijoDe(String tipo){
        if (URBANA.equals(tipo)){
            return Urbana.PREFIJO;
        } else if (MONTANA.equals(tipo)) {
            return Montanna.PREFIJO;
        }else {
            return Electrica.PREFIJO;
        }
    }

    private int leerEntero(String texto, String campo, String mensaje) {

        if (texto == null) {
            throw new ValidacionException(campo, mensaje);
        }

        try {
            return Integer.parseInt(texto.trim());

        } catch (NumberFormatException e) {
            throw new ValidacionException(campo, mensaje);
        }
    }
}



