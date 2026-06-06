package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumTipoGrupoPermissao;
import br.gov.rio.cor.primus.dominio.controledeacesso.GrupoDePermissoes;
import br.gov.rio.cor.primus.dominio.controledeacesso.Permissao;
import br.gov.rio.cor.primus.infra.FactoryEnum;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsGruposDePermissoes;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Named("manterGrupoDePermissaoControlador")
@SessionScoped
public class ManterGrupoDePermissaoControlador implements Serializable {

    private static final long serialVersionUID = -8379484030240724120L;

    private final EnumModulo modulo = EnumModulo.GRUPO_DE_PERMISSOES;

    @Inject
    private TodosOsGruposDePermissoes todosOsGruposDePermissoes;

    @Inject
    Autenticador autenticador;

    private GrupoDePermissoes grupoDePermissoes;
    private List<GrupoDePermissoes> gruposDePermissoes = new ArrayList<GrupoDePermissoes>();
    private Permissao permissao;
    
    @Inject
    private FactoryEnum factoryEnum;

    public String iniciar() {
//        inicializar();
    	gruposDePermissoes = new ArrayList<GrupoDePermissoes>();
    	gruposDePermissoes.addAll(todosOsGruposDePermissoes.obterTodos());
        grupoDePermissoes = new GrupoDePermissoes();
    	permissao = new Permissao();
        return "grupo_de_permissoes";
    }

    public String novo() {
    	iniciar();
    	grupoDePermissoes = new GrupoDePermissoes();
        return "grupo_de_permissoes_edit";
    }

    public String editar(GrupoDePermissoes grupoDePermissoes) {
    	iniciar();
        this.grupoDePermissoes = todosOsGruposDePermissoes.obterPorId(grupoDePermissoes.getId());
        return "grupo_de_permissoes_edit";
    }

    public String remover(GrupoDePermissoes grupoDePermissoes) {
        todosOsGruposDePermissoes.remover(grupoDePermissoes);
        iniciar();
        return "grupo_de_permissoes";
    }

    private void limparPermissoesDeTipoDiferente(){
    	Iterator<Permissao> iPermissao = this.grupoDePermissoes.getPermissoes().iterator();
    	
    	while(iPermissao.hasNext()){
    		Permissao p = iPermissao.next();
    		if(p.getModulo().isSistema() && EnumTipoGrupoPermissao.SISTEMA.equals( this.grupoDePermissoes.getTipoGrupoPermissao())){
    			/*Se o módulo for de sistema e o tipo de permissão também, não remover a permissão*/
    			continue;
    		}
    		
    		if(!p.getModulo().isSistema() && EnumTipoGrupoPermissao.WORKSPACE.equals( this.grupoDePermissoes.getTipoGrupoPermissao())){
    			/* Se o módulo for de workspace e o tipo de permissão também, não remover permissão*/
    			continue;
    		}
    		iPermissao.remove();
    	}
    }

    public String salvar() {

    	limparPermissoesDeTipoDiferente();
    	
        if (todosOsGruposDePermissoes.colocar(grupoDePermissoes)) {
            Message.send("Grupo de Permissões salvo com sucesso!");
        } else {
            Message.send("Erro ao salvar");
            return "";
        }
        
        iniciar();

        return "grupo_de_permissoes";
    }

    
    public void adicionarPermissao(){
    	this.grupoDePermissoes.getPermissoes().add(this.permissao);
    	this.permissao = new Permissao();
    }
    
    public void removerPermissao(Permissao _permissao){
    	this.grupoDePermissoes.getPermissoes().remove(_permissao);
    }

	public GrupoDePermissoes getGrupoDePermissoes() {
		return grupoDePermissoes;
	}

	public void setGrupoDePermissoes(GrupoDePermissoes grupoDePermissoes) {
		this.grupoDePermissoes = grupoDePermissoes;
	}

	public List<GrupoDePermissoes> getGruposDePermissoes() {
		return gruposDePermissoes;
	}

	public Permissao getPermissao() {
		return permissao;
	}

	public void setPermissao(Permissao permissao) {
		this.permissao = permissao;
	}
	
	public List<EnumModulo> listaDeModulos(){
		if(this.grupoDePermissoes.getTipoGrupoPermissao() == null){
			return new ArrayList<EnumModulo>();
		}
		if(EnumTipoGrupoPermissao.SISTEMA.equals(this.grupoDePermissoes.getTipoGrupoPermissao())) {
			return factoryEnum.getEnumModulosDeSistema();
		} else {
			return factoryEnum.getEnumModulosDeWorkspace();
		}
	}
	public EnumModulo getModulo() {
		return modulo;
	}
}
