package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.Contato;
import br.gov.rio.cor.primus.dominio.Orgao;
import br.gov.rio.cor.primus.dominio.TipoContato;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsContatos;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsOrgaos;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsTiposContato;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Named("manterContatoControlador")
@SessionScoped
public class ManterContatoControlador implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    TodosOsContatos todosOsContatos;

    @Inject
    TodosOsTiposContato todosOsTiposContato;

    @Inject
    TodosOsOrgaos todosOsOrgaos;

    private Contato contato;

    private Contato contatoBuscado;

    private String telefone;

    private Orgao orgao;

    private final EnumModulo modulo = EnumModulo.CONTATOS;

    private List<Contato> contatos = new ArrayList<Contato>();
    private List<TipoContato> tiposContato = new ArrayList<TipoContato>();
    private List<Orgao> orgaos = new ArrayList<Orgao>();

  /*  @PostConstruct
    public void inicializar() {
        contatoBuscado = new Contato();
        contatos = new ArrayList<Contato>(todosOsContatos.obterTodos(orgao));
    }*/

    @PostConstruct
    public String iniciar() {
        atualizarListaContatos();
        atualizarListaOrgaos();
        contato = new Contato();
        contatoBuscado = new Contato();
        ordenar(contatos = new ArrayList<Contato>(todosOsContatos.obterTodos(orgao)));
        telefone = "";
        return "contato";
    }

    public void limpar() {
        contato = new Contato();
        contatoBuscado = new Contato();
        orgao = null;
        ordenar(contatos = new ArrayList<Contato>(todosOsContatos.obterTodos()));
        telefone = "";
    }

    public List<TipoContato> obterTiposContato() {
        tiposContato = new ArrayList<TipoContato>();
        tiposContato.addAll(todosOsTiposContato.obterTodos());
        return tiposContato;
    }

    public String editar(Contato _contato) {
        contato = _contato;
        return "contato_edit";
    }

    public List<Contato> obterLista() {
        return ordenar(contatos);
    }

    public List<Orgao> obterOrgaos() {
        return orgaos;
    }

    public String salvar() {
        if (todosOsContatos.colocar(contato)) {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Salvo com sucesso", "");
            FacesContext.getCurrentInstance().addMessage(null, m);
            // TODO retornar mensagem de sucesso
        } else {
            System.out.println("erro");
            // TODO retornar mensagem de erro
            return "";
        }
        atualizarListaContatos();
        telefone = "";
        contatoBuscado = new Contato();
        return "contato";
    }

    public String remover(Contato _contato) {
        try {
            todosOsContatos.remover(_contato);
            atualizarListaContatos();
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Registro excluído!", "Excluída com sucesso");
            FacesContext.getCurrentInstance().addMessage(null, m);

        } catch (Exception e) {
            FacesMessage m = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Falha na exclusão", "Não foi possível excluir");
            FacesContext.getCurrentInstance().addMessage(null, m);
        }
        telefone = "";
        contatoBuscado = new Contato();
        return "contato";
    }

    private void atualizarListaContatos() {
        contatos = new ArrayList<Contato>();
        contatos.addAll(todosOsContatos.obterTodos(orgao));
        ordenar(contatos);
    }

    private void atualizarListaOrgaos() {
        orgaos = new ArrayList<Orgao>();
        orgaos.addAll(todosOsOrgaos.obterTodos());
    }

    public void adicionarTelefone() {
        if (telefone != null && !telefone.isEmpty()) {
            contato.getTelefones().add(telefone);
        }
    }

    public void removerTelefone(String telefone) {
        if (telefone != null && !telefone.isEmpty()) {
            contato.getTelefones().remove(telefone);
        }
    }

    public String novo() {
        contato = new Contato();
        return "contato_edit";
    }

    public Contato getContato() {
        return contato;
    }

    public void setContato(Contato contato) {
        this.contato = contato;
    }

    public Orgao getOrgao() {
        return orgao;
    }

    public void setOrgao(Orgao orgao) {
        this.orgao = orgao;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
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


    /**
     * @return the contatoBuscado
     */
    public Contato getContatoBuscado() {
        return contatoBuscado;
    }

    /**
     * @param contatoBuscado the contatoBuscado to set
     */
    public void setContatoBuscado(Contato contatoBuscado) {
        this.contatoBuscado = contatoBuscado;
    }

    public EnumModulo getModulo() {
        return modulo;
    }
}
