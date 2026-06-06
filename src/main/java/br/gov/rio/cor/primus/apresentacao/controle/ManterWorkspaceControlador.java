package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.Acesso;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumTipoGrupoPermissao;
import br.gov.rio.cor.primus.dominio.controledeacesso.GrupoDePermissoes;
import br.gov.rio.cor.primus.recursos.repositorios.*;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import org.apache.commons.io.IOUtils;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@Named("manterWorkspaceControlador")
@SessionScoped
public class ManterWorkspaceControlador implements Serializable {

    private static final long serialVersionUID = 1L;

    private final EnumModulo modulo = EnumModulo.WORKSPACE;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    TodasAsRegioes todasAsRegioes;

    @Inject
    TodasAsAtividades todasAsAtividades;
    
    @Inject
    TodosOsGruposDePermissoes todosOsGruposDePermissoes;
    
    @Inject
    TodosOsOrgaos todosOsOrgaos;
    
    @Inject
    TodosOsUsuarios todosOsUsuarios;
    
    @Inject
    Autenticador autenticador;

    private Workspace workspace;
    
    private Workspace workspaceSelecionado;
    
    private Acesso acesso;

    List<Workspace> workspaces = new ArrayList<Workspace>();

//    private List<Regiao> regioes = new ArrayList<Regiao>();

    private List<Regiao> regioesSelecionadas = new ArrayList<Regiao>();
    
    private String novaRegiao, novoTipoAtividade, novoLabel;
    
    private List<Arquivo> arquivosApagados = new ArrayList<Arquivo>();
    
    private List<GrupoDePermissoes> grupoDePermissoes = new ArrayList<GrupoDePermissoes>();
    
    private List<Orgao> orgaos = new ArrayList<Orgao>();
    
    private List<Usuario> usuarios = new ArrayList<Usuario>();

    public String iniciar() {
        arquivosApagados = new ArrayList<Arquivo>();
        acesso = new Acesso();
        obterLista();
        grupoDePermissoes = new ArrayList<GrupoDePermissoes>();
        grupoDePermissoes.addAll(todosOsGruposDePermissoes.obterTodosPorTipo(EnumTipoGrupoPermissao.WORKSPACE));
        
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());
        
        usuarios = new ArrayList<Usuario>();
        usuarios.addAll(todosOsUsuarios.obterTodosAtivos());
        
        return "workspace";
    }

    public void obterWorkspaceSelecionado(){
        if (autenticador.getUsuario() != null) {
            workspace = autenticador.getUsuario().getWorkspaceSelecionado();
        }
    }
    
    public List<Workspace> obterLista() {
        workspaces.clear();
        workspaces.addAll(todosOsWorkspaces.obterTodos());
        return workspaces;
    }
    
    public List<Workspace> obterWorkspacesAtivos() {
        List<Workspace> workspaces = new ArrayList<Workspace>();
        workspaces.addAll(todosOsWorkspaces.obterTodosAtivos());
        return workspaces;
    }
    
    public void selecionar(Workspace workspace) {
    	this.workspace = workspace;
    }
    
    /* Região*/
    public void addRegiao(){
    	Regiao regiao = new Regiao();
    	regiao.setDescricao(novaRegiao);

    	for(Regiao r:workspace.getRegioes()){
    		if(r.getDescricao().equals(novaRegiao)){
    			regiao = r;
    			break;
    		}
    	}
    	regiao.setWorkspace(workspace);
    	workspace.getRegioes().add(regiao);
    }
    
    public void removeItem(Regiao r){
        if (todasAsAtividades.obterTodasPorRegiao(r,workspace).isEmpty()) {
            workspace.getRegioes().remove(r);
        } else {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_WARN, "Região não foi excluída", "Região está associada a uma ou mais Atividade(s)");
            FacesContext.getCurrentInstance().addMessage(null, m);
        }//if
    }
    
    /*Tipo de Atividade*/
    public void addTipoAtividade(){
    	TipoAtividade tipoAtividade = new TipoAtividade();
    	tipoAtividade.setDescricao(novoTipoAtividade);

    	for(TipoAtividade t:workspace.getTiposDeAtividade()){
    		if(t.getDescricao().equals(novoTipoAtividade)){
    			tipoAtividade = t;
    			break;
    		}
    	}
    	tipoAtividade.setWorkspace(workspace);
    	workspace.getTiposDeAtividade().add(tipoAtividade);
    }
    
    public void removeItem(TipoAtividade tipoAtividade){
        if (todasAsAtividades.obterTodasDoTipo(tipoAtividade, workspace).isEmpty()) {
            workspace.getTiposDeAtividade().remove(tipoAtividade);
        } else {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_WARN, "Tipo de Atividade não foi excluído", "Este Tipo de Atividade está associado a uma ou mais Atividade(s)");
            FacesContext.getCurrentInstance().addMessage(null, m);
        }//if
    }
    
    /* Label */
    public void addLabel(){
    	Label label = new Label();
    	label.setDescricao(novoLabel);

    	for(Label l:workspace.getLabels()){
    		if(l.getDescricao().equals(novoLabel)){
    			label = l;
    			break;
    		}
    	}
    	label.setWorkspace(workspace);
    	workspace.getLabels().add(label);
    }
    
    public void removeItem(Label label){
        if (todasAsAtividades.obterTodasComLabel(label, workspace).isEmpty()) {
            workspace.getLabels().remove(label);
        } else {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_WARN, "Label não foi excluído", "Este label está associado a uma ou mais Atividade(s)");
            FacesContext.getCurrentInstance().addMessage(null, m);
        }//if
    }

    public String editar(Workspace workspace) {
        this.workspace = todosOsWorkspaces.obterPorId(workspace.getId());
//        regioes = todasAsRegioes.obterTodasDoWorkspace(workspace);
        return "workspace_edit";
    }

    public String salvar() {
        
        System.out.println("Salvando");
        if (todosOsWorkspaces.colocar(workspace)) {
        	gravarArquivos();
        	try{
        		autenticador.reloadWorkspace();
        	} catch (Exception e) {
        		
        	}
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Workspace Salvo!", "Workspace salvo com sucesso!");
            FacesContext.getCurrentInstance().addMessage(null, m);
        } else {
        	FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Falha ao salvar!", "Não foi possível excluir!");
        	FacesContext.getCurrentInstance().addMessage(null, m);
            return "";
        }

        return "workspace";
    }
    
    public void ativarInativar(Workspace _workspace) {
    	if(_workspace.getAtivo() == null || !_workspace.getAtivo()){
    		_workspace.setAtivo(true);
    	} else {
    		_workspace.setAtivo(false);
    	}
    	todosOsWorkspaces.colocar(_workspace);
    }

    public String remover(Workspace workspace) {
        try {
            todosOsWorkspaces.remover(workspace);
            obterLista();
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Registro excluído!", "Excluído com sucesso");
            FacesContext.getCurrentInstance().addMessage(null, m);

        } catch (Exception e) {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Falha na exclusão", "Não foi possível excluir");
            FacesContext.getCurrentInstance().addMessage(null, m);
        }

        return "workspace";
    }
    
    public void novoArquivo(FileUploadEvent event) {
        Arquivo arquivo = new Arquivo();
        arquivo.setFile(event.getFile());
        arquivo.setLabel(event.getFile().getFileName());
        arquivo.setWorkspace(workspace);
        arquivo.setLocal("/uploads/" + String.valueOf(Calendar.getInstance().getTime().getTime())
                + event.getFile().getFileName());
        workspace.getArquivos().add(arquivo);
    }


    public String novo() {
        workspace = new Workspace();
//        regioes = new ArrayList<Regiao>();
        return "workspace_edit";
    }

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }

//    public List<Regiao> getRegioes() {
//        return regioes;
//    }
//
//    public void setRegioes(List<Regiao> regioes) {
//        this.regioes = regioes;
//    }

    public List<Regiao> getRegioesSelecionadas() {
        return regioesSelecionadas;
    }

    public void setRegioesSelecionadas(List<Regiao> regioesSelecionadas) {
        this.regioesSelecionadas = regioesSelecionadas;
    }

    public String getNovaRegiao() {
        return novaRegiao;
    }

    public void setNovaRegiao(String novaRegiao) {
        this.novaRegiao = novaRegiao;
    }

	public String getNovoTipoAtividade() {
		return novoTipoAtividade;
	}

	public void setNovoTipoAtividade(String novoTipoAtividade) {
		this.novoTipoAtividade = novoTipoAtividade;
	}

	public String getNovoLabel() {
		return novoLabel;
	}

	public void setNovoLabel(String novoLabel) {
		this.novoLabel = novoLabel;
	}

	public Workspace getWorkspaceSelecionado() {
		return workspaceSelecionado;
	}

	public void setWorkspaceSelecionado(Workspace workspaceSelecionado) {
		this.workspaceSelecionado = workspaceSelecionado;
	}
	
	public List<Workspace> getWorkspaces(){
		return workspaces;
	}
	
	public void removerArquivo(Arquivo arquivo){
		arquivosApagados.add(arquivo);
		workspace.getArquivos().remove(arquivo);
	}
	
    private void gravarArquivos() {

        File file;
        for (Arquivo a: workspace.getArquivos()) {
            if (a.getFile() == null) {
                continue;
            }
            try {
                UploadedFile uploadedFile = (UploadedFile) a.getFile();
                file = new File(a.getLocal());
                InputStream input = uploadedFile.getInputstream();
                OutputStream output = new FileOutputStream(file);

                try {
                    IOUtils.copy(input, output);
                } finally {
                    IOUtils.closeQuietly(input);
                    IOUtils.closeQuietly(output);
                }
            } catch (Exception e) {
            }
        }

		/*Apagando documetos orfãos*/
        for (Arquivo a : arquivosApagados) {
            file = new File(a.getLocal());
            file.delete();
        }

    }
    
    /* Métodos de permissões */
    
    public String editarPermissoes(Workspace workspace) {
    	this.workspace = todosOsWorkspaces.obterPorId(workspace.getId());

        return "workspace_permissoes";
    }
    
    public void adicionarAcesso(){
    	if(this.acesso.getOrgao() == null && this.acesso.getUsuario() == null){
    		FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Por favor preencha ou o órgão ou o usuário!", "Falha na inclusão");
            FacesContext.getCurrentInstance().addMessage(null, m);
            return;
    	}
    	
    	if(this.acesso.getGrupoDePermissoes() == null){
    		FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Selecione um grupo!", "Falha na inclusão");
            FacesContext.getCurrentInstance().addMessage(null, m);
            return;
    	}
    	
    	this.acesso.setWorkspace(this.workspace);
    	this.workspace.getAcessos().add(this.acesso);
    	this.acesso = new Acesso();
    }
    
    public void removerAcesso(Acesso acesso){
    	this.workspace.getAcessos().remove(acesso);
    }
    
    public List<GrupoDePermissoes> getGrupoDePermissoes(){
    	return this.grupoDePermissoes;
    }
    
    public List<Orgao> getOrgaos() {
    	return this.orgaos;
    }
    
    public List<Usuario> completeText(String query) {
        List<Usuario> results = new ArrayList<Usuario>();
        for(Usuario u:this.usuarios) {
        	if(u.getNome().toLowerCase().contains(query.toLowerCase())){
        		results.add(u);
        	}
        }
        return results;
    }
    
    public void limparOrgao(){
    	this.acesso.setOrgao(null);
    }
    
    public void limparUsuario(){
    	this.acesso.setUsuario(null);
    }

    /* Fim de métodos de permissões */
    
	public Acesso getAcesso() {
		return acesso;
	}

	public void setAcesso(Acesso acesso) {
		this.acesso = acesso;
	}

    public EnumModulo getModulo() {
        return modulo;
    }

    //    public List<String> completeText(String query) {
//    	boolean nova = true;
//    	List<String> _regioes = new ArrayList<String>();
//        for(Regiao r:regioes) {
//            if(r.getDescricao().contains(query)){
//            	_regioes.add(r.getDescricao());
//            }
//            if(r.getDescricao().equals(query)){
//            	nova = false;
//            }
//        }
//        
//        if(nova){
//        	_regioes.add(query);
//        }
//        return _regioes;
//    }

}
