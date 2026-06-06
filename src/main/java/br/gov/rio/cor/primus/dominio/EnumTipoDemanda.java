package br.gov.rio.cor.primus.dominio;

public enum EnumTipoDemanda {

    OCORRENCIA("Ocorrência","fa-bomb"),
    INFORMACAO("Informação","fa-info-circle");
    
    private String label,icone;

    private EnumTipoDemanda(String label,String icone) {
        this.label = label;
        this.icone = icone;
    }

    public String getLabel() {
        return this.label;
    }
    
    public String getIcone(){
    	return this.icone;
    }

}
