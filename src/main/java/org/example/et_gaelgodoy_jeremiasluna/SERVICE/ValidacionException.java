package org.example.et_gaelgodoy_jeremiasluna.SERVICE;

public class ValidacionException extends RuntimeException {

    private final String campo;

    public ValidacionException(String campo, String mensaje){
            super(mensaje);
            this.campo = campo;
        }

    public String getCampo(){return  campo;}


}


