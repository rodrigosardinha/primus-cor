package br.gov.rio.cor.primus.dominio;

public enum EnumLogOperacao {

    INCLUSAO("INCLUSÃO"),
    ALTERACAO("ALTERAÇÃO"),
    EXCLUSAO("EXCLUSÃO"),
    ALTERACAO_STATUS("ALTERAÇÃO DE STATUS");

    private String label;

    private EnumLogOperacao(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

}
