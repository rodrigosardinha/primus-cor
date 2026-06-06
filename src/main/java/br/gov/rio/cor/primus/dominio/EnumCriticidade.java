package br.gov.rio.cor.primus.dominio;

public enum EnumCriticidade {

    NORMAL("Normal",""),
    MEDIA("Média",""),
    ALTA("Alta","fa-exclamation"),
    MUITO_ALTA("Muito Alta","fa-exclamation-triangle");
    
    private String label, icone;

    private EnumCriticidade(String label, String icone) {
        this.label = label;
        this.icone = icone;
    }

    public String getLabel() {
        return label;
    }
    
    public String getIcone(){
    	return this.icone;
    }

}
