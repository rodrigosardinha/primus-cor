package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.Orgao;
import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumTipoGrupoPermissao;
import br.gov.rio.cor.primus.dominio.controledeacesso.GrupoDePermissoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsGruposDePermissoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsOrgaos;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("manterUsuarioControlador")
@SessionScoped
public class ManterUsuarioControlador implements Serializable {

	private static final long serialVersionUID = 2715433083713154937L;

	private final EnumModulo modulo = EnumModulo.USUARIO;

	@Inject
	TodosOsUsuarios todosOsUsuarios;

	@Inject
	TodosOsGruposDePermissoes todosOsGruposDePermissoes;

	@Inject
	TodosOsOrgaos todosOsOrgaos;

	
	@Inject
	TodosOsWorkspaces todosOsWorkspaces;
	
	private Usuario usuario;
	
	private String senha;

	List<Usuario> usuarios = new ArrayList<Usuario>();
	List<Orgao> orgaos;
	List<Workspace> workspaces;
	

	public List<Orgao> obterOrgaos() {
		return orgaos;
	}
	
	public List<Workspace> obterWorkspaces() {
		return workspaces;
	}

	
	private void popularOrgaos(){
		orgaos = new ArrayList<Orgao>();
		orgaos.addAll(todosOsOrgaos.obterTodos());
	}
	
	private void popularWorkspaces(){
		workspaces = new ArrayList<Workspace>();
		workspaces.addAll(todosOsWorkspaces.obterTodos());
	}

	public List<Usuario> obterLista() {
		usuarios.clear();
		usuarios.addAll(todosOsUsuarios.obterTodos());
		return usuarios;
	}

	public String editar(Usuario _usuario) {
		usuario = _usuario;
		return "usuario_edit";
	}

	public String salvar() {
		if(senha.trim() != ""){
			Autenticador autenticador = new Autenticador();
			try {
				usuario.setSenha(autenticador.criptografar(senha));
			} catch (Exception e) {
				FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Falha na operação", e.getMessage());
				FacesContext.getCurrentInstance().addMessage(null, m);
				return null;
			}
		}
		
		if (todosOsUsuarios.colocar(usuario)) {
			Message.send("Salvo com sucesso!");
//			FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_INFO,
//					"Salvo com sucesso","");
//			FacesContext.getCurrentInstance().addMessage(null, m);
//			FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
			// TODO retornar mensagem de sucesso
		} else {
			System.out.println("erro");
			// TODO retornar mensagem de erro
		}
		return "usuario";
	}

	public String remover(Usuario _usuario) {
		try {
			todosOsUsuarios.remover(_usuario);
			obterLista();
			FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_INFO,
					"Registro excluído!", "Excluído com sucesso");
			FacesContext.getCurrentInstance().addMessage(null, m);

		} catch (Exception e) {
			FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Falha na exclusão", "Não foi possível excluir");
			FacesContext.getCurrentInstance().addMessage(null, m);
		}

		return "usuario";
	}

	public String iniciar() {
		usuario = new Usuario();
		popularOrgaos();
		popularWorkspaces();
		return "usuario";
                
	}

	public String novo() {
		usuario = new Usuario();
		return "usuario_edit";
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

    public List<GrupoDePermissoes> listarGruposDePermissoes(){
		return todosOsGruposDePermissoes.obterTodosPorTipo(EnumTipoGrupoPermissao.SISTEMA);
	}

	public EnumModulo getModulo() {
		return modulo;
	}
}
