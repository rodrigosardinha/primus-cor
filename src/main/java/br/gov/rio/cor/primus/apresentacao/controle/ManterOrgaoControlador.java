package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.Orgao;
import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsOrgaos;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("manterOrgaoControlador")
@SessionScoped
public class ManterOrgaoControlador implements Serializable {

    private static final long serialVersionUID = -8379484030240724120L;

    private final EnumModulo modulo = EnumModulo.ORGAO;

    @Inject
    private TodosOsOrgaos todosOsOrgaos;

    @Inject
    private TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    Autenticador autenticador;

    private List<Orgao> orgaos = new ArrayList<Orgao>();
    private Orgao orgao;
    private Orgao orgaoBuscado;
    private Workspace workspace;
    private boolean editando = false;

    @PostConstruct
    public void inicializar() {
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());

        orgaoBuscado = new Orgao();

        workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());

    }

    public String iniciar() {
        inicializar();
        return "orgao";
    }

    public String novo() {
        orgao = new Orgao();
        return "orgao_edit";
    }

    public String editar(Orgao orgao) {
        this.orgao = todosOsOrgaos.obterPorId(orgao.getId());
        editando = true;
        return "orgao_edit";
    }

    public String remover(Orgao orgao) {
        todosOsOrgaos.remover(orgao);
        inicializar();
        return "orgao";
    }


    public String salvar() {
        if (editando) {

            if (todosOsOrgaos.colocar(orgao)) {
                Message.send("Órgão salvo com sucesso!");
            } else {
                Message.send("Erro ao salvar órgão");
                return "";
            }

        } else {

            for (Orgao o : orgaos) {
                if (o.getSigla().equals(orgao.getSigla())) {
                    Message.send("O Órgão que você está tentando cadastrar já está existe no sistema!");
                    return "";
                }
            }

            if (todosOsOrgaos.colocar(orgao)) {
                Message.send("Órgão salvo com sucesso!");
            } else {
                Message.send("Erro ao salvar órgão");
                return "";
            }
        }
        orgaoBuscado = new Orgao();
        return "orgao";
    }

    public List<Orgao> completeText(String query) {
        return todosOsOrgaos.obterTodosSimilares(query);
    }

    public void listarEncontrados() {
        if (this.getOrgaoBuscado() != null) {
            if (this.getOrgaoBuscado().getId() != null) {
                orgaos.clear();
                orgaos.add(getOrgaoBuscado());
            }//if
        }//if
    }

    public List<Orgao> getOrgaos() {
        return orgaos;
    }

    public void setOrgaos(List<Orgao> orgaos) {
        this.orgaos = orgaos;
    }

    public Orgao getOrgao() {
        return orgao;
    }

    public void setOrgao(Orgao orgao) {
        this.orgao = orgao;
    }

    public Orgao getOrgaoBuscado() {
        return orgaoBuscado;
    }

    public void setOrgaoBuscado(Orgao orgaoBuscado) {
        this.orgaoBuscado = orgaoBuscado;
    }

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }

    public EnumModulo getModulo() {
        return modulo;
    }
}
