package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.*;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;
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
import java.util.concurrent.Callable;

@Named("manterAtividadeControlador")
@SessionScoped
public class ManterAtividadeControlador implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    TodasAsAtividades todasAsAtividades;

    @Inject
    TodosOsTiposDeAtividades todosOsTiposDeAtividade;

    @Inject
    TodosOsOrgaos todosOsOrgaos;

    @Inject
    TodasAsInstalacoes todasAsInstalacoes;

    @Inject
    TodosOsComentarios todosOsComentarios;

    @Inject
    TodasAsRegioes todasAsRegioes;

    @Inject
    TodosOsLogs todosOsLogs;

    @Inject
    TodasAsProgramacoes todasAsProgramacoes;

    private final EnumModulo modulo = EnumModulo.ATIVIDADE;

    private Programacao programacaoSelecionada;

    @Inject
    Usuario usuario;

    @Inject
    Autenticador autenticador;

    private Atividade atividade;

    private List<Atividade> atividades = new ArrayList<Atividade>();

    private Date dataAbsoluta;

    private String origem;

    private Comentario comentario;

    private boolean novoComentario;

    List<Orgao> orgaos;
    List<Instalacao> instalacoes;

    private List<Label> labelsNovos = new ArrayList<Label>();

    private List<Label> labelsSelecionados = new ArrayList<Label>();

    private Date inicio;

    private Date fim;

    private Orgao orgao;

    private Set<Arquivo> arquivos = new HashSet<Arquivo>();
    private List<Arquivo> arquivosApagados = new ArrayList<Arquivo>();
    private List<Arquivo> arquivosDoWorkspace = new ArrayList<Arquivo>();
    private List<Arquivo> arquivosSelecionadosDoWorkspace = new ArrayList<Arquivo>();

    private Callable<String> callback;

    private Date dataReferenciaDaProgramacao;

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

    public List<Orgao> obterOrgaos() {
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());
        return orgaos;
    }

    public void buscarAtividades() {
        atividades = new ArrayList<Atividade>();
        if (autenticador.getUsuario().getWorkspaceSelecionado() != null && autenticador.getUsuario().getWorkspaceSelecionado().getId() != null) {
            atividades.addAll(todasAsAtividades.obterTodas(inicio, fim, orgao, autenticador.getUsuario().getWorkspaceSelecionado(), null, null, null, null, null));
        } else {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Nenhum Workspace selecionado!", "Selecione um Workspace para visualizar as Atividades");
            FacesContext.getCurrentInstance().addMessage(null, m);
        }
    }

    public List<Instalacao> obterInstalacoes() {
        instalacoes = new ArrayList<Instalacao>();
        instalacoes.addAll(todasAsInstalacoes.obterTodas());
        return instalacoes;
    }

    public List<Atividade> obterLista() {
        return atividades;
    }

    public String editar(Atividade _atividade) {
        return this.editar(_atividade, "atividade");
    }

    public void selecionar(Atividade _atividade) {
        this.atividade = todasAsAtividades.obterPorId(_atividade.getId());
    }

    public String copiar(Atividade _atividade) {
        try {
            this.origem = "atividade";
            Atividade atividadeAux = todasAsAtividades.obterPorId(_atividade.getId());
            // Modificando atividade clonada
            atividade = (Atividade) atividadeAux.clone();
            atividade.setId(null);
            atividade.setStatus(EnumStatusAtividade.AGUARDANDO);

            Workspace workspace = todosOsWorkspaces.obterPorId(_atividade.getWorkspace().getId());
            atividade.setWorkspace(workspace);

            return "atividade_edit";
        } catch (CloneNotSupportedException e) {
            Message.send(FacesMessage.SEVERITY_WARN, "Não foi possível duplicar a atividade", e.getMessage());
        }
        return "";
    }

    public String editar(Atividade _atividade, String origem) {
        this.origem = origem;
        Workspace workspace = todosOsWorkspaces.obterPorId(_atividade.getWorkspace().getId());
        atividade = todasAsAtividades.obterPorId(_atividade.getId());
        atividade.setWorkspace(workspace);

        arquivos = new HashSet<Arquivo>();
        arquivos.addAll(atividade.getArquivos());
        arquivos.addAll(atividade.getLinks());
        arquivosSelecionadosDoWorkspace = new ArrayList<Arquivo>();
        arquivosSelecionadosDoWorkspace.addAll(arquivos);

        return "atividade_edit";
    }

    public String salvar() {
        EnumLogOperacao operacao = atividade.getId() == null ? EnumLogOperacao.INCLUSAO : EnumLogOperacao.ALTERACAO;
        if (atividade.getStatus() == null) {
            Message.send("Informe o status");
            return "";
        }//if

        if (todasAsAtividades.colocar(atividade)) {
            Message.send("Atividade salva com sucesso!");
            registrarLog(atividade, operacao);
            gravarArquivos();
        } else {
            Message.send("Erro ao salvar com atividade, tente novamente!");
            return "";
        }


        buscarAtividades();

        return origem;
    }

    public void salvarLabels() {
        atividade.getLabels().addAll(getLabelsSelecionados());
    }

    public String remover(Atividade _atividade) {
        try {
            // TODO pesquisar uma forma melhor de excluir.
            //Workspace workspace = todosOsWorkspaces.obterPorIdComAtividades(_atividade.getWorkspace().getId());
            //workspace.getAtividades().remove(_atividade);
            //todasAsAtividades.remover(_atividade);
            //todosOsWorkspaces.colocar(workspace);
            todasAsAtividades.removerPorHql(_atividade);
            registrarLog(_atividade, EnumLogOperacao.EXCLUSAO);
            Message.send(FacesMessage.SEVERITY_INFO,
                    "Registro excluído!", "Excluída com sucesso");

        } catch (Exception e) {
            Message.send(FacesMessage.SEVERITY_ERROR, "Falha na exclusão", "Não foi possível excluir");
        }

        buscarAtividades();

        return "atividade";
    }

    public List<Orgao> completeEnvolvidos(String busca) {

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
        Workspace w = atividade.getWorkspace() != null?atividade.getWorkspace():autenticador.getUsuario().getWorkspaceSelecionado();
        
        for (Label l : w.getLabels()) {
            if (l.getDescricao().toUpperCase().contains(busca.toUpperCase())) {
                filtro.add(l);
            }
        }
        return filtro;
    }

    public List<Label> listaLabelsNovos() {
        setLabelsSelecionados(new ArrayList<Label>());
        labelsNovos = new ArrayList<Label>();
        for (Label l : autenticador.getUsuario().getWorkspaceSelecionado().getLabels()) {
            if ((!atividade.getLabels().contains(l)) && (!getLabelsNovos().contains(l))) {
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

    public String iniciar() {
        buscarAtividades();
        atividade = new Atividade();
        limparNovosLabels();
        setLabelsSelecionados(new ArrayList<Label>());
        return "atividade";
    }

    public String novo(Workspace workspace) {
        return this.novo(workspace, "atividade");
    }

    public String novo(Workspace workspace, String origem) {
        this.origem = origem;
        workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());

        if (workspace == null) {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Nenhum Workspace selecionado!", "Selecione um Workspace visualizar atividades");
            FacesContext.getCurrentInstance().addMessage(null, m);
            return "";
        }

        atividade = new Atividade();
        atividade.setWorkspace(workspace);
        atividade.setResponsavel(autenticador.getUsuario().getOrgao());
        dataAbsoluta = null;
        arquivos = new HashSet<Arquivo>();
        arquivosSelecionadosDoWorkspace = new ArrayList<Arquivo>();
        return "atividade_novo";
    }


    /* Métodos Via programação */
    public String novaAtividadeProgramacao(String origem, Atividade _atividade, Callable<String> func) {
        this.callback = func;
        this.origem = origem;
        this.atividade = _atividade;
        atividade.setWorkspace(null);
        atividade.setResponsavel(autenticador.getUsuario().getOrgao());
        dataAbsoluta = null;
        return "atividade_novo";
    }

    public String editarAtividadeProgramacao(String origem, Atividade _atividade, Callable<String> func) {
        this.callback = func;
        this.origem = origem;
        this.atividade = _atividade;
        dataAbsoluta = null;
        return "atividade_edit";
    }

    public String salvarViaProgramacao()  {
    	try {
    		String retorno = this.callback.call();
			this.atividade = null;
			return retorno;
		} catch (Exception e) {
			e.printStackTrace();
			return this.origem;
		}
    }

    /* fim de métodos via programação*/

    public Atividade getAtividade() {
        return atividade;
    }

    public void setAtividade(Atividade atividade) {
        this.atividade = atividade;
    }

    public Date getDataAbsoluta() {
        return this.dataAbsoluta;
    }

    public void setDataAbsoluta(Date dataAbsoluta) {
        this.dataAbsoluta = dataAbsoluta;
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

    public String getOrigem() {
        return origem;
    }

    public String voltar() {
        buscarAtividades();
        return this.origem;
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

    public void novoArquivo(FileUploadEvent event) {
        Arquivo arquivo = new Arquivo();
        arquivo.setFile(event.getFile());
        arquivo.setLabel(event.getFile().getFileName());
        arquivo.setAtividade(atividade);
        arquivo.setLocal("/uploads/" + String.valueOf(Calendar.getInstance().getTime().getTime())
                + event.getFile().getFileName());
        atividade.getArquivos().add(arquivo);
        arquivos.add(arquivo);
    }

    /*Manipulação de arquivos para upload*/
    public void removerArquivo(Arquivo arquivo) {
        arquivosApagados.add(arquivo);
        if (atividade.getLinks().contains(arquivo)) {
            atividade.getLinks().remove(arquivo);
        }
        if (atividade.getArquivos().contains(arquivo)) {
            atividade.getArquivos().remove(arquivo);
        }
        arquivos.remove(arquivo);
        arquivosSelecionadosDoWorkspace.remove(arquivo);
    }

    private void obterArquivosDoWorkspace() {
        Workspace workspace = todosOsWorkspaces.obterPorId(autenticador.getUsuario().getWorkspaceSelecionado().getId());
        arquivosDoWorkspace = new ArrayList<Arquivo>();
        arquivosDoWorkspace.addAll(workspace.getArquivos());
    }

    public void adicionarArquivosDoWorkspace() {
        arquivos.clear();
        arquivos.addAll(arquivosSelecionadosDoWorkspace);
        arquivos.addAll(atividade.getArquivos());
        for (Arquivo arquivo : arquivosSelecionadosDoWorkspace) {
            atividade.getLinks().add(arquivo);
            arquivos.add(arquivo);
        }
    }

    public boolean isWorkspace(Arquivo arquivo) {
        return atividade.getLinks().contains(arquivo);
    }

    public List<Arquivo> getArquivosOrdenados() {
        List<Arquivo> arquivos = new ArrayList<Arquivo>(this.arquivos);
        Collections.sort(arquivos, new Comparator<Arquivo>() {
            @Override
            public int compare(Arquivo a1, Arquivo a2) {
                int resultado = 0;
                try {
                    return a1.getLabel().toUpperCase().compareTo(a2.getLabel().toUpperCase());
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
                return resultado;
            }
        });
        return arquivos;
    }

    private void gravarArquivos() {

        File file;
        for (Arquivo a : atividade.getArquivos()) {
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

    /* Métodos para comentários */
    public String comentar(Atividade _atividade) {
        return this.comentar(_atividade, "atividade");
    }

    public String comentar(Atividade _atividade, String origem) {
        this.origem = origem;
        atividade = todasAsAtividades.obterPorId(_atividade.getId());
        novoComentario();
        return "atividade_comentario";
    }

    public void salvarComentario() {
        if (novoComentario) {
            atividade = todasAsAtividades.obterPorId(atividade.getId());
            comentario.setData(Calendar.getInstance().getTime());
            comentario.setUsuario(autenticador.getUsuario());
            this.atividade.getComentarios().add(comentario);
            todasAsAtividades.colocar(atividade);
            registrarLogComentario(comentario, atividade, EnumLogOperacao.INCLUSAO);
        } else {
            todosOsComentarios.colocar(comentario);
            registrarLogComentario(comentario, atividade, EnumLogOperacao.ALTERACAO);
        }
        atividade = todasAsAtividades.obterPorId(atividade.getId());
        novoComentario();
    }

    public void removerComentario(Comentario comentario) {
        atividade.getComentarios().remove(comentario);
        todasAsAtividades.colocar(atividade);
        atividade = todasAsAtividades.obterPorId(atividade.getId());
        registrarLogComentario(comentario, atividade, EnumLogOperacao.EXCLUSAO);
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

    private void registrarLog(Atividade _atividade, EnumLogOperacao operacao) {
        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        JSONObject json = new JSONObject();
        json.put("ID", _atividade.getId());
        json.put("DESCRICAO", _atividade.getDescricao());
        json.put("INICIO", df.format(_atividade.getInicio()));
        json.put("FIM", _atividade.getFim() == null ? "" : df.format(_atividade.getFim()));
        json.put("TIPO_ATIVIDADE", _atividade.getTipoAtividade() == null ? "" : _atividade.getTipoAtividade().getDescricao());
        json.put("REGIAO", _atividade.getRegiao() == null ? "" : _atividade.getRegiao().getDescricao());
        json.put("WORKSPACE", _atividade.getWorkspace().getTitulo());

        Log log = new Log(Calendar.getInstance().getTime(),
                Long.valueOf(autenticador.getUsuario().getId()),
                autenticador.getUsuario().getNome(),
                operacao,
                "Atividade",
                json.toString(), "Atividade", _atividade.getId());

        todosOsLogs.colocar(log);
    }

    private void registrarLogComentario(Comentario comentario, Atividade _atividade, EnumLogOperacao operacao) {
        DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        JSONObject json = new JSONObject();
        json.put("ID", _atividade.getId());
        json.put("ATIVIDADE", _atividade.getDescricao());
        json.put("COMENTARIO", comentario.getTexto());
        json.put("DT_COMENTARIO", df.format(comentario.getData()));
        json.put("WORKSPACE", _atividade.getWorkspace().getTitulo());

        Log log = new Log(Calendar.getInstance().getTime(),
                Long.valueOf(autenticador.getUsuario().getId()),
                autenticador.getUsuario().getNome(),
                operacao,
                "Atividade",
                json.toString(), "Atividade", _atividade.getId());

        todosOsLogs.colocar(log);
    }

	/* Atividades sob demanda via programação */

    public List<Programacao> obterProgramacoesSobDemanda() {
        return todasAsProgramacoes.obterTodasSobDemanda(autenticador.getUsuario().getWorkspaceSelecionado());
    }

    public Programacao getProgramacaoSelecionada() {
        return programacaoSelecionada;
    }

    public void setProgramacaoSelecionada(Programacao programacaoSelecionada) {
        this.programacaoSelecionada = programacaoSelecionada;
    }

    public Date getDataReferenciaDaProgramacao() {
        return dataReferenciaDaProgramacao;
    }

    public void setDataReferenciaDaProgramacao(Date dataReferenciaDaProgramacao) {
        this.dataReferenciaDaProgramacao = dataReferenciaDaProgramacao;
    }

    public void inicializarProgramacao() {
        this.dataReferenciaDaProgramacao = Calendar.getInstance().getTime();
        this.programacaoSelecionada = null;
    }

    public void atualizarDataAtividade() {
        if (this.programacaoSelecionada == null || this.dataReferenciaDaProgramacao == null) {
            return;
        }
        this.programacaoSelecionada = todasAsProgramacoes.obterPorId(this.programacaoSelecionada.getId());
        Calendar dataRef = Calendar.getInstance();
        Calendar dataAdicional = Calendar.getInstance();
        for (Atividade a : programacaoSelecionada.getAtividades()) {
            dataRef.setTime(dataReferenciaDaProgramacao);
            dataAdicional.setTime(a.getInicio());
            dataRef.add(Calendar.HOUR_OF_DAY, dataAdicional.get(Calendar.HOUR_OF_DAY));
            dataRef.add(Calendar.MINUTE, dataAdicional.get(Calendar.MINUTE));
            a.setInicio(dataRef.getTime());
			
			/* Data fim*/
            if (a.getFim() != null) {
                dataRef.setTime(dataReferenciaDaProgramacao);
                dataAdicional.setTime(a.getFim());
                dataRef.add(Calendar.HOUR_OF_DAY, dataAdicional.get(Calendar.HOUR_OF_DAY));
                dataRef.add(Calendar.MINUTE, dataAdicional.get(Calendar.MINUTE));
                a.setFim(dataRef.getTime());
            }
        }
    }

    public String adicionarAtividadesDaProgramacao() {
        atualizarDataAtividade();
        for (Atividade a : programacaoSelecionada.getAtividades()) {
            try {
                Atividade atividade = (Atividade) a.clone();
                atividade.setAtividadeOrigem(a.getId());
                atividade.setId(null);
                atividade.setWorkspace(autenticador.getUsuario().getWorkspaceSelecionado());


                this.atividade = atividade;
                salvar();
            } catch (Exception e) {
                this.atividade = null;
                return "";
            }
        }
        this.atividade = null;
        return "atividade";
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

    public EnumModulo getModulo() {
        return modulo;
    }
}
