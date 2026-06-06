package br.gov.rio.cor.primus.dominio;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Escala implements Serializable{

	private static final long serialVersionUID = 8510998075879908427L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Temporal(TemporalType.DATE)
	private Date data;

	@NotNull
	@ManyToOne
	private Contato contato;

	@ManyToOne
	private Local local;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "Escala_Cluster", joinColumns = { @JoinColumn(name = "escala_id", referencedColumnName = "id") }, inverseJoinColumns = { @JoinColumn(name = "cluster_id", referencedColumnName = "id") })
	private Set<Regiao> clusters = new HashSet<Regiao>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public Contato getContato() {
		return contato;
	}

	public void setContato(Contato contato) {
		this.contato = contato;
	}

	public Set<Regiao> getClusters() {
		return clusters;
	}

	public void setClusters(Set<Regiao> clusters) {
		this.clusters = clusters;
	}

	public Local getLocal() {
		return local;
	}

	public void setLocal(Local local) {
		this.local = local;
	}
}
