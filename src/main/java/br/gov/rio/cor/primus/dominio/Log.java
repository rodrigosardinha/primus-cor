package br.gov.rio.cor.primus.dominio;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.persistence.*;
import java.io.Serializable;
import java.util.*;

@Entity
public class Log implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 3566970369656140511L;

	@Id@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataHora;
	
	private Long idDoUsuario;
	
	private String nomeDoUsuario;
	
	@Enumerated(EnumType.STRING)
	private EnumLogOperacao operacao;
	
	private String modulo;
	
	@Column(length=5000)
	private String dados;
	
	private String entidade;
	
	private Long idDaEntidade;
	
	public Log(){
		
	}
	
	public Log( Date dataHora, Long idDoUsuario, String nomeDoUsuario, EnumLogOperacao operacao, String modulo, String dados, String entidade, Long idDaEntidade){
		this.dataHora = dataHora;
		this.idDoUsuario = idDoUsuario;
		this.nomeDoUsuario = nomeDoUsuario;
		this.operacao = operacao;
		this.modulo = modulo;
		this.dados = dados;
		this.entidade= entidade;
		this.idDaEntidade = idDaEntidade;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Date getDataHora() {
		return dataHora;
	}

	public void setDataHora(Date dataHora) {
		this.dataHora = dataHora;
	}

	public Long getIdDoUsuario() {
		return idDoUsuario;
	}

	public void setIdDoUsuario(Long idDoUsuario) {
		this.idDoUsuario = idDoUsuario;
	}

	public String getNomeDoUsuario() {
		return nomeDoUsuario;
	}

	public void setNomeDoUsuario(String nomeDoUsuario) {
		this.nomeDoUsuario = nomeDoUsuario;
	}

	public EnumLogOperacao getOperacao() {
		return operacao;
	}

	public void setOperacao(EnumLogOperacao operacao) {
		this.operacao = operacao;
	}

	public String getModulo() {
		return modulo;
	}

	public void setModulo(String modulo) {
		this.modulo = modulo;
	}

	public String getDados() {
		return dados;
	}

	public void setDados(String dados) {
		this.dados = dados;
	}

	public String getEntidade() {
		return entidade;
	}

	public void setEntidade(String entidade) {
		this.entidade = entidade;
	}

	public Long getIdDaEntidade() {
		return idDaEntidade;
	}

	public void setIdDaEntidade(Long idDaEntidade) {
		this.idDaEntidade = idDaEntidade;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((dataHora == null) ? 0 : dataHora.hashCode());
		result = prime * result
				+ ((entidade == null) ? 0 : entidade.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((modulo == null) ? 0 : modulo.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Log other = (Log) obj;
		if (dataHora == null) {
			if (other.dataHora != null)
				return false;
		} else if (!dataHora.equals(other.dataHora))
			return false;
		if (entidade == null) {
			if (other.entidade != null)
				return false;
		} else if (!entidade.equals(other.entidade))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (modulo == null) {
			if (other.modulo != null)
				return false;
		} else if (!modulo.equals(other.modulo))
			return false;
		return true;
	}


	public List<String[]> dadosEmLista(){
		JSONObject jsonDados = new JSONObject(this.dados);
		List<String[]> retorno = new ArrayList<String[]>();
		JSONArray keys = jsonDados.names();
		for(int x=0; x < keys.length(); x++){
			String[] item = {keys.getString(x),String.valueOf(jsonDados.get(keys.getString(x)))};
			retorno.add(item);
		}

		Collections.sort(retorno,new Comparator<String[]>()
		{
		    @Override
		    public int compare(String[] o1,String[] o2) 
		    {  
		    	try {
		    		return o1[0].compareTo(o2[0]);
		    	} catch (Exception e){
		    		return 0;
		    	}
		    }
		});

		return retorno;
	}
	
	
}
