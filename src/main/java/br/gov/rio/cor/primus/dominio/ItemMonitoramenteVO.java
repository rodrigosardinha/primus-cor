package br.gov.rio.cor.primus.dominio;

import java.util.Date;

public class ItemMonitoramenteVO {
	
	private Integer id;
	
	private Date inicio;
	
	private String descricao;
	
	private Regiao cluster;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Regiao getCluster() {
		return cluster;
	}

	public void setCluster(Regiao cluster) {
		this.cluster = cluster;
	}
	
	

}
