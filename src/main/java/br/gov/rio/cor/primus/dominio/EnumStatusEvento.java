package br.gov.rio.cor.primus.dominio;

public enum EnumStatusEvento {

    ABERTO("Aberto","evento_aberto"),
    FECHADO("Fechado","evento_fechado");
    
    private String label;
    private String estilo;

    private EnumStatusEvento(String label, String estilo) {
        this.label = label;
        this.estilo = estilo;
    }

    public String getLabel() {
        return label;
    }
    
    public String getEstilo() {
        return estilo;
    }
}
