package br.gov.rio.cor.primus.apresentacao.controle;

import java.io.Serializable;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.rio.cor.primus.recursos.util.CollectionUtil;
import br.gov.rio.cor.primus.recursos.util.Configuracao;
import org.apache.commons.collections4.CollectionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.primefaces.event.CellEditEvent;

import br.gov.rio.cor.primus.dominio.Atividade;
import br.gov.rio.cor.primus.dominio.Contato;
import br.gov.rio.cor.primus.dominio.Demanda;
import br.gov.rio.cor.primus.dominio.EnumCriticidade;
import br.gov.rio.cor.primus.dominio.EnumLogOperacao;
import br.gov.rio.cor.primus.dominio.EnumStatusAtividade;
import br.gov.rio.cor.primus.dominio.EnumStatusDemanda;
import br.gov.rio.cor.primus.dominio.EnumTipo;
import br.gov.rio.cor.primus.dominio.EnumTipoDemanda;
import br.gov.rio.cor.primus.dominio.Escala;
import br.gov.rio.cor.primus.dominio.GrupoTelegram;
import br.gov.rio.cor.primus.dominio.Label;
import br.gov.rio.cor.primus.dominio.Log;
import br.gov.rio.cor.primus.dominio.Notificacao;
import br.gov.rio.cor.primus.dominio.Orgao;
import br.gov.rio.cor.primus.dominio.Regiao;
import br.gov.rio.cor.primus.dominio.Task;
import br.gov.rio.cor.primus.dominio.TipoAtividade;
import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.dominio.controledeacesso.Acesso;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.infra.Telegram;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsDemandas;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsEscalas;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsNotificacoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsRegioes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsLogs;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsOrgaos;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsTiposDeAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;
import br.gov.rio.cor.primus.recursos.util.URLReader;

@Named("monitoramentoControlador")
@SessionScoped
public class MonitoramentoControlador implements Serializable {
    private static final long serialVersionUID = 1L;
    @Inject
    TodosOsWorkspaces todosOsEventos;

    @Inject
    TodasAsAtividades todasAsAtividades;

    @Inject
    TodasAsDemandas todasAsDemandas;
    @Inject
    TodosOsOrgaos todosOsOrgaos;
    @Inject
    TodasAsRegioes todasAsRegioes;
    @Inject
    TodasAsEscalas todasAsEscalas;
    @Inject
    TodosOsWorkspaces todosOsWorkspaces;
    @Inject
    TodosOsTiposDeAtividades todosOsTiposDeAtividades;
    @Inject
    ManterDemandaControlador manterDemandaControlador;
    @Inject
    ManterAtividadeControlador manterAtividadeControlador;
    @Inject
    TodosOsLogs todosOsLogs;
    @Inject
    TodasAsNotificacoes todasAsNotificacoes;

    @Inject
    TodosOsUsuarios todosOsUsuarios;

    @Inject
    Autenticador autenticador;
    //private List<Atividade> atividades;
    private List<Task> tasks;
    private List<Orgao> orgaos;
    private List<Notificacao> notificacoes;

    private final EnumModulo modulo = EnumModulo.MONITORAMENTO;

    /* Filtros*/
    private Date inicio, fim;
    private List<Regiao> regioes = new ArrayList<Regiao>();
    private Orgao responsavel;
    private EnumCriticidade criticidade;
    private EnumStatusAtividade status;
    private EnumStatusDemanda statusDemanda = null;
    private boolean exibirAtividades = true;
    private boolean exibirDemandas = true;
    private List<Label> labels;
    private List<Escala> listaEscala;
    private TipoAtividade tipoAtividade;
    private boolean filtroInteligente = false;
    private List<Workspace> workspacesSelecionado = new ArrayList<Workspace>();
    private boolean visaoSimplificada = false;
    
    /*Dashboard*/
    private Integer aguardando, emAndamento, atrasada, concluida, informacao, demandaAberta, demandaFechada;

    /* Integração com a API do Comando — endpoint e credenciais externalizados via configuração. */

    private static final String urlComando = Configuracao.obter("comando.url", "https://comando.example.gov.br");
    private static final String usuario = Configuracao.obter("comando.usuario", "usuario");
    private static final String senha = Configuracao.obter("comando.senha", "senha");

    public List<Escala> obterEscalaDoDia() {
        /* Refazer tudo */
        List<Escala> escalas = new ArrayList<Escala>();
        return escalas;
    }

    public List<Workspace> getWorkspaces() {
        return obterMeusWorkspaces(autenticador.getUsuario());
    }

    public List<Workspace> obterMeusWorkspaces(Usuario usuario){

        List<Workspace> workspaces = todosOsWorkspaces.obterTodosAtivos();

        List<Workspace> workspacesDoUsuario = new ArrayList<Workspace>();

        for (Workspace w : workspaces){
                for (Acesso a : w.getAcessos()){
                    if (a.getUsuario() != null && a.getUsuario().equals(usuario)){
                        workspacesDoUsuario.add(w);
                    }
                }
        }
        return workspacesDoUsuario;
    }

    public void selecionarTask(Task _task) {
        this.taskSelecionada = _task;
    }

    private Task taskSelecionada;

    public List<Orgao> obterOrgaos() {
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());
        return orgaos;
    }

    public List<Task> obterTasks() {


        return tasks;
    }

    public String chamar() {
        atualizarListaTasks();
        return "monitoramento_evento";
    }

    @PostConstruct
    public void inicializar() {
        limpar();
        taskSelecionada = new Task();
    }

    public void limpar() {
        inicio = fim = null;
        regioes = new ArrayList<Regiao>();
        responsavel = null;
        criticidade = null;
        status = null;
        tipoAtividade = null;
        visaoSimplificada = false;
        exibirAtividades = true;
        exibirDemandas = true;
        statusDemanda = null;
        filtroInteligente = true;
        labels = new ArrayList<Label>() {
            /* Sobrescrevendo o toString para exibir no filtro */
            private static final long serialVersionUID = 1L;

            @Override
            public String toString() {
                try {
                    String outputLabels = "";
                    for (Label l : this) {
                        outputLabels = outputLabels.concat(l.getDescricao()).concat(",");
                    }

                    return outputLabels.substring(0, outputLabels.length() - 1);
                } catch (Exception e) {
                    return "";
                }
            }
        };

        workspacesSelecionado = new ArrayList<Workspace>() {
            /* Sobrescrevendo o toString para exibir no filtro */
            private static final long serialVersionUID = 1L;

            @Override
            public String toString() {
                try {
                    String outputLabels = "";
                    for (Workspace w : this) {
                        outputLabels = outputLabels.concat(w.getTitulo()).concat(",");
                    }
                    return outputLabels.substring(0, outputLabels.length() - 1);
                } catch (Exception e) {
                    return "";
                }
            }
        };

        /*
        workspacesSelecionado.add(autenticador.getUsuario().getWorkspaceSelecionado());
        */
        for (Long id : getWorkspacesDoUsuario()) {
            Workspace w = todosOsWorkspaces.obterPorId(id);
            if (w.getAtivo()) {
                workspacesSelecionado.add(w);
            }
        }

        limitarDataMonitoramento();
        atualizarListaTasks();
    }

    private boolean labelInTask(Task task) {
        for (Label l : labels) {
            if (task instanceof Atividade) {
                if (((Atividade) task).getLabels().contains(l)) {
                    return true;
                }
            } else {
                if (((Demanda) task).getLabels().contains(l)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void atualizarListaTasks() {
        try {
            /* TODO rever os filtros*/
            tasks = new ArrayList<Task>();

            gravarPreferenciasDoUsuario(autenticador.getUsuario());

            Calendar agora1hfrente = Calendar.getInstance();
            if(visaoSimplificada){
            	agora1hfrente.add(Calendar.MINUTE, 2);
            } else {
            	agora1hfrente.add(Calendar.HOUR_OF_DAY, -1);
            }
            
            if (exibirAtividades) {
                List<Atividade> atividades = new ArrayList<Atividade>();
                for (Workspace w : workspacesSelecionado) {
                    atividades.addAll(todasAsAtividades.obterTodasMonitoramento(inicio, fim, responsavel, w, criticidade, status, regioes, labels, tipoAtividade));
                }

				/*TODO pesquisar e colocar no HQL*/
                /*filtro de labels*/
                if (labels.size() > 0 || this.filtroInteligente) {
                    Iterator<Atividade> iAtividade = atividades.iterator();
                    while (iAtividade.hasNext()) {
                        Atividade a = iAtividade.next();

                        if (this.filtroInteligente && a.getStatus() == EnumStatusAtividade.CONCLUIDA) {
                            Calendar dataFim = Calendar.getInstance();
                            dataFim.setTime(a.getFim() != null ? a.getFim() : a.getInicio());
                            if (agora1hfrente.compareTo(dataFim) > 0) {
                                iAtividade.remove();
                                continue;
                            }
                        }

                        if (labels.size() > 0 && !labelInTask(a)) {
                            iAtividade.remove();
                        }
                    }
                }
                tasks.addAll(atividades);
            }

            if (exibirDemandas) {
                List<Demanda> demandas = new ArrayList<Demanda>();
                for (Workspace w : workspacesSelecionado) {
                    demandas.addAll(todasAsDemandas.obterTodasMonitoramento(inicio, fim, responsavel, w, criticidade, statusDemanda, regioes, null));
                }

                if (labels.size() > 0 || this.filtroInteligente) {
                    Iterator<Demanda> iDemanda = demandas.iterator();
                    while (iDemanda.hasNext()) {
                        Demanda d = iDemanda.next();
                        if (this.filtroInteligente && (d.getStatus() == EnumStatusDemanda.CONCLUIDA || d.getTipo() == EnumTipoDemanda.INFORMACAO)) {
                            Calendar dataFim = Calendar.getInstance();
                            dataFim.setTime(d.getFim() != null ? d.getFim() : d.getInicio());
                            if (agora1hfrente.compareTo(dataFim) > 0) {
                                iDemanda.remove();
                                continue;
                            }
                        }
                        if (labels.size() > 0 && !labelInTask(d)) {
                            iDemanda.remove();
                        }
                    }
                }
                tasks.addAll(demandas);
            }
        } catch (Exception e) {
            tasks = new ArrayList<Task>();
        }//try


        gerarDadosDashboad();

        /* Adicionando fim das tarefas iniciadas*/
        List<Task> tasksAux = new ArrayList<Task>();
        for (Task t : tasks) {
            if (!t.getClassName().equals("Atividade")) {
                continue;
            }
            Atividade a = (Atividade) t;
            if ((a.getStatus().equals(EnumStatusAtividade.INICIADA) || a.getStatus().equals(EnumStatusAtividade.CONCLUIDA)) && a.getFim() != null && a.getId() != null) {
                Atividade atividadeFim;
                try {
                    atividadeFim = (Atividade) a.clone();
                } catch (CloneNotSupportedException e) {
                    e.printStackTrace();
                    continue;
                }
                atividadeFim.setDescricao("[FECHAMENTO] " + a.getDescricao());
                atividadeFim.setInicio(a.getFim());
                atividadeFim.setId(null);
                atividadeFim.setAtividadeOrigem(a.getId());
                tasksAux.add(atividadeFim);
            }
        }
        tasks.addAll(tasksAux);
        Collections.sort(tasks);
    }

    public void onCellEdit(CellEditEvent event) {
//		if(!event.getNewValue().equals(event.getOldValue())){
//			todasAsAtividades.colocar(atividades.get(event.getRowIndex()));
//			atualizarListaTasks();
//		}
    }

    public void toSet(List<Label> labels) {
        Set<Label> targetSet = new HashSet<Label>(labels);
    }

    private void notificar(Atividade atividade) {
        notificacoes = new ArrayList<Notificacao>();
        notificacoes.addAll(todasAsNotificacoes.obterNotificacoesInicioConclusaoAtivas());

        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        for (Notificacao n : notificacoes) {

            if (n.getTipo() == EnumTipo.ATIVIDADE || n.getTipo() == EnumTipo.ATIVIDADE_DEMANDA) {

                boolean notificar = true;

                if (atividade.obterInfo() != null) {
                    for (int i = 0; i < atividade.obterInfo().length(); i++) {
                        JSONObject object = atividade.obterInfo().getJSONObject(i);
                        if (object.has("notificacao_id")) {
                            Long id = object.getLong("notificacao_id");
                            if (id.equals(n.getId())) {
                                notificar = false;
                            }

                        }
                    }
                }

                if (!n.getTempoNotificacao().getStatusAtividade().equals(atividade.getStatus())) {
                    notificar = false;
                }

                if (n.getTipoAtividade() != null) {
                    if (!n.getTipoAtividade().equals(atividade.getTipoAtividade())) {
                        notificar = false;
                    }
                }

                if (n.getCriticidade() != null) {
                    if (!n.getCriticidade().equals(atividade.getCriticidade())) {
                        notificar = false;
                    }
                }

                if (n.getLabelsList().size() > 0) {
                    if(!CollectionUtils.containsAny(n.getLabelsList(),atividade.getLabelsList())) {
                        notificar = false;
                    }
                }

                if (notificar) {

                    StringBuilder mensagem = new StringBuilder();
                    JSONObject info = null;

                    String fimAtividade = atividade.getFim() != null ? "FIM: " + df.format(atividade.getFim()) : "";
                    String tipoAtividade = atividade.getTipoAtividade() != null ? "TIPO: " + atividade.getTipoAtividade().getDescricao() + "\n" : "";

                    mensagem.append("[PRIMUS - " + n.getDescricao() + "]");
                    mensagem.append("\n");
                    mensagem.append("ATIVIDADE: " + atividade.getDescricao());
                    mensagem.append("\n");
                    mensagem.append("STATUS: " + atividade.getStatus().getLabel());
                    mensagem.append("\n");
                    mensagem.append("RESPONSÁVEL: " + atividade.getResponsavel().getNome());
                    mensagem.append("\n");
                    mensagem.append(tipoAtividade);
                    mensagem.append("INÍCIO: " + df.format(atividade.getInicio()));
                    mensagem.append("\n");
                    mensagem.append(fimAtividade);

                    if (atividade.obterInfo() != null) {
                        info = new JSONObject(atividade.obterInfo());
                    } else {
                        info = new JSONObject();
                    }
                    info.put("notificacao_id", n.getId());
                    info.put("tipo", "notificacao");
                    info.put("status", atividade.getStatus().getLabel());
                    info.put("data", df.format(Calendar.getInstance().getTime()));
                    info.put("iniciada", df.format(Calendar.getInstance().getTime()));
                    atividade.adicionarInfo(info);
                    for (GrupoTelegram g : n.getGrupoTelegramList()) {
                        Telegram.enviarMensagem(mensagem.toString(), g.getNumero().intValue());
                    }
                    todasAsAtividades.colocar(atividade);
                }
            }
        }
    }

    public void atualizarAtividade(Atividade _atividade) {
        this.registrarLog(_atividade);
        todasAsAtividades.colocar(_atividade);
        notificar(_atividade);
    }

    private static boolean isAvisoExistente(String id) {
        URLReader urlReader = new URLReader();
        String s;
        JSONObject chave = new JSONObject();
        chave.put("chave", id);
        try {
            s = urlReader.read(urlComando + "/api/aviso/listarAvisosDoResponsavelPorIdentificador/" + URLEncoder.encode(chave.toString(), "UTF-8"), "UTF-8", usuario, senha);
            JSONObject aviso = new JSONObject(s);
            if (aviso.has("retorno") && aviso.getString("retorno").equals("OK")) {
                if (aviso.has("objeto") && aviso.getJSONArray("objeto").length() > 0) {
                    JSONObject objeto = aviso.getJSONArray("objeto").getJSONObject(0);
                    if (objeto.has("identificador")) {
                        if (objeto.getJSONObject("identificador").getString("chave").equals(id)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public void enviarAvisoComando(Task task) {

        boolean enviarAviso = true;

        JSONObject aviso = new JSONObject();

        JSONObject identificador = new JSONObject();

        if (task.getClassName().equals("Atividade")) {
            Atividade atividade = (Atividade) task;

            identificador.put("chave", atividade.getId().toString());
            aviso.put("identificador", identificador);
            aviso.put("descricao", atividade.getDescricao());

            if (atividade.getEndereco() == null || atividade.getEndereco().isEmpty()) {
                Message.send("Para enviar um Aviso para o Comando é necessário cadastrar um endereço!");
                enviarAviso = false;
            }

            aviso.put("endereco", atividade.getEndereco());

            if (atividade.getLatitude() == null || atividade.getLatitude() == 0) {
                Message.send("O campo latitude não pode ser vazio!");
                enviarAviso = false;
            }

            aviso.put("latitude", atividade.getLatitude());

            if (atividade.getLongitude() == null || atividade.getLongitude() == 0) {
                Message.send("O campo longitude não pode ser vazio!");
                enviarAviso = false;
            }

            aviso.put("longitude", atividade.getLongitude());

            aviso.put("id", atividade.getId().toString());
        }
        if (task.getClassName().equals("Demanda")) {
            Demanda demanda = (Demanda) task;

            identificador.put("chave", demanda.getId().toString());
            aviso.put("identificador", identificador);
            aviso.put("descricao", demanda.getDescricao());

            if (demanda.getEndereco() == null || demanda.getEndereco().isEmpty()) {
                Message.send("Para enviar um Aviso para o Comando é necessário cadastrar um endereço!");
                enviarAviso = false;
            }

            aviso.put("endereco", demanda.getEndereco());

            if (demanda.getLatitude() == null || demanda.getLatitude() == 0) {
                Message.send("O campo latitude não pode ser vazio!");
                enviarAviso = false;
            }

            aviso.put("latitude", demanda.getLatitude());

            if (demanda.getLongitude() == null || demanda.getLongitude() == 0) {
                Message.send("O campo longitude não pode ser vazio!");
                enviarAviso = false;
            }

            aviso.put("longitude", demanda.getLongitude());

            aviso.put("id", demanda.getId().toString());
        }

        if (isAvisoExistente(aviso.getString("id"))) {
            Message.send("Já existe um Aviso para este ítem!");
            return;
        }

        if (enviarAviso) {
            URLReader urlReader = new URLReader();
            try {
                String url = urlComando + "/api/v2/aviso/novoAviso/" + URLEncoder.encode(aviso.toString(), "UTF-8").replace("+", "%20");
                String retorno = urlReader.read(url, "UTF-8", usuario, senha);

                JSONObject resultado = new JSONObject(retorno);
                if (resultado.has("retorno") && !resultado.getString("retorno").toUpperCase().equals("OK")) {
                    Message.send("Erro ao enviar Aviso");

                } else {
                    Message.send("Aviso enviado com sucesso!");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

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

    public List<Regiao> getRegioes() {
        return regioes;
    }

    public void setRegioes(List<Regiao> regioes) {
        this.regioes = regioes;
    }

    public Orgao getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Orgao responsavel) {
        this.responsavel = responsavel;
    }

    public EnumCriticidade getCriticidade() {
        return criticidade;
    }

    public void setCriticidade(EnumCriticidade criticidade) {
        this.criticidade = criticidade;
    }

    public EnumStatusAtividade getStatus() {
        return status;
    }

    public void setStatus(EnumStatusAtividade status) {
        this.status = status;
    }

    public boolean isExibirAtividades() {
        return exibirAtividades;
    }

    public void setExibirAtividades(boolean exibirAtividades) {
        this.exibirAtividades = exibirAtividades;
    }

    public boolean isExibirDemandas() {
        return exibirDemandas;
    }

    public void setExibirDemandas(boolean exibirDemandas) {
        this.exibirDemandas = exibirDemandas;
    }

    public EnumStatusDemanda getStatusDemanda() {
        return statusDemanda;
    }

    public void setStatusDemanda(EnumStatusDemanda statusDemanda) {
        this.statusDemanda = statusDemanda;
    }

    public List<Label> getLabels() {
        return labels;
    }

    public void setLabels(List<Label> labels) {
        this.labels = labels;
    }

    public boolean isLabelVazio() {
        return this.labels.isEmpty();
    }

    public boolean isWorkspacesSelecionadoVazio() {
        return this.workspacesSelecionado.isEmpty();
    }

    public Task getTaskSelecionada() {
        return taskSelecionada;
    }

    public void setTaskSelecionada(Task taskSelecionada) {
        this.taskSelecionada = taskSelecionada;
    }

	/*métodos para o dashboard*/

    private void gerarDadosDashboad() {
        aguardando = atrasada = emAndamento = concluida = informacao = demandaAberta = demandaFechada = 0;
        for (Task t : tasks) {
            if (t instanceof Atividade) {
                Atividade a = (Atividade) t;
                if (a.getStatus().equals(EnumStatusAtividade.AGUARDANDO) && !a.isAtrasada()) {
                    aguardando++;
                }
                if (a.getStatus().equals(EnumStatusAtividade.AGUARDANDO) && a.isAtrasada()) {
                    atrasada++;
                }
                if (a.getStatus().equals(EnumStatusAtividade.INICIADA) && a.isAtrasada()) {
                    atrasada++;
                }
                if (a.getStatus().equals(EnumStatusAtividade.EM_ANDAMENTO)) {
                    emAndamento++;
                }

                            /*Iniciada e em andamento juntos*/
                if (a.getStatus().equals(EnumStatusAtividade.INICIADA)) {
                    emAndamento++;
                }
                if (a.getStatus().equals(EnumStatusAtividade.CONCLUIDA)) {
                    concluida++;
                }
            } else {
                Demanda d = (Demanda) t;
                if (d.getTipo().equals(EnumTipoDemanda.OCORRENCIA)) {
                    if (d.getStatus().equals(EnumStatusDemanda.ABERTA)) {
                        demandaAberta++;
                    }
                    if (d.getStatus().equals(EnumStatusDemanda.CONCLUIDA)) {
                        demandaFechada++;
                    }
                } else {
                    if (d.getTipo().equals(EnumTipoDemanda.INFORMACAO)) {
                        informacao++;
                    }
                }
            }//if
        }
    }

    public Integer getTotalDeAtividades() {
        return aguardando + emAndamento + atrasada + concluida + informacao + demandaAberta + demandaFechada;
    }

    public Integer getTotalAtividadeAguardando() {
        return aguardando;
    }

    public Integer getTotalAtividadeEmAndamento() {
        return emAndamento;
    }

    public Integer getTotalAtividadeAtrasada() {
        return atrasada;
    }

    public Integer getTotalAtividadeConcluida() {
        return concluida;
    }

    public Integer getTotalDemandaAberta() {
        return demandaAberta;
    }

    public Integer getTotalDemandaFechada() {
        return demandaFechada;
    }

    public Integer getTotalDemandaInformacao() {
        return informacao;
    }

//        public String buscaResponsavel(Date data, Regiao cluster, Orgao orgao) {
//            List<Escala> listaEscala = todasAsEscalas.obterPorDataClusterOrgao(data, cluster, orgao);
//            if (listaEscala.isEmpty()) {
//                return " ";
//            } else {
//                return listaEscala.get(0).getContato().getNome() + " " + listaEscala.get(0).getContato().getTelefonesTexto();
//            }//if
//        }

    public String buscaResolucao(Task task) {
        String resolucao = "";
        if ((task != null) && (task.getClassName().equals("Demanda"))) {
            resolucao = ((Demanda) task).getResolucao();
            if ((resolucao == null) || (resolucao.isEmpty())) {
                resolucao = "Ainda não foi dada uma resolução";
            }//if
        }//if
        return resolucao;
    }

    public boolean possuiEscala(Task task){
        if (task.getClassName().equals("Atividade")) {
            Atividade atividade = (Atividade) task;
            Regiao cluster = atividade.getRegiao();
            Orgao orgao = atividade.getResponsavel();
            if (todasAsEscalas.obterPorClusterOrgao(cluster, orgao).isEmpty()) {
                return false;
            }
        }
        if (task.getClassName().equals("Demanda")) {
            Demanda demanda = (Demanda) task;
            Regiao cluster = demanda.getRegiao();
            Orgao orgao = demanda.getOrigem();
            if (todasAsEscalas.obterPorClusterOrgao(cluster, orgao).isEmpty()) {
                return false;
            }
        }
        return true;
    }


    public void buscaResponsavel(Task task) {
        Date data;
        Regiao cluster;
        Orgao orgao;
        Contato contato = new Contato();

        Set<Regiao> regioes = new HashSet<Regiao>();
        List<Escala> todas = new ArrayList<Escala>();
        List<Escala> escalas = new ArrayList<Escala>();

        if (task.getClassName().equals("Atividade")) {
            data = ((Atividade) task).getInicio();
            cluster = ((Atividade) task).getRegiao();
            orgao = ((Atividade) task).getResponsavel();
            //listaEscala = todasAsEscalas.obterPorDataClusterOrgao(data, cluster, orgao);
            escalas.addAll(todasAsEscalas.obterPorClusterOrgao(cluster, orgao));
        } else {
            data = ((Demanda) task).getInicio();
            cluster = ((Demanda) task).getRegiao();
            orgao = ((Demanda) task).getOrigem();
            //listaEscala = todasAsEscalas.obterPorDataClusterOrgao(data, cluster, orgao);
            escalas.addAll(todasAsEscalas.obterPorClusterOrgao(cluster, orgao));
            Demanda demanda = todasAsDemandas.obterEnvolvidos((Demanda) task);
            for (Orgao envolvido : demanda.getEnvolvidos()) {
                //listaEscala = todasAsEscalas.obterPorDataClusterOrgao(data, cluster, orgao);
                escalas.addAll(todasAsEscalas.obterPorClusterOrgao(cluster, envolvido));
            }//for
        }//if

        for (Escala e : escalas) {
            if (e.getData() == null) {
                contato = e.getContato();
                regioes.addAll(e.getClusters());
            }
        }

        for (Escala e : escalas) {
            if (e.getData() != null && contato.equals(e.getContato()) && regioes.equals(e.getClusters())) {
                todas.add(e);
            }
        }

        escalas.removeAll(todas);

        listaEscala = new ArrayList<Escala>();
        listaEscala = escalas;

//            if (listaEscala.isEmpty()) {
//                return " ";
//            } else {
//                return listaEscala.get(0).getContato().getNome() + " " + listaEscala.get(0).getContato().getTelefonesTexto();
//            }//if
    }

    public List<Escala> getListaEscala() {
        return listaEscala;
    }

    public void setListaEscala(List<Escala> listaEscala) {
        this.listaEscala = listaEscala;
    }


    public String editarDemanda(Task task) {
        if ((autenticador.podeAdicionarEditar(EnumModulo.DEMANDA)) && (task.getClassName().equals("Demanda"))) {
            try {
                manterDemandaControlador.iniciar();
                return manterDemandaControlador.editar((Demanda) task, "monitoramento_evento");
            } catch (Exception ex) {
                Logger.getLogger(MonitoramentoControlador.class.getName()).log(Level.SEVERE, null, ex);
            }//try
        }//if
        if (autenticador.podeAdicionarEditar(EnumModulo.ATIVIDADE) && (task.getClassName().equals("Atividade"))) {
            try {
                return manterAtividadeControlador.editar((Atividade) task, "monitoramento_evento");
            } catch (Exception ex) {
                Logger.getLogger(MonitoramentoControlador.class.getName()).log(Level.SEVERE, null, ex);
            }//try
        }//if
        return "";
    }

    public boolean isPodeEditar(Task task) {
        if (task.getId() == null) {
            return false;
        }

        if (task.getClassName().equals("Atividade")) {
            if (autenticador.getUsuario().getWorkspaceSelecionado().getId() != ((Atividade) task).getWorkspace().getId()) {
                return false;
            }
        } else if (task.getClassName().equals("Demanda")) {
            if (autenticador.getUsuario().getWorkspaceSelecionado().getId() != ((Demanda) task).getWorkspace().getId()) {
                return false;
            }
        }
        if (task.getClassName().equals("Demanda")) {

        }
        if ((autenticador.podeAdicionarEditar(EnumModulo.DEMANDA)) &&
                (task.getClassName().equals("Demanda"))) {
            return true;
        }

        if ((autenticador.podeAdicionarEditar(EnumModulo.ATIVIDADE)) && (task.getClassName().equals("Atividade"))) {
            return true;
        }
        return false;
    }

    private void limitarDataMonitoramento() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        inicio = cal.getTime();

        cal = Calendar.getInstance();
        cal.add(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 00);
        cal.set(Calendar.SECOND, 00);
        fim = cal.getTime();
    }

    public void removerTask(Task task) {
        if (task.getClassName().equals("Atividade")) {
            Workspace workspace = autenticador.getUsuario().getWorkspaceSelecionado();
            Set<Atividade> lista = new HashSet<Atividade>(todasAsAtividades.obterTodas(workspace));
            lista.remove((Atividade) task);
            workspace.setAtividades(lista);
            todosOsWorkspaces.colocar(workspace);
        } else {
            todasAsDemandas.remover((Demanda) task);
        }//if
    }

    /**
     * @return the tipoAtividade
     */
    public TipoAtividade getTipoAtividade() {
        return tipoAtividade;
    }

    /**
     * @param tipoAtividade the tipoAtividade to set
     */
    public void setTipoAtividade(TipoAtividade tipoAtividade) {
        this.tipoAtividade = tipoAtividade;
    }

    public List<TipoAtividade> listarTiposDeAtividade() {
        //    Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
        List<TipoAtividade> lista = new ArrayList<TipoAtividade>();
        for (Workspace w : workspacesSelecionado) {
            lista.addAll(w.getTiposDeAtividade());
        }
        return lista;
    }


    public List<Label> obterLabelsOrdenados() {
//        Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
//        workspace = todosOsWorkspaces.obterLabels(workspace);

        List<Label> lista = new ArrayList<Label>();
        for (Workspace w : workspacesSelecionado) {
            lista.addAll(w.getLabels());
        }

        Collections.sort(lista);
        return lista;
    }

    public List<Regiao> obterRegioes() {
//        Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
//        workspace = todosOsWorkspaces.obterRegioes(workspace);
        List<Regiao> lista = new ArrayList<Regiao>();
        for (Workspace w : workspacesSelecionado) {
            lista.addAll(w.getRegioes());
        }

        return lista;
    }

    public String comentarDemanda(Task task) {
        try {
            manterDemandaControlador.iniciar();
            return manterDemandaControlador.comentar((Demanda) task, "monitoramento_evento");
        } catch (Exception ex) {
            Logger.getLogger(MonitoramentoControlador.class.getName()).log(Level.SEVERE, null, ex);
        }//try
        return null;
    }

    public String comentarAtividade(Task task) {
        try {
            manterAtividadeControlador.iniciar();
            return manterAtividadeControlador.comentar((Atividade) task, "monitoramento_evento");
        } catch (Exception ex) {
            Logger.getLogger(MonitoramentoControlador.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    public void exibirComentarios(Task task) {
        if (task.getClassName().equals("Atividade")) {
            comentarAtividade(task);
        } else {
            comentarDemanda(task);
        }

    }

    public boolean isHoje(Date data) {
        Calendar agora = Calendar.getInstance();
        DateFormat df = new SimpleDateFormat("dd/MM/yyyy");

        return df.format(data).equals(df.format(agora.getTime()));
    }

    public boolean isFiltroInteligente() {
        return filtroInteligente;
    }

    public void setFiltroInteligente(boolean filtroInteligente) {
        this.filtroInteligente = filtroInteligente;
    }

    public List<Workspace> getWorkspacesSelecionado() {
        return workspacesSelecionado;
    }

    public void setWorkspacesSelecionado(List<Workspace> workspacesSelecionado) {
        this.workspacesSelecionado = workspacesSelecionado;
    }

    private void registrarLog(Atividade _atividade) {
        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        JSONObject json = new JSONObject();
        json.put("ID", _atividade.getId());
        json.put("DESCRICAO", _atividade.getDescricao());
        json.put("INICIO", df.format(_atividade.getInicio()));
        json.put("FIM", _atividade.getFim() == null ? "" : df.format(_atividade.getFim()));
        json.put("TIPO_ATIVIDADE", _atividade.getTipoAtividade() == null ? "" : _atividade.getTipoAtividade().getDescricao());
        json.put("STATUS", _atividade.getStatus().getLabel());
        json.put("WORKSPACE", _atividade.getWorkspace().getTitulo());
        Log log = new Log(Calendar.getInstance().getTime(),
                Long.valueOf(autenticador.getUsuario().getId()),
                autenticador.getUsuario().getNome(),
                EnumLogOperacao.ALTERACAO_STATUS,
                "Monitoramento",
                json.toString(), "Atividade", _atividade.getId());

        todosOsLogs.colocar(log);
    }

    private List<Long> getWorkspacesDoUsuario() {
        List<Long> workspaces = new ArrayList<Long>();
        JSONObject preferencias = autenticador.getUsuario().obterPreferencias();
        if (preferencias.has("workspaces")) {
            JSONArray ws = preferencias.getJSONArray("workspaces");
            for (int x = 0; x < ws.length(); x++) {
                workspaces.add(ws.getLong(x));
            }
        }
        return workspaces;
    }

    private void gravarPreferenciasDoUsuario(Usuario usuario) {
        boolean gravar = false;
        List<Long> ids = getWorkspacesDoUsuario();
        JSONArray workspaceIds = new JSONArray();

        for (Workspace w : this.workspacesSelecionado) {
            if (!ids.contains(w.getId())) {
                gravar = true;
            }
            workspaceIds.put(w.getId());
        }
        if (!gravar && ids.size() != this.workspacesSelecionado.size()) {
            gravar = true;
        }

        if (gravar) {
            usuario = todosOsUsuarios.obterPorId(usuario.getId());
            JSONObject preferencias = usuario.obterPreferencias();
            preferencias.put("workspaces", workspaceIds);

            usuario.setPreferencias(preferencias.toString());
            todosOsUsuarios.colocar(usuario);
            autenticador.getUsuario().setPreferencias(preferencias.toString());

        }
    }

    public EnumModulo getModulo() {
        return modulo;
    }

	public boolean isVisaoSimplificada() {
		return visaoSimplificada;
	}

	public void setVisaoSimplificada(boolean visaoSimplificada) {
		this.visaoSimplificada = visaoSimplificada;
	}
	
	public String styleEmVisaoSimplificada(){
		if(this.visaoSimplificada){
			return "font-size:2em";
		}
		return "";
	}

}