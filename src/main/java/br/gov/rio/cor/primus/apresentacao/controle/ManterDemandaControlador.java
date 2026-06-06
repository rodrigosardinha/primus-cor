package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.*;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;
import br.gov.rio.cor.primus.recursos.util.TelegramHelper;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Named("manterDemandaControlador")
@SessionScoped
public class ManterDemandaControlador implements Serializable {


    private List<Label> labelsNovos = new ArrayList<Label>();
    private static final long serialVersionUID = 1L;

    @Inject
    TodasAsDemandas todasAsDemandas;

    @Inject
    TodasAsEscalas todasAsEscalas;

    @Inject
    TodosOsLocais todosOsLocais;

    @Inject
    TodasAsRegioes todasAsRegioes;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    TodosOsOrgaos todosOsOrgaos;

    @Inject
    TodasAsInstalacoes todasAsInstalacoes;

    @Inject
    TodosOsComentarios todosOsComentarios;

    @Inject
    TodosOsLogs todosOsLogs;

    @Inject
    Autenticador autenticador;

    private List<Label> labelsSelecionados = new ArrayList<Label>();

    private final EnumModulo modulo = EnumModulo.DEMANDA;


    @Inject
    TodasAsNotificacoes todasAsNotificacoes;

    private Demanda demanda;

    private String origem;
    private boolean novoComentario;

    private Comentario comentario;

    private List<Demanda> demandas = new ArrayList<Demanda>();
    private List<Regiao> clusters = new ArrayList<Regiao>();
    private List<Orgao> orgaos = new ArrayList<Orgao>();
    private List<Notificacao> notificacoes = new ArrayList<Notificacao>();

    private Date inicio;
    private Date fim;
    private Orgao orgao;

    private Set<Arquivo> arquivos = new HashSet<Arquivo>();
    private List<Arquivo> arquivosApagados = new ArrayList<Arquivo>();
    private List<Arquivo> arquivosDoWorkspace = new ArrayList<Arquivo>();
    private List<Arquivo> arquivosSelecionadosDoWorkspace = new ArrayList<Arquivo>();

    private final Long GRUPO_TELEGRAM_PRIMUS = -1001608406294L;

    @PostConstruct
    public void iniciarlizar() {
        Calendar data = Calendar.getInstance();
        data.set(Calendar.HOUR_OF_DAY, 0);
        data.set(Calendar.MINUTE, 0);
        data.set(Calendar.SECOND, 0);
        //data.add(Calendar.DAY_OF_MONTH,-1);
        inicio = data.getTime();
        data.add(Calendar.DAY_OF_MONTH, +1);
        data.add(Calendar.SECOND, -1);
        fim = data.getTime();
        arquivosApagados = new ArrayList<Arquivo>();
        obterArquivosDoWorkspace();
    }

    public String iniciar() {
        atualizarListaDemanda();
        atualizarListaOrgaos();
        demanda = new Demanda();
        return "demanda";
    }

    public List<Regiao> obterClusters() {
        clusters = new ArrayList<Regiao>();
        clusters.addAll(todasAsRegioes.obterTodas());
        return clusters;
    }

    public List<Instalacao> obterInstalacoes() {
        ArrayList<Instalacao> instalacoes = new ArrayList<Instalacao>();
        instalacoes.addAll(todasAsInstalacoes.obterTodas());
        return instalacoes;
    }

    public String editar(Demanda _demanda) {
        return this.editar(_demanda, "demanda");
    }

    public void selecionar(Demanda _demanda) {
        demanda = todasAsDemandas.obterPorId(_demanda.getId());
    }

    /* Métodos para comentários */
    public String comentar(Demanda _demanda) {
        return this.comentar(_demanda, "demanda");
    }

    public String comentar(Demanda _demanda, String origem) {
        this.origem = origem;
        demanda = todasAsDemandas.obterPorId(_demanda.getId());
        novoComentario();
        return "demanda_comentario";
    }

    public void salvarComentario() {
        if (novoComentario) {
            demanda = todasAsDemandas.obterPorId(demanda.getId());
            comentario.setData(Calendar.getInstance().getTime());
            comentario.setUsuario(autenticador.getUsuario());
            this.demanda.getComentarios().add(comentario);
            todasAsDemandas.colocar(demanda);
            registrarLogComentario(comentario, demanda, EnumLogOperacao.INCLUSAO);
        } else {
            todosOsComentarios.colocar(comentario);
            registrarLogComentario(comentario, demanda, EnumLogOperacao.ALTERACAO);
        }
        demanda = todasAsDemandas.obterPorId(demanda.getId());
        novoComentario();
    }

    public void removerComentario(Comentario comentario) {
        demanda.getComentarios().remove(comentario);
        todasAsDemandas.colocar(demanda);
        demanda = todasAsDemandas.obterPorId(demanda.getId());
        registrarLogComentario(comentario, demanda, EnumLogOperacao.EXCLUSAO);
    }

    public Comentario getComentario() {
        return comentario;
    }

    public void setComentario(Comentario comentario) {
        this.comentario = comentario;
    }

    public void novoComentario() {
        novoComentario = true;
        comentario = new Comentario();
    }

    public void editarComentario(Comentario comentario) {
        novoComentario = false;
        setComentario(comentario);
    }

	/* fim de métodos para comentários*/

    public String editar(Demanda _demanda, String origem) {
        this.origem = origem;
        demanda = todasAsDemandas.obterPorId(_demanda.getId());

        arquivos = new HashSet<Arquivo>();
        arquivos.addAll(demanda.getArquivos());
        arquivos.addAll(demanda.getLinks());
        arquivosSelecionadosDoWorkspace = new ArrayList<Arquivo>();
        arquivosSelecionadosDoWorkspace.addAll(arquivos);

        //Código para inicializar o workspace da Demanda, já que vai para edição.
        Workspace workspace = todosOsWorkspaces.obterPorId(demanda.getWorkspace().getId());
        demanda.setWorkspace(workspace);
        return "demanda_edit";
    }

    public List<Demanda> obterLista() {
        return demandas;
    }

    public List<Orgao> obterOrgaos() {
        return orgaos;
    }

    private void notificar(Demanda demanda) {

        notificacoes = new ArrayList<Notificacao>();
        notificacoes.addAll(todasAsNotificacoes.obterNotificacoesInicioConclusaoAtivas());

        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        for (Notificacao n : notificacoes) {

            if (n.getTipo() == EnumTipo.DEMANDA || n.getTipo() == EnumTipo.ATIVIDADE_DEMANDA) {

                boolean notificar = true;

                if (demanda.obterInfo() != null) {
                    for (int i = 0; i < demanda.obterInfo().length(); i++) {
                        JSONObject object = demanda.obterInfo().getJSONObject(i);
                        if (object.has("notificacao_id")) {
                            Long id = object.getLong("notificacao_id");
                            if (id.equals(n.getId())) {
                                notificar = false;
                            }

                        }
                    }
                }

                if (!n.getTempoNotificacao().getStatusDemanda().equals(demanda.getStatus())) {
                    notificar = false;
                }
                if (n.getTipoDemanda() != null) {
                    if (!n.getTipoDemanda().equals(demanda.getTipo())) {
                        notificar = false;
                    }
                }

                if (n.getCriticidade() != null) {
                    if (!n.getCriticidade().equals(demanda.getCriticidade())) {
                        notificar = false;
                    }
                }

                if (n.getLabelsList().size() > 0) {
                    if (!n.getLabelsList().contains(demanda.getLabelsList())) {
                        notificar = false;
                    }
                }


                if (notificar) {

                    StringBuilder mensagem = new StringBuilder();
                    JSONObject info = null;

                    String fimDemanda = demanda.getFim() != null ? "FIM: " + df.format(demanda.getFim()) + "\n" : "";
                    String resolucao = demanda.getResolucao() != null ? "RESOLUCAO: " + demanda.getResolucao() : "";

                    mensagem.append("[PRIMUS - ").append(n.getDescricao()).append("]");
                    mensagem.append("\n");
                    mensagem.append("LABELS: ");
                    for (Label l : demanda.getLabelsList()) {
                        mensagem.append(l.getDescricao());
                        if (demanda.getLabelsList().indexOf(l) != demanda.getLabelsList().size() -1){
                            mensagem.append(", ");
                        }
                    }
                    mensagem.append("\n");
                    mensagem.append("DEMANDA: ").append(demanda.getDescricao());
                    mensagem.append("\n");
                    mensagem.append("ORIGEM: ").append(demanda.getOrigem().getNome());
                    mensagem.append("\n");
                    mensagem.append("ENVOLVIDOS: ");
                    for (Orgao o : demanda.getEnvolvidosList()) {
                        mensagem.append(o.getSigla());
                        if (demanda.getEnvolvidosList().indexOf(o) != demanda.getEnvolvidosList().size() -1){
                            mensagem.append(", ");
                        }
                    }
                    mensagem.append("\n");
                    if (!demanda.getObservacao().isEmpty()) {
                        mensagem.append("OBSERVAÇÕES: ").append(demanda.getObservacao());
                        mensagem.append("\n");
                    }
                    mensagem.append("ID: ").append(demanda.getId());
                    mensagem.append("\n");
                    mensagem.append("TIPO: ").append(demanda.getTipo().getLabel());
                    mensagem.append("\n");
                    mensagem.append("INÍCIO: ").append(df.format(demanda.getInicio()));
                    mensagem.append("\n");
                    mensagem.append(fimDemanda);
                    mensagem.append(resolucao);

                    if (demanda.obterInfo() != null) {
                        info = new JSONObject(demanda.obterInfo());
                    } else {
                        info = new JSONObject();
                    }
                    info.put("notificacao_id", n.getId());
                    info.put("tipo", "notificacao");
                    info.put("status", demanda.getStatus().getLabel());
                    info.put("data", df.format(Calendar.getInstance().getTime()));
                    info.put("iniciada", df.format(Calendar.getInstance().getTime()));
                    demanda.adicionarInfo(info);

                    List<String> mensagens = new ArrayList<String>();
                    mensagens.add(mensagem.toString());

                    TelegramHelper.enviarMensagem(n.getGrupoTelegramList(), mensagens);

                    todasAsDemandas.colocar(demanda);
                }
            }
        }
    }

    public String enviarParaTelegram(Demanda demanda) {

        notificacoes = new ArrayList<Notificacao>();
        notificacoes.addAll(todasAsNotificacoes.obterNotificacoesInicioConclusaoAtivas());

        Demanda d = todasAsDemandas.obterEnvolvidos(demanda);

        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");

                    StringBuilder mensagem = new StringBuilder();
                    JSONObject info = null;

                    String fimDemanda = d.getFim() != null ? "FIM: " + df.format(d.getFim()) + "\n" : "";
                    String resolucao = d.getResolucao() != null ? "RESOLUCAO: " + d.getResolucao() : "";

                    mensagem.append("[PRIMUS - DEMANDAS COR]");
                    mensagem.append("\n");
                    mensagem.append("LABELS: ");
                    for (Label l : d.getLabelsList()) {
                        mensagem.append(l.getDescricao());
                        if (d.getLabelsList().indexOf(l) != d.getLabelsList().size() -1){
                            mensagem.append(", ");
                        }
                    }
                    mensagem.append("\n");
                    mensagem.append("DEMANDA: ").append(d.getDescricao());
                    mensagem.append("\n");
                    mensagem.append("ORIGEM: ").append(d.getOrigem().getSigla());
                    mensagem.append("\n");
                    mensagem.append("ENVOLVIDOS: ");
                    for (Orgao o : d.getEnvolvidosList()) {
                        mensagem.append(o.getSigla());
                        if (d.getEnvolvidosList().indexOf(o) != d.getEnvolvidosList().size() -1){
                            mensagem.append(", ");
                        }
                    }
                    mensagem.append("\n");
                    if (!d.getObservacao().isEmpty()) {
                        mensagem.append("OBSERVAÇÕES: ").append(d.getObservacao());
                        mensagem.append("\n");
                    }
                    mensagem.append("ID: ").append(d.getId());
                    mensagem.append("\n");
                    mensagem.append("TIPO: ").append(d.getTipo().getLabel());
                    mensagem.append("\n");
                    mensagem.append("INÍCIO: ").append(df.format(d.getInicio()));
                    mensagem.append("\n");
                    mensagem.append(fimDemanda);
                    mensagem.append(resolucao);

                    List<String> mensagens = new ArrayList<String>();
                    mensagens.add(mensagem.toString());

                    TelegramHelper.enviarMensagem(GRUPO_TELEGRAM_PRIMUS, mensagens);

                    return "demanda_list";

    }

    public String salvar() {
        if (demanda.getTipo().equals(EnumTipoDemanda.INFORMACAO)) {
            demanda.setStatus(null);
            demanda.setFim(null);
        } else {
            if (demanda.getStatus() == null) {
                Message.send("Informe o status");
                return "";
            }//if
        }//if

        if (demanda.getTipo().equals(EnumTipoDemanda.OCORRENCIA)) {
            if (demanda.getStatus().equals(EnumStatusDemanda.CONCLUIDA) && demanda.getFim() == null) {
                demanda.setFim(Calendar.getInstance().getTime());
            } else if (!demanda.getStatus().equals(EnumStatusDemanda.CONCLUIDA)) {
                demanda.setFim(null);
            }
        }
        EnumLogOperacao operacao = demanda.getId() == null ? EnumLogOperacao.INCLUSAO : EnumLogOperacao.ALTERACAO;
        if (todasAsDemandas.colocar(demanda)) {
            registrarLog(demanda, operacao);
            notificar(demanda);
            gravarArquivos();
            Message.send("Demanda salva com sucesso!");
        } else {
            Message.send("Erro ao salvar demanda, tente novamente!");
            return "";
        }
        atualizarListaDemanda();
        return origem;
    }

    public String remover(Demanda _demanda) {
        try {
            todasAsDemandas.remover(_demanda);
            registrarLog(_demanda, EnumLogOperacao.EXCLUSAO);
            atualizarListaDemanda();
            Message.send(FacesMessage.SEVERITY_INFO, "Registro excluído!", "Excluída com sucesso");
        } catch (Exception e) {
            Message.send(FacesMessage.SEVERITY_ERROR, "Falha na exclusão", "Não foi possível excluir");
        }
        return "demanda";
    }

    public List<Orgao> completeOrgao(String busca) {

        List<Orgao> filtro = new ArrayList<Orgao>();
        for (Orgao o : orgaos) {
            if (o.getSigla().toUpperCase().contains(busca.toUpperCase())
                    || o.getNome().toUpperCase().contains(busca.toUpperCase())) {
                filtro.add(o);
            }
        }
        return filtro;
    }

    public List<Label> completeLabels(String busca) {

        List<Label> filtro = new ArrayList<Label>();
        for (Label l : demanda.getWorkspace().getLabels()) {
            if (l.getDescricao().toUpperCase().contains(busca.toUpperCase())) {
                filtro.add(l);
            }
        }
        return filtro;
    }

    public void atualizarListaDemanda() {
        demandas = new ArrayList<Demanda>();
        if (autenticador.getUsuario().getWorkspaceSelecionado() != null && autenticador.getUsuario().getWorkspaceSelecionado().getId() != null) {
            demandas.addAll(todasAsDemandas.obterTodasDesc(autenticador.getUsuario().getWorkspaceSelecionado(), inicio, fim, orgao));
        } else {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Nenhum Workspace selecionado!", "Selecione um Workspace para visualizar as Demandas");
            FacesContext.getCurrentInstance().addMessage(null, m);
        }

    }

    private void atualizarListaOrgaos() {
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());
    }

    public boolean isOcorrencia() {
        if (demanda == null || demanda.getTipo() == null) {
            return false;
        }
        return demanda.getTipo().equals(EnumTipoDemanda.OCORRENCIA);
    }

    public String nova() {
        arquivos = new HashSet<Arquivo>();
        arquivosSelecionadosDoWorkspace = new ArrayList<Arquivo>();
        return this.nova("demanda");
    }

    public String nova(String origem) {
        this.origem = origem;
        demanda = new Demanda();
        demanda.setInicio(Calendar.getInstance().getTime());
        demanda.setOrigem(autenticador.getUsuario().getOrgao());
        Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
        demanda.setWorkspace(workspace);

        return "demanda_edit";
    }

    public Demanda getDemanda() {
        return demanda;
    }

    public void setDemanda(Demanda demanda) {
        this.demanda = demanda;
    }

    public List<Escala> obterEscalaDoDia() {
        List<Escala> escalas = new ArrayList<Escala>();
        if (demanda != null && demanda.getId() != null) {
            demanda = todasAsDemandas.obterPorId(demanda.getId());
            escalas.addAll(todasAsEscalas.obterPorData(demanda.getInicio()));
            Iterator<Escala> i = escalas.iterator();
            while (i.hasNext()) {
                Escala e = i.next();
                /*Verificando relação da Escala com os orgãos*/
                if (!demanda.getEnvolvidos().contains(e.getContato().getOrgao()) &&
                        !demanda.getOrigem().equals(e.getContato().getOrgao())) {
                    i.remove();
                }//if
            }//while
        }//if


        return escalas;
    }

    public String getTituloDialogContatos() {
        final int quantidadeDePalavras = 5;
        if (demanda == null || demanda.getId() == null) {
            return "";
        }
        String[] desc = demanda.getDescricao().split(" ");
        String descricao = "";
        for (int x = 0; x < desc.length; x++) {
            if (x == quantidadeDePalavras) {
                break;
            }
            descricao = descricao.concat(desc[x]).concat(" ");
        }
        return demanda.getTipo().getLabel().concat(" - ").concat(descricao);
    }

    public String getOrigem() {
        return origem;
    }

    public Set<Regiao> obterRegioes() {
        Workspace workspace = todosOsWorkspaces.obterRegioes(demanda.getWorkspace());
        return workspace.getRegioes();
    }

    public String mostrarInformacaoOrigem() {
        if (this.getDemanda().getId() == null) {
            this.getDemanda().setOrigem(autenticador.getUsuario().getOrgao());
        }//if
        return " " + this.getDemanda().getOrigem().getSigla() + " - " + this.getDemanda().getOrigem().getNome();
    }

    public boolean podeSalvarDemanda() {
        return podeSalvarDemanda(this.getDemanda());
    }

    public boolean podeSalvarDemanda(Demanda demanda) {
        if (autenticador.podeAdicionarEditar(modulo)) {
            return true;
        } else {
            if (autenticador.podeAdicionarEditar(modulo)) {
                if (autenticador.getUsuario().getOrgao().equals(demanda.getOrigem())) {
                    return true;
                }//if
            } else {
                return false;
            }//if
            return false;
        }//if    
    }

    public List<Orgao> obterEnvolvidosAsList(Demanda demanda) {
        Demanda _demanda = todasAsDemandas.obterEnvolvidos(demanda);
        return _demanda.getEnvolvidosList();
    }

    public Date getInicio() {
        return inicio;
    }

    public void setInicio(Date inicio) {
        this.inicio = inicio;
    }

    public Date getFim() {
        return fim;
    }

    public void setFim(Date fim) {
        this.fim = fim;
    }

    public Orgao getOrgao() {
        return orgao;
    }

    public void setOrgao(Orgao orgao) {
        this.orgao = orgao;
    }

    private void registrarLog(Demanda demanda, EnumLogOperacao operacao) {
        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        JSONObject json = new JSONObject();
        json.put("ID", demanda.getId());
        json.put("DESCRICAO", demanda.getDescricao());
        json.put("STATUS", demanda.getStatus() == null ? "" : demanda.getStatus().getLabel());
        json.put("INICIO", df.format(demanda.getInicio()));
        json.put("FIM", demanda.getFim() == null ? "" : df.format(demanda.getFim()));
        json.put("TIPO", demanda.getTipo() == null ? "" : demanda.getTipo().getLabel());
        json.put("REGIAO", demanda.getRegiao() == null ? "" : demanda.getRegiao().getDescricao());
        json.put("WORKSPACE", demanda.getWorkspace().getTitulo());

        Log log = new Log(Calendar.getInstance().getTime(),
                Long.valueOf(autenticador.getUsuario().getId()),
                autenticador.getUsuario().getNome(),
                operacao,
                "Demanda",
                json.toString(), "Demanda", demanda.getId());

        todosOsLogs.colocar(log);
    }

    private void registrarLogComentario(Comentario comentario, Demanda demanda, EnumLogOperacao operacao) {
        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        JSONObject json = new JSONObject();
        json.put("ID", demanda.getId());
        json.put("DEMANDA", demanda.getDescricao());
        json.put("COMENTARIO", comentario.getTexto());
        json.put("WORKSPACE", demanda.getWorkspace().getTitulo());
        json.put("DT_COMENTARIO", df.format(comentario.getData()));
        Log log = new Log(Calendar.getInstance().getTime(),
                Long.valueOf(autenticador.getUsuario().getId()),
                autenticador.getUsuario().getNome(),
                operacao,
                "Demanda",
                json.toString(), "Demanda", demanda.getId());

        todosOsLogs.colocar(log);
    }

    /* Métodos de arquivos */
    private void gravarArquivos() {

        File file;
        for (Arquivo a : demanda.getArquivos()) {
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

    }

    public void novoArquivo(FileUploadEvent event) {
        Arquivo arquivo = new Arquivo();
        arquivo.setFile(event.getFile());
        arquivo.setLabel(event.getFile().getFileName());
        arquivo.setDemanda(demanda);
        arquivo.setLocal("/uploads/" + String.valueOf(Calendar.getInstance().getTime().getTime())
                + event.getFile().getFileName());
        demanda.getArquivos().add(arquivo);
        arquivos.add(arquivo);
    }


    private void obterArquivosDoWorkspace() {
        Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
        arquivosDoWorkspace = new ArrayList<Arquivo>();
        arquivosDoWorkspace.addAll(workspace.getArquivos());
    }

    public void adicionarArquivosDoWorkspace() {
        arquivos.clear();
        arquivos.addAll(arquivosSelecionadosDoWorkspace);
        arquivos.addAll(demanda.getArquivos());
        for (Arquivo arquivo : arquivosSelecionadosDoWorkspace) {
            demanda.getLinks().add(arquivo);
            arquivos.add(arquivo);
        }
    }

    /*Manipulação de arquivos para upload*/
    public void removerArquivo(Arquivo arquivo) {
        arquivosApagados.add(arquivo);

        if (demanda.getLinks().contains(arquivo)) {
            demanda.getLinks().remove(arquivo);
        }
        if (demanda.getArquivos().contains(arquivo)) {
            demanda.getArquivos().remove(arquivo);
        }
        arquivos.remove(arquivo);
        arquivosSelecionadosDoWorkspace.remove(arquivo);
    }

    public boolean isWorkspace(Arquivo arquivo){
        return demanda.getLinks().contains(arquivo);
    }

    public List<Arquivo> getArquivosOrdenados(){
        List<Arquivo> arquivos = new ArrayList<Arquivo>(this.arquivos);
        Collections.sort(arquivos, new Comparator<Arquivo>()
        {
            @Override
            public int compare(Arquivo a1, Arquivo a2)
            {
                int resultado = 0;
                try {
                    return a1.getLabel().toUpperCase().compareTo(a2.getLabel().toUpperCase());
                } catch (Exception e){
                    System.out.println(e.getMessage());
                }
                return resultado;
            }
        });
        return arquivos;
    }

	/* fim de métodos de arquivos */

	/* Labels*/

    public void salvarLabels() {
        demanda.getLabels().addAll(getLabelsSelecionados());
        //salvar();
    }

    public List<Label> listaLabelsNovos() {
        setLabelsSelecionados(new ArrayList<Label>());
        labelsNovos = new ArrayList<Label>();
        for (Label l : autenticador.getUsuario().getWorkspaceSelecionado().getLabels()) {
            if ((!demanda.getLabels().contains(l)) && (!getLabelsNovos().contains(l))) {
                getLabelsNovos().add(l);
            }
        }

        Collections.sort(this.labelsNovos, new Comparator<Label>() {
            @Override
            public int compare(Label o1, Label o2) {
                try {
                    return o1.getDescricao().compareTo(o2.getDescricao());
                } catch (Exception e) {
                    return o1.getId().compareTo(o2.getId());
                }
            }
        });

        return getLabelsNovos();
    }

    public void limparNovosLabels() {
        labelsNovos = new ArrayList<Label>();
    }

    public List<Label> getLabelsNovos() {
        return labelsNovos;
    }

    public void setLabelsNovos(List<Label> labelsNovos) {
        this.labelsNovos = labelsNovos;
    }

    public List<Label> getLabelsSelecionados() {
        return labelsSelecionados;
    }

    public void setLabelsSelecionados(List<Label> labelsSelecionados) {
        this.labelsSelecionados = labelsSelecionados;
    }

    public Set<Arquivo> getArquivos() {
        return arquivos;
    }

    public void setArquivos(Set<Arquivo> arquivos) {
        this.arquivos = arquivos;
    }

    public List<Arquivo> getArquivosDoWorkspace() {
        return arquivosDoWorkspace;
    }

    public void setArquivosDoWorkspace(List<Arquivo> arquivosDoWorkspace) {
        this.arquivosDoWorkspace = arquivosDoWorkspace;
    }

    public List<Arquivo> getArquivosSelecionadosDoWorkspace() {
        return arquivosSelecionadosDoWorkspace;
    }

    public void setArquivosSelecionadosDoWorkspace(List<Arquivo> arquivosSelecionadosDoWorkspace) {
        this.arquivosSelecionadosDoWorkspace = arquivosSelecionadosDoWorkspace;
    }

    /*fim de labels*/

    public EnumModulo getModulo() {
        return modulo;
    }
}
