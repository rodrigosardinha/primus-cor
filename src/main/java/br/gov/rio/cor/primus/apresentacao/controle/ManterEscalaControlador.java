package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.*;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;
import org.primefaces.event.DragDropEvent;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.*;

@Named("manterEscalaControlador")
@SessionScoped
public class ManterEscalaControlador implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    TodosOsContatos todosOsContatos;

//	@Inject
//	TodosOsTiposContato todosOsTiposContato;

    @Inject
    TodosOsOrgaos todosOsOrgaos;

    @Inject
    TodasAsRegioes todasAsRegioes;

    @Inject
    TodasAsEscalas todasAsEscalas;

    @Inject
    TodosOsLocais todosOsLocais;

    @Inject
    Autenticador autenticador;

//	private Escala escala;

    private Date data;

    private Orgao orgao;

    private Contato contato;
    private Contato contatoBuscado;
    private Local local;

    private Boolean padrao = false;

    private final EnumModulo modulo = EnumModulo.ESCALA;

    private Set<Escala> escalas, escalasDeletadas = new HashSet<Escala>();
    private List<Orgao> orgaos = new ArrayList<Orgao>();
    private List<Contato> contatos = new ArrayList<Contato>();
    private List<Regiao> clusters = new ArrayList<Regiao>();
    private List<Local> locais = new ArrayList<Local>();
    private List<Local> locaisEmTela = new ArrayList<Local>();

    public String initConversation() {
        iniciar();
        return "escala_por_data";
    }

    public List<Local> obterLocaisEmTela() {
        return locaisEmTela;
    }

    public List<Local> obterLocais() {
        return locais;
    }

    public List<Orgao> obterOrgaos() {
        return orgaos;
    }

    public List<Contato> obterContatos() {
        return contatos;
    }

    public List<Escala> obterEscalaCluster(Regiao cluster) {
        List<Escala> escalaCluster = new ArrayList<Escala>();
        for (Escala e : escalas) {
            if (e.getClusters().contains(cluster)) {
                escalaCluster.add(e);
            }
        }
        return escalaCluster;
    }

    public List<Escala> obterEscalaLocal(Local _local) {
        List<Escala> escalaLocal = new ArrayList<Escala>();
        for (Escala e : escalas) {
            if (e.getLocal() != null && e.getLocal().equals(_local)) {
                escalaLocal.add(e);
            }
        }
        return escalaLocal;
    }

    public void onDropContato(DragDropEvent ddEvent) {
        contato = (Contato) ddEvent.getData();
    }

    public List<Regiao> obterClusters() {
        return clusters;
    }

    public String pegaIdCluster(Regiao cluster) {
        return String.valueOf(cluster.getId());
    }

    public void remover(Escala escala, Regiao cluster) {

        if (escalas.contains(escala)) {
            escala.getClusters().remove(cluster);
            configuraRemocao(escala);
        }
    }

    public void removerDoLocal(Escala escala) {
        escala.setLocal(null);
        configuraRemocao(escala);

    }

    private void configuraRemocao(Escala escala) {
        if (escala.getClusters().isEmpty() && escala.getLocal() == null) {
            if (escala.getId() != null) {
                escalasDeletadas.add(escala);
            }
            escalas.remove(escala);
        }
    }

    public void carregar() {
        escalas = new HashSet<Escala>();
        escalasDeletadas = new HashSet<Escala>();
        escalas.addAll(todasAsEscalas.obterPorData(data));
        atualizarLocaisEmTela();
    }

    public void carregarEscalaPadrao() {
        if (padrao){
            escalas = new HashSet<Escala>();
            escalasDeletadas = new HashSet<Escala>();
            escalas.addAll(todasAsEscalas.obterEscalaPadrao(autenticador.getUsuario().getWorkspaceSelecionado()));
            atualizarLocaisEmTela();
        }else {
            escalas = new HashSet<Escala>();
            escalasDeletadas = new HashSet<Escala>();
            atualizarLocaisEmTela();
            carregar();
        }

    }

    private void atualizarLocaisEmTela() {
        locaisEmTela = new ArrayList<Local>();
        for (Escala e : escalas) {
            if (e.getLocal() != null && !locaisEmTela.contains(e.getLocal())) {
                locaisEmTela.add(e.getLocal());
            }
        }
    }

    public List<Contato> completeText(String query) {

        return ordenar(todosOsContatos.obterTodosSimilares(query, orgao));
    }

    public void listarEncontrados() {
        if (this.getContatoBuscado() != null) {
            if (this.getContatoBuscado().getId() != null) {
                contatos.clear();
                contatos.add(getContatoBuscado());
                ordenar(contatos);
            }//if
        }//if
    }

    public void limpar() {
        contatoBuscado = new Contato();
        atualizarListaContato();
    }

    private List<Contato> ordenar(List<Contato> contatos) {
        Collections.sort(contatos, new Comparator<Contato>() {
            @Override
            public int compare(Contato c1, Contato c2) {
                int valor1 = c1.getNome().toUpperCase().trim().compareTo(c2.getNome().toUpperCase().trim());
                if (valor1 == 0) {
                    int valor2 = c1.getOrgao().getSigla().toUpperCase().trim().compareTo(c2.getOrgao().getSigla().toUpperCase().trim());
                    if (valor2 == 0) {
                        return c1.getOrgao().getNome().toUpperCase().trim().compareTo(c2.getOrgao().getNome().toUpperCase().trim());
                    } else {
                        return valor2;
                    }
                }
                return valor1;
            }
        });

        return contatos;
    }

    public void salvar() {
        try {
            for (Escala e : escalasDeletadas) {
                todasAsEscalas.remover(e);
            }
            for (Escala e : escalas) {
                if (!padrao) {
                    e.setData(data);
                }
                if (todasAsEscalas.colocar(e)) {
                    Message.send("Salvo com sucesso!");
                } else {
                    Message.send(FacesMessage.SEVERITY_ERROR, "Erro ao salvar!", null);
                }
            }
        } catch (Exception e) {
            Message.send(FacesMessage.SEVERITY_FATAL, "Erro ao salvar!", null);
        }
    }

    public void atualizarListaContato() {
        carregar();
        carregarEscalaPadrao();
        contatos = new ArrayList<Contato>();
        contatos.addAll(todosOsContatos.obterTodos(orgao));
    }

    public void atualizarListaClusters() {
        clusters = new ArrayList<Regiao>();
        clusters.addAll(todasAsRegioes.obterTodasDoWorkspace(autenticador.getUsuario().getWorkspaceSelecionado()));
    }

    private void atualizarListaOrgaos() {
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());
    }

    public void iniciar() {
        atualizarListaOrgaos();
        atualizarListaClusters();
        padrao = false;
        escalas = new HashSet<Escala>();
        locais = new ArrayList<Local>();
        locais.addAll(todosOsLocais.obterTodos());
    }

    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
    }

    public Orgao getOrgao() {
        return orgao;
    }

    public void setOrgao(Orgao orgao) {
        this.orgao = orgao;
    }

    public Contato getContato() {
        return contato;
    }

    public void setContato(Contato contato) {
        this.contato = contato;
    }

    public List<Contato> getContatos() {
        return contatos;
    }

    public void setContatos(List<Contato> contatos) {
        this.contatos = contatos;
    }

    public void atualizaCluster() {
        if (contato == null) {
            return;
        }
        FacesContext context = FacesContext.getCurrentInstance();
        Map<String, String> param = context.getExternalContext().getRequestParameterMap();
        Long clusterId = Long.parseLong(param.get("clusterId"));
        Regiao c = todasAsRegioes.obterPorId(clusterId);
        Escala e = localizaContato(contato);
        if (e == null) {
            e = new Escala();
            e.setContato(contato);
            escalas.add(e);
        }
        if (!e.getClusters().contains(c)) {
            e.getClusters().add(c);
        }
    }

    public void atualizaLocal() {
        if (contato == null) {
            return;
        }
        FacesContext context = FacesContext.getCurrentInstance();
        Map<String, String> param = context.getExternalContext().getRequestParameterMap();
        Long localId = Long.parseLong(param.get("localId"));
        Local _local = todosOsLocais.obterPorId(localId);
        Escala e = localizaContato(contato);
        if (e == null) {
            e = new Escala();
            e.setContato(contato);
            escalas.add(e);
        }
        e.setLocal(_local);
    }

    private Escala localizaContato(Contato _contato) {
        for (Escala e : escalas) {
            if (e.getContato().equals(_contato)) {
                return e;
            }
        }
        return null;
    }

    public Local getLocal() {
        return local;
    }

    public void setLocal(Local local) {
        this.local = local;
    }

    public void adicionarLocalEmTela() {
        if (!locaisEmTela.contains(this.local)) {
            locaisEmTela.add(this.local);
        }
    }

    public Boolean getPadrao() {
        return padrao;
    }

    public void setPadrao(Boolean padrao) {
        this.padrao = padrao;
    }

    public Contato getContatoBuscado() {
        return contatoBuscado;
    }

    public void setContatoBuscado(Contato contatoBuscado) {
        this.contatoBuscado = contatoBuscado;
    }

    public EnumModulo getModulo() {
        return modulo;
    }
}
