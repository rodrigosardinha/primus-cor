package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.*;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@SessionScoped
@Named("notificacaoControlador")
public class NotificacaoControlador implements Serializable {

    private static final long serialVersionUID = -5230596518630831183L;

    private Notificacao notificacao;

    private List<Notificacao> notificacoes;

    private List<TipoAtividade> tiposDeAtividade;

    private List<Label> labelsSelecionados = new ArrayList<Label>();

    private List<Label> labelsNovos = new ArrayList<Label>();

    private List<GrupoTelegram> gruposTelegram;

    private List<GrupoTelegram> gruposTelegramSelecionados = new ArrayList<GrupoTelegram>();

    private Workspace workspace;

    private final EnumModulo modulo = EnumModulo.NOTIFICACAO;

    @Inject
    private TodasAsNotificacoes todasAsNotificacoes;

    @Inject
    private TodasAsAtividades todasAsAtividades;

    @Inject
    private TodasAsDemandas todasAsDemandas;

    @Inject
    TodosOsTiposDeAtividades todosOsTiposDeAtividades;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    Autenticador autenticador;

    @PostConstruct
    private void inicializar() {

        tiposDeAtividade = new ArrayList<TipoAtividade>();

        gruposTelegram = new ArrayList<GrupoTelegram>();
        gruposTelegram.addAll(todasAsNotificacoes.obterGruposTelegram());

        workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
        tiposDeAtividade.addAll(todosOsTiposDeAtividades.obterTodosDoWorkspace(workspace));

        notificacoes = new ArrayList<Notificacao>();
        notificacoes.addAll(todasAsNotificacoes.obterNotificacoesWorkspace(workspace));
    }

    public void mudaStatus(Notificacao notificacao) {
        notificacao.setAtiva(notificacao.getAtiva() == null || !notificacao.getAtiva());
        todasAsNotificacoes.colocar(notificacao);
        inicializar();
    }

    public String nova() {

        notificacao = new Notificacao();
        labelsSelecionados = new ArrayList<Label>();
        gruposTelegramSelecionados = new ArrayList<GrupoTelegram>();

        return "notificacao_edit";
    }

    public String editar(Notificacao notificacao) {

        this.notificacao = todasAsNotificacoes.obterPorId(notificacao.getId());

        labelsSelecionados = new ArrayList<Label>();
        labelsSelecionados.addAll(notificacao.getLabelsList());

        gruposTelegramSelecionados = new ArrayList<GrupoTelegram>();
        gruposTelegramSelecionados.addAll(notificacao.getGrupoTelegramList());

        return "notificacao_edit";
    }

    public String salvar() {

        notificacao.getLabels().clear();
        notificacao.getGruposTelegram().clear();
        notificacao.setWorkspace(workspace);
        notificacao.setAtiva(true);

        if (labelsSelecionados != null) {
            notificacao.getLabels().addAll(labelsSelecionados);
        }

        if (gruposTelegramSelecionados != null) {
            notificacao.getGruposTelegram().addAll(gruposTelegramSelecionados);
        }

        if (todasAsNotificacoes.colocar(notificacao)) {
            Message.send("Notificação salva com sucesso!");
        } else {
            Message.send("Erro ao salvar notificação, tente novamente!");
            return "";
        }

        inicializar();

        return "notificacao";
    }

    public String remover(Notificacao notificacao) {

        try {
            todasAsNotificacoes.remover(notificacao);
            Message.send(FacesMessage.SEVERITY_INFO,
                    "Registro excluído!","Excluída com sucesso");
        } catch (Exception e) {
            Message.send(FacesMessage.SEVERITY_ERROR, "Falha na exclusão", "Não foi possível excluir");
        }
        inicializar();

        return "notificacao";
    }

    public List<Label> completeLabels(String busca) {

        workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());

        List<Label> filtro = new ArrayList<Label>();
        for (Label l : workspace.getLabels()) {
            if (l.getDescricao().toUpperCase().contains(busca.toUpperCase())) {
                filtro.add(l);
            }
        }
        return filtro;
    }

    private List<Label> getLabelsNovos() {
        return labelsNovos;
    }

    public List<Label> listaLabelsNovos() {
        for (Label l : autenticador.getUsuario().getWorkspaceSelecionado().getLabels()) {
            if ((!notificacao.getLabels().contains(l)) && (!getLabelsNovos().contains(l))) {
                getLabelsNovos().add(l);
            }//if
        }//for
        return getLabelsNovos();
    }

    public void salvarLabels() {
        notificacao.getLabels().addAll(getLabelsSelecionados());
    }

    public void limparNovosLabels() {
        labelsNovos = new ArrayList<Label>();
        if (labelsSelecionados != null) {
            labelsNovos.addAll(labelsSelecionados);
        }
    }


    public Notificacao getNotificacao() {
        return notificacao;
    }

    public void setNotificacao(Notificacao notificacaNOTIFICACAOo) {
        this.notificacao = notificacao;
    }

    public List<Notificacao> getNotificacoes() {
        inicializar();
        return notificacoes;
    }

    public void setNotificacoes(List<Notificacao> notificacoes) {
        this.notificacoes = notificacoes;
    }

    public List<TipoAtividade> getTiposDeAtividade() {
        return tiposDeAtividade;
    }

    public void setTiposDeAtividade(List<TipoAtividade> tiposDeAtividade) {
        this.tiposDeAtividade = tiposDeAtividade;
    }

    public List<Label> getLabelsSelecionados() {
        return labelsSelecionados;
    }

    public void setLabelsSelecionados(List<Label> labelsSelecionados) {
        this.labelsSelecionados = labelsSelecionados;
    }

    public List<GrupoTelegram> getGruposTelegram() {
        return gruposTelegram;
    }

    public void setGruposTelegram(List<GrupoTelegram> gruposTelegram) {
        this.gruposTelegram = gruposTelegram;
    }

    public List<GrupoTelegram> getGruposTelegramSelecionados() {
        return gruposTelegramSelecionados;
    }

    public void setGruposTelegramSelecionados(List<GrupoTelegram> gruposTelegramSelecionados) {
        this.gruposTelegramSelecionados = gruposTelegramSelecionados;
    }

    public EnumModulo getModulo() {
        return modulo;
    }
}
