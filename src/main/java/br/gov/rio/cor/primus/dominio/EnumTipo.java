package br.gov.rio.cor.primus.dominio;

public enum EnumTipo {

    ATIVIDADE("Atividades"),
    DEMANDA("Demandas"),
    ATIVIDADE_DEMANDA("Atividades e Demandas");

    private String label;

    EnumTipo(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
