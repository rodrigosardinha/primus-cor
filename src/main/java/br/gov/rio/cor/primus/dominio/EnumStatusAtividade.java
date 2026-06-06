package br.gov.rio.cor.primus.dominio;

public enum EnumStatusAtividade {

    AGUARDANDO("Aguardando"),
    EM_ANDAMENTO("Em andamento"),
//    ATRASADA("Atrasada"),
    INICIADA("Iniciada"),
    CONCLUIDA("Concluída"),
    NAO_REALIZADA("Não realizada"),
    SEM_INFORMACAO("Sem informação");
    
    private String label;

    private EnumStatusAtividade(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
