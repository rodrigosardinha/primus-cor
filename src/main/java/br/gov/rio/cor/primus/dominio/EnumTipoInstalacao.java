package br.gov.rio.cor.primus.dominio;

public enum EnumTipoInstalacao {

    COMPETICAO("Competição"),
    MIDIA("Midia"),
    TREINAMENTO("Treinamento"),
    ACOMODACAO("Acomodação"),
    OPERACAO("Operação"),
    SOCIAL("Social"),
    NAO_CLASSIFICADO("Não classificado");
    
    private String label;

    private EnumTipoInstalacao(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

}
