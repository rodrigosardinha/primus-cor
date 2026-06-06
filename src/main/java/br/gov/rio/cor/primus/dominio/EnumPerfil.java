package br.gov.rio.cor.primus.dominio;

public enum EnumPerfil {

    ADMINISTRADOR("Administrador"),
    COORDENADOR("Coordenador"),
    OPERADOR("Operador"),
    OBSERVADOR("Observador");
    
    private String label;

    private EnumPerfil(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

}
