package br.gov.rio.cor.primus.recursos.seguranca;

import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.dominio.controledeacesso.Acesso;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumTipoGrupoPermissao;
import br.gov.rio.cor.primus.dominio.controledeacesso.Permissao;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.Serializable;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


@SessionScoped
@Named("autenticador")
public class Autenticador implements Serializable {

    @Inject
    TodosOsUsuarios todosOsUsuarios;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    private static final long serialVersionUID = 1L;

    private String login;
    private String senha;
    private boolean logado;

    private Usuario usuario;

    private int rodou = 0;

    @PostConstruct
    public void inicializar() {
        login = "";
        senha = "";
        usuario = null;
        logado = false;
    }

    public String atualizarPerfil() {
        try {
            Workspace workspace = todosOsWorkspaces.obterPorId(usuario.getWorkspaceSelecionado().getId());
            usuario.setWorkspaceSelecionado(workspace);
            todosOsUsuarios.colocar(usuario);
            FacesMessage msg = new FacesMessage("Workspace " + usuario.getWorkspaceSelecionado().getTitulo() + " selecionado.", "");
            msg.setSeverity(FacesMessage.SEVERITY_INFO);
            FacesContext.getCurrentInstance().addMessage(null, msg);
        } catch (Exception e) {
            FacesMessage msg = new FacesMessage("Não foi possível atualizar o perfil!", "Entre em contato com o administrador do sistema");
            msg.setSeverity(FacesMessage.SEVERITY_WARN);
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        return "home";
    }

    public String doLogin() {

        Usuario usuarioValidador = todosOsUsuarios.obterPorLogin(login);
        if (usuarioValidador != null) {
            try {
                if (usuarioValidador.getSenha().equals(this.criptografar(senha))) {
                    if (!usuarioValidador.getAtivo()) {
                        FacesMessage msg = new FacesMessage("Este usuário está inativo!", "Entre em contato com o administrador do sistema");
                        msg.setSeverity(FacesMessage.SEVERITY_WARN);
                        FacesContext.getCurrentInstance().addMessage(null, msg);
                        return "login";
                    }//if
                    if (usuarioValidador.getWorkspaceSelecionado() == null) {
                        FacesMessage msg = new FacesMessage("Este usuário não está vinculado a nenhum workspace!", "Entre em contato com o administrador do sistema");
                        msg.setSeverity(FacesMessage.SEVERITY_ERROR);
                        FacesContext.getCurrentInstance().addMessage(null, msg);
                        return "login";
                    }
                    usuario = usuarioValidador;
                    logado = true;

                    inicializarListasDoWorkspace();

                    FacesMessage msg = new FacesMessage("Bem-vindo(a) ".concat(usuario.getNome()).concat("!"), "INFO MSG");
                    msg.setSeverity(FacesMessage.SEVERITY_INFO);
                    FacesContext.getCurrentInstance().addMessage(null, msg);

                    return "home";
                }
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }

        FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_WARN, "Usuário ou Senha inválido!", "");
        msg.setSeverity(FacesMessage.SEVERITY_INFO);
        FacesContext.getCurrentInstance().addMessage(null, msg);

        return "login";
    }

    public String doLogout() {
        // Set the paremeter indicating that user is logged in to false
        logado = false;
        usuario = null;

        // Set logout message
        FacesMessage msg = new FacesMessage("Desconectado com sucesso!", "INFO MSG");
        msg.setSeverity(FacesMessage.SEVERITY_INFO);
        FacesContext.getCurrentInstance().addMessage(null, msg);
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login";
    }

    public String criptografar(String senha) throws Exception {
        MessageDigest algorithm;
        StringBuilder senhaCriptografada = new StringBuilder();
        try {
            algorithm = MessageDigest.getInstance("MD5");
            byte messageDigest[] = algorithm.digest(senha.getBytes("UTF-8"));

            for (byte b : messageDigest) {
                senhaCriptografada.append(String.format("%02X", 0xFF & b));
            }

        } catch (Exception e) {
            throw new Exception("Não foi possível criptografar");
        }

        return senhaCriptografada.toString();
    }

    public boolean isLoggedIn() {
        return logado;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public boolean exibir(String menuItem) {

        Workspace workspace = usuario.getWorkspaceSelecionado();

        List<EnumModulo> modulos = new ArrayList<EnumModulo>();

        if (menuItem.equals("CONFIGURACOES")) {
            modulos.add(EnumModulo.WORKSPACE);
            modulos.add(EnumModulo.INSTALACAO);
            modulos.add(EnumModulo.ORGAO);
            modulos.add(EnumModulo.AVISO);
            modulos.add(EnumModulo.NOTIFICACAO);
            modulos.add(EnumModulo.GRUPO_DE_PERMISSOES);
        }

        if (menuItem.equals("AGENDA")) {
            modulos.add(EnumModulo.CONTATOS);
            modulos.add(EnumModulo.USUARIO);
        }

        if (menuItem.equals("CONSULTA")) {
            modulos.add(EnumModulo.CONSULTA_CONSULTA);
            modulos.add(EnumModulo.CONSULTA_PALAVRA_CHAVE);
            modulos.add(EnumModulo.CONSULTA_HISTORICO);
        }

        for (Permissao p : usuario.getGrupoDePermissoes().getPermissoes()) {
            if (modulos.contains(p.getModulo())) {
                return true;
            }
        }

        for (Acesso a : workspace.getAcessos()) {
            for (Permissao p : a.getGrupoDePermissoes().getPermissoes()) {
                if (modulos.contains(p.getModulo())) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean podeVer(EnumModulo modulo) {
        return this.podeVer(modulo, this.usuario);
    }

    public boolean podeVer(EnumModulo modulo, Usuario usuario) {

        if (modulo.isSistema()) {

            for (Permissao p : usuario.getGrupoDePermissoes().getPermissoes()) {
                if (p.getModulo().equals(modulo)) {
                    if (p.getTipoAcesso().isPodeVer() || (p.getTipoAcesso().isPodeIncluirEditar() || p.getTipoAcesso().isPodeExcluir())) {
                        return true;
                    }
                }
            }
        }

        if (!modulo.isSistema()) {

            for (Acesso a : usuario.getWorkspaceSelecionado().getAcessos()) {

                for (Permissao p : a.getGrupoDePermissoes().getPermissoes()) {

                    if (a.getUsuario() != null && usuario.equals(a.getUsuario()) && p.getModulo().equals(modulo)) {

                        if (p.getTipoAcesso().isPodeVer() || p.getTipoAcesso().isPodeIncluirEditar() || p.getTipoAcesso().isPodeExcluir()) {
                            return true;
                        }

                    } else if (a.getOrgao() != null && a.getOrgao().equals(usuario.getOrgao()) && p.getModulo().equals(modulo)) {

                        if (p.getTipoAcesso().isPodeVer() || p.getTipoAcesso().isPodeIncluirEditar() || p.getTipoAcesso().isPodeExcluir()) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean podeAdicionarEditar(EnumModulo modulo) {
        return this.podeAdicionarEditar(modulo, this.usuario);
    }

    public boolean podeAdicionarEditar(EnumModulo modulo, Usuario usuario) {

        if (modulo.isSistema()) {

            for (Permissao p : usuario.getGrupoDePermissoes().getPermissoes()) {
                if (p.getModulo().equals(modulo) && p.getTipoAcesso().isPodeIncluirEditar()) {
                    return true;
                }
            }
        }

        if (!modulo.isSistema()) {

            for (Acesso a : usuario.getWorkspaceSelecionado().getAcessos()) {
                for (Permissao p : a.getGrupoDePermissoes().getPermissoes()) {
                    if (a.getUsuario() != null && usuario.equals(a.getUsuario()) && p.getModulo().equals(modulo)) {
                        return p.getTipoAcesso().isPodeIncluirEditar();
                    } else if (a.getOrgao() != null && a.getOrgao().equals(usuario.getOrgao()) && p.getModulo().equals(modulo)) {
                        return p.getTipoAcesso().isPodeIncluirEditar();
                    }
                }
            }
        }

        return false;
    }

    public boolean podeExcluir(EnumModulo modulo) {
        return this.podeExcluir(modulo, this.usuario);
    }

    public boolean podeExcluir(EnumModulo modulo, Usuario usuario) {

        if (modulo.isSistema()) {

            for (Permissao p : usuario.getGrupoDePermissoes().getPermissoes()) {
                if (p.getModulo().equals(modulo) && p.getTipoAcesso().isPodeExcluir()) {
                    return true;
                }
            }
        }

        if (!modulo.isSistema()) {

            for (Acesso a : usuario.getWorkspaceSelecionado().getAcessos()) {
                for (Permissao p : a.getGrupoDePermissoes().getPermissoes()) {
                    if (a.getUsuario() != null && usuario.equals(a.getUsuario()) && p.getModulo().equals(modulo)) {
                        return p.getTipoAcesso().isPodeExcluir();
                    } else if (a.getOrgao() != null && a.getOrgao().equals(usuario.getOrgao()) && p.getModulo().equals(modulo)) {
                        return p.getTipoAcesso().isPodeExcluir();
                    }
                }
            }
        }

        return false;
    }

    public boolean podeAlterarstatus(EnumModulo modulo) {
        return this.podeAlterarstatus(modulo, this.usuario);
    }

    public boolean podeAlterarstatus(EnumModulo modulo, Usuario usuario) {

        if (modulo.isSistema()) {
            for (Permissao p : usuario.getGrupoDePermissoes().getPermissoes()) {
                if (p.getModulo().equals(modulo) && p.getTipoAcesso().isPodeAlterarStatus()) {
                    return true;
                }
            }
        }

        if (!modulo.isSistema()) {
            for (Acesso a : usuario.getWorkspaceSelecionado().getAcessos()) {
                for (Permissao p : a.getGrupoDePermissoes().getPermissoes()) {
                    if (a.getUsuario() != null && usuario.equals(a.getUsuario()) && p.getModulo().equals(modulo)) {
                        return p.getTipoAcesso().isPodeAlterarStatus();
                    } else if (a.getOrgao() != null && a.getOrgao().equals(usuario.getOrgao()) && p.getModulo().equals(modulo)) {
                        return p.getTipoAcesso().isPodeAlterarStatus();
                    }
                }
            }
        }

        return false;
    }

    private boolean isLogado() {
        return (usuario != null);
    }

    public void preRenderView() {
        if (!isLogado()) {
            resetToLogin();
        } else {
//            String url;
//            Object request = FacesContext.getCurrentInstance().getExternalContext().getRequest();
//            url = ((HttpServletRequest) request).getRequestURL().toString();  
//            if ((url.contains("monitorTelao")) && (!this.possuiPermissao("monitor_telao"))) {
//                resetToLogin();
//            } else {
//                if ((!url.contains("monitorTelao")) && (!FacesContext.getCurrentInstance().isPostback())) {
//                    resetToLogin();
//                }//if
//            }//if
        }//if
    }

    private void resetToLogin() {
        FacesContext.getCurrentInstance().responseComplete();
        inicializar();
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("/primus/login.xhtml");
        } catch (IOException ex) {
            Logger.getLogger(Autenticador.class.getName()).log(Level.SEVERE, null, ex);
        }//try

    }

    public void timeout() {
        //String s = FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath();
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        inicializar();
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("/primus/login.xhtml");
        } catch (IOException ex) {
            Logger.getLogger(Autenticador.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public int sessionMaxTimeInSeconds() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        return session.getMaxInactiveInterval();
    }

    private void inicializarListasDoWorkspace() throws Exception {
        if (usuario.getWorkspaceSelecionado() != null) {
            Workspace workspace = todosOsWorkspaces.obterPorId(usuario.getWorkspaceSelecionado().getId());
            usuario.setWorkspaceSelecionado(workspace);
        }
    }

    public void reloadWorkspace() throws Exception {
        inicializarListasDoWorkspace();
    }


}
