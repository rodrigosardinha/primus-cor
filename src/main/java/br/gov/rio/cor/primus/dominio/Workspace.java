package br.gov.rio.cor.primus.dominio;

import br.gov.rio.cor.primus.dominio.controledeacesso.Acesso;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Workspace implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String titulo;
    
    @OneToMany(fetch= FetchType.LAZY, mappedBy = "workspace", cascade= CascadeType.ALL, orphanRemoval=true)
    private Set<Atividade> atividades = new HashSet<Atividade>();
    
    @OneToMany(fetch= FetchType.LAZY, mappedBy = "workspace", cascade= CascadeType.ALL, orphanRemoval=true)
    private Set<Label> labels = new HashSet<Label>();
    
    @OneToMany(fetch= FetchType.LAZY, mappedBy = "workspace", cascade= CascadeType.ALL, orphanRemoval=true)
    private Set<TipoAtividade> tiposDeAtividade = new HashSet<TipoAtividade>();
    
    @OneToMany(fetch= FetchType.LAZY, mappedBy = "workspace", cascade= CascadeType.ALL, orphanRemoval=true)
    private Set<Regiao> regioes = new HashSet<Regiao>();
    
    @OneToMany(fetch= FetchType.LAZY, mappedBy = "workspace", cascade= CascadeType.ALL, orphanRemoval=true)
    private Set<Demanda> demandas = new HashSet<Demanda>();
    
    @OneToMany(fetch= FetchType.LAZY, orphanRemoval=true, cascade=CascadeType.ALL)
    @JoinColumn(name = "workspace_id")
    private Set<Arquivo> arquivos = new HashSet<Arquivo>();

    @OneToMany(fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
    @JoinColumn(name = "workspace_id")
    private Set<Orgao> orgaos = new HashSet<Orgao>();
    
    @OneToMany(fetch = FetchType.EAGER, orphanRemoval = true, cascade = CascadeType.ALL)
    @JoinColumn(name = "workspace_id")
    private Set<Acesso> acessos = new HashSet<Acesso>();
    
    private Boolean ativo;
    
    public Workspace() {
        ativo = true;
    }
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public List<TipoAtividade> getTiposDeAtividadesAsList() {
        List<TipoAtividade> lista = new ArrayList<TipoAtividade>(this.getTiposDeAtividade());
        return lista;
    }
    
    public List<Atividade> getAtividadesAsList() {
        List<Atividade> lista = new ArrayList<Atividade>(this.getAtividades());
//        Collections.sort(lista);
        return lista;
    }
    
    
    @Override
    public int hashCode() {
        int hash = 3;
        hash = 23 * hash + (this.id != null ? this.id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Workspace other = (Workspace) obj;
        if (this.id != other.id && (this.id == null || !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    public Set<Atividade> getAtividades() {
        return atividades;
    }

    public void setAtividades(Set<Atividade> atividades) {
        this.atividades = atividades;
    }
/*
    public List<Atividade> atividadesOrdenadas(){
    	List<Atividade> atividadesOrdenadas = new ArrayList<Atividade>();
    	
    	atividadesOrdenadas.addAll(this.atividades);
    	
    	Atividade atividadeInicio = new Atividade();
    	atividadeInicio.setInicio("00:00");
    	atividadeInicio.setStatus(null);
    	//atividadeInicio.setInicio(new SimpleDateFormat("HH:mm").format(inicio.getTime()));
    	atividadeInicio.setDescricao("INICIO DO EVENTO");
    	atividadesOrdenadas.add(atividadeInicio);
    	Collections.sort(atividadesOrdenadas);
    	
    	return atividadesOrdenadas;
    }
*/
    
    public Set<Label> getLabels() {
        return labels;
    }

    public void setLabels(Set<Label> labels) {
        this.labels = labels;
    }

    public Set<TipoAtividade> getTiposDeAtividade() {
        return tiposDeAtividade;
    }

    public void setTiposDeAtividade(Set<TipoAtividade> tiposDeAtividade) {
        this.tiposDeAtividade = tiposDeAtividade;
    }

    public Set<Regiao> getRegioes() {
        return regioes;
    }

    public void setRegioes(Set<Regiao> regioes) {
        this.regioes = regioes;
    }

    public Set<Demanda> getDemandas() {
            return demandas;
    }

    public void setDemandas(Set<Demanda> demandas) {
            this.demandas = demandas;
    }

    @Override
    public String toString() {
            return titulo;
    }

	public Set<Arquivo> getArquivos() {
		return arquivos;
	}

	public void setArquivos(Set<Arquivo> arquivos) {
		this.arquivos = arquivos;
	}

    public Set<Orgao> getOrgaos() {
        return orgaos;
    }

    public void setOrgaos(Set<Orgao> orgaos) {
        this.orgaos = orgaos;
    }

    public List<Orgao> getOrgaosList(){
        return new ArrayList<Orgao>(orgaos);
    }

    public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}

	public Set<Acesso> getAcessos() {
		return acessos;
	}

	public void setAcessos(Set<Acesso> acessos) {
		this.acessos = acessos;
	}

}
