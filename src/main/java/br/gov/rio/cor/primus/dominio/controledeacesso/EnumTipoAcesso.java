package br.gov.rio.cor.primus.dominio.controledeacesso;


public enum EnumTipoAcesso {

	VER("Visualizar",true,false,false,false),
	ADICIONAR_EDITAR("Adicionar/Editar",false,true,false,false),
    EXCLUIR("Excluir",false,false,true,false),
    ALTERAR_STATUS("Alterar status",false,false,false,true),
    ACESSO_TOTAL("Acesso total",true,true,true,true);
    
    private String label;
    private Boolean podeVer, podeIncluirEditar, podeExcluir, podeAlterarStatus;

    EnumTipoAcesso(String label, Boolean podeVer, Boolean podeIncluirEditar, Boolean podeExcluir, Boolean podeAlterarStatus) {
        this.podeVer = podeVer;
        this.podeIncluirEditar = podeIncluirEditar;
        this.podeExcluir = podeExcluir;
        this.podeAlterarStatus = podeAlterarStatus;
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

	public Boolean isPodeVer() {
		return podeVer;
	}

	public Boolean isPodeIncluirEditar() {
		return podeIncluirEditar;
	}

	public Boolean isPodeExcluir() {
		return podeExcluir;
	}

	public Boolean isPodeAlterarStatus() {
		return podeAlterarStatus;
	}
}
