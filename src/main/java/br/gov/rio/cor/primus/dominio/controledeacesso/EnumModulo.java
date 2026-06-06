package br.gov.rio.cor.primus.dominio.controledeacesso;


public enum EnumModulo {

	ATIVIDADE("Atividade"),
	AVISO("Aviso", true),
	CONTATOS("Contatos", true),
	CONSULTA_PALAVRA_CHAVE("Consulta | Busca por chave"),
	CONSULTA_CONSULTA("Consulta | Geral"),
	CONSULTA_HISTORICO("Consulta | Histórico"),
	DEMANDA("Demanda"),	
	ESCALA("Escala"),
	GRUPO_DE_PERMISSOES("Grupo de Permissões",true),	
	INSTALACAO("Instalação", true),
	MONITORAMENTO("Monitoramento"),	
	NOTIFICACAO("Notificação", true),
	ORGAO("Órgão", true),
	PROGRAMACAO("Programação"),
	USUARIO("Usuário",true),
	WORKSPACE("Workspace", true);
    
    private String label;
    private Boolean sistema;

    private EnumModulo(String label, Boolean sistema) {
    	this.label = label;
    	this.sistema = sistema;
    }
    
    private EnumModulo(String label) {
    	this.label = label;
    	this.sistema = false;
    }

    public String getLabel() {
        return label;
    }
    
    public Boolean isSistema(){
    	return this.sistema;
    }

}
