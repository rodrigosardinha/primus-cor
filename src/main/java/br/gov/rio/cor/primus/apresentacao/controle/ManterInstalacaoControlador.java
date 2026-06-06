package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.Instalacao;
import br.gov.rio.cor.primus.dominio.Label;
import br.gov.rio.cor.primus.dominio.Regiao;
import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsInstalacoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsRegioes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("manterInstalacaoControlador")
@SessionScoped
public class ManterInstalacaoControlador implements Serializable {

	private static final long serialVersionUID = 1L;

	private final EnumModulo modulo = EnumModulo.INSTALACAO;
	
	@Inject
	TodasAsInstalacoes todasAsInstalacoes;
        
	@Inject
	TodasAsRegioes todasAsRegioes;
	
	@Inject 
	TodosOsWorkspaces todosOsWorkspaces;
        
        @Inject
        Autenticador autenticador;
	
	private Instalacao instalacao;
        
        private Regiao regiaoSelecionada = null;
	
	private List<Instalacao> instalacoes = new ArrayList<Instalacao>();
	private List<Regiao> listaRegioes = new ArrayList<Regiao>();
	private List<Workspace> workspaces = new ArrayList<Workspace>();
	
    public String iniciar() {
        atualizarListaInstalacao();
        regiaoSelecionada = null;
        inicializaInstalacao();
        montarListaRegioes();
        workspaces = new ArrayList<Workspace>();
        listaRegioes = new ArrayList<Regiao>();
        workspaces.addAll(todosOsWorkspaces.obterTodos());
        return "instalacao";
    }
        
    private void atualizarListaInstalacao(){
    	instalacoes = new ArrayList<Instalacao>();
    	instalacoes.addAll(todasAsInstalacoes.obterTodasDoWorkspace(autenticador.getUsuario().getWorkspaceSelecionado()));
    }

    public void montarListaRegioes(){
        if ( (instalacao != null) && (instalacao.getWorkspace() != null) ){
            listaRegioes.clear();
            listaRegioes.addAll(todasAsRegioes.obterTodasDoWorkspace(instalacao.getWorkspace()));
        }//if
    }

	public String editar(Instalacao _instalacao) {
            instalacao = _instalacao;
            montarListaRegioes();
            for (Regiao r: listaRegioes) {
                if (r.getInstalacoes().contains(instalacao)) {
                    regiaoSelecionada = r;
                    break;
                }//if
            }//for
            return "instalacao_edit";
	}
	
	public List<Instalacao> obterLista(){
		return instalacoes;
	}
	
	public String editar(Long id) {
		instalacao = todasAsInstalacoes.obterPorId(id);
		return "instalacao_edit";
	}
	
	public String salvar(){
            try {
                todasAsInstalacoes.colocar(instalacao);
                if (regiaoSelecionada != null) {
                    regiaoSelecionada.getInstalacoes().add(instalacao);
                    todasAsRegioes.colocar(regiaoSelecionada);
                }//if
                Message.send("Instalação salva com sucesso!");
                atualizarListaInstalacao();
                return "instalacao";
            } catch (Exception e) {
                Message.send("Instalação não pode ser salva, tente novamente!");
                return "";
            }//try
        }
	
	public String remover(Instalacao _instalacao) {
		try {
			todasAsInstalacoes.remover(_instalacao);
			atualizarListaInstalacao();
			Message.send(FacesMessage.SEVERITY_INFO, "Registro excluído!", "Excluída com sucesso");
		} catch (Exception e) {
			Message.send(FacesMessage.SEVERITY_ERROR,
					"Falha na exclusão", "Não foi possível excluir");
		}

		return "instalacao";
	}

	public List<Label> completeLabels(String busca) {

		List<Label> filtro = new ArrayList<Label>();
		for (Label l : instalacao.getWorkspace().getLabels()) {
			if (l.getDescricao().toUpperCase().contains(busca.toUpperCase()) ) {
				filtro.add(l);
			}
		}
		return filtro;
	}

	public String nova(){
		inicializaInstalacao();
                montarListaRegioes();
		return "instalacao_edit";
	}

	public Instalacao getInstalacao() {
		return instalacao;
	}

	public void setInstalacao(Instalacao instalacao) {
		this.instalacao = instalacao;
	}

	public List<Workspace> getWorkspaces() {
		return workspaces;
	}

    /**
     * @return the RegiaoSelecionada
     */
    public Regiao getRegiaoSelecionada() {
        return regiaoSelecionada;
    }

    /**
     * @param RegiaoSelecionada the RegiaoSelecionada to set
     */
    public void setRegiaoSelecionada(Regiao RegiaoSelecionada) {
        this.regiaoSelecionada = RegiaoSelecionada;
    }

    /**
     * @return the listaRegioes
     */
    public List<Regiao> getListaRegioes() {
        return listaRegioes;
    }

    /**
     * @param listaRegioes the listaRegioes to set
     */
    public void setListaRegioes(List<Regiao> listaRegioes) {
        this.listaRegioes = listaRegioes;
    }

    private void inicializaInstalacao() {
        instalacao = new Instalacao();
        instalacao.setWorkspace(autenticador.getUsuario().getWorkspaceSelecionado());
    }

    public EnumModulo getModulo() {
        return modulo;
    }
}
