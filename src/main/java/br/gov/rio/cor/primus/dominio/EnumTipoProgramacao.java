package br.gov.rio.cor.primus.dominio;

public enum EnumTipoProgramacao {

    SOB_DEMANDA("Sob Demanda"),
    RECORRENTE("Recorrente");
    
    private String label;

    private EnumTipoProgramacao(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

}
