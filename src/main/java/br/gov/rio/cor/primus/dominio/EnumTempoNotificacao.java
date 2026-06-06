package br.gov.rio.cor.primus.dominio;

public enum EnumTempoNotificacao {

    MINUTO_0("Na hora", 0, null, null),
    MINUTO_5("05 minutos antes", 5, null, null),
    MINUTO_10("10 minutos antes", 10, null, null),
    MINUTO_15("15 minutos antes", 15, null, null),
    MINUTO_30("30 minutos antes", 30, null, null),
    HORA_1("01 hora antes", 60, null, null),
    DIA_1("01 dia antes", 1440, null, null),
    CONCLUIDA("Status: Concluída", null, EnumStatusAtividade.CONCLUIDA, EnumStatusDemanda.CONCLUIDA),
    INICIADA("Status: Iniciada", null, EnumStatusAtividade.INICIADA, EnumStatusDemanda.ABERTA);

    private final String descricao;
    private final Integer minutos;
    private EnumStatusAtividade statusAtividade;
    private EnumStatusDemanda statusDemanda;

    EnumTempoNotificacao(String descricao, Integer minutos, EnumStatusAtividade statusAtividade, EnumStatusDemanda statusDemanda) {
        this.descricao = descricao;
        this.minutos = minutos;
        this.statusAtividade = statusAtividade;
        this.statusDemanda = statusDemanda;
    }

    public String getDescricao() {
        return descricao;
    }

    public Integer getMinutos() {
        return minutos;
    }

    public EnumStatusAtividade getStatusAtividade() {
        return statusAtividade;
    }

    public void setStatusAtividade(EnumStatusAtividade statusAtividade) {
        this.statusAtividade = statusAtividade;
    }

    public EnumStatusDemanda getStatusDemanda() {
        return statusDemanda;
    }

    public void setStatusDemanda(EnumStatusDemanda statusDemanda) {
        this.statusDemanda = statusDemanda;
    }
}
