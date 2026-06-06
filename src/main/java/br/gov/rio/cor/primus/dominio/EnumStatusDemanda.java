package br.gov.rio.cor.primus.dominio;

public enum EnumStatusDemanda {

    ABERTA("Aberta"),
    CONCLUIDA("Concluída");
    
    private String label;

    private EnumStatusDemanda(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
