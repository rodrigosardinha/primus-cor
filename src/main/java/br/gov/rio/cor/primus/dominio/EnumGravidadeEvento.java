package br.gov.rio.cor.primus.dominio;

public enum EnumGravidadeEvento {

    NORMAL("NORMAL","gravidade_normal","comando_vw_green.jpg"),
    MEDIO("MEDIO","gravidade_medio","comando_vw_yellow.jpg"),
    ALTO("ALTO","gravidade_alto","comando_vw_red.jpg"),
    CRITICO("CRITICO","gravidade_critico","comando_vw_red.jpg");
    
    private String label;
    private String estilo;
    private String imagem;

    private EnumGravidadeEvento(String label, String estilo, String imagem) {
        this.label = label;
        this.estilo = estilo;
        this.imagem = imagem;
    }

    public String getLabel() {
        return label;
    }
    
    public String getEstilo() {
        return estilo;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }
}
