package br.gov.rio.cor.primus.dominio.controledeacesso;


public enum EnumTipoGrupoPermissao {

	SISTEMA("Sistema"),
	WORKSPACE("Workspace");
    
    private String label;

    private EnumTipoGrupoPermissao(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }


}
