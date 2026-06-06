package br.gov.rio.cor.primus.dominio;

import javax.persistence.*;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.*;

@Entity
public class Programacao implements Serializable {

	private static final long serialVersionUID = 403965663335388495L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nome;
    
    @ManyToOne
    private Workspace workspace;
    
    @JoinColumn(name="programacao_id")
    @OneToMany(fetch= FetchType.EAGER, cascade= CascadeType.ALL, orphanRemoval=true)
    private Set<Atividade> atividades = new HashSet<Atividade>();
    
    private Date inicio;
    
    private Date fim;

    @Enumerated(EnumType.STRING)
    private EnumTipoProgramacao tipo;
    
    @ElementCollection(fetch=FetchType.EAGER)
	@Enumerated(EnumType.STRING)
	private List<EnumDiasDaSemana> diasDaSemana = new ArrayList<EnumDiasDaSemana>();
    
    public Programacao() {
        
    }
    
    public Programacao(Workspace workspace) {
        this.workspace = workspace;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Workspace getWorkspace() {
		return workspace;
	}

	public void setWorkspace(Workspace workspace) {
		this.workspace = workspace;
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

	public Set<Atividade> getAtividades() {
		return atividades;
	}

	public void setAtividades(Set<Atividade> atividades) {
		this.atividades = atividades;
	}

	public List<EnumDiasDaSemana> getDiasDaSemana() {
		return diasDaSemana;
	}

	public void setDiasDaSemana(List<EnumDiasDaSemana> diasDaSemana) {
		this.diasDaSemana = diasDaSemana;
	}
	
	public List<Atividade> getAtividadesOrdenada(){
		List<Atividade> atividades = new ArrayList<Atividade>(this.atividades);
		Collections.sort(atividades,new Comparator<Atividade>()
		{
		    @Override
		    public int compare(Atividade i1,Atividade i2) 
		    {  
		    	int resultado = 0;
		    	try {
		    		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
		    		resultado = sdf.format(i1.getInicio()).compareTo(sdf.format(i2.getInicio()));
		    		if( resultado == 0){
		    			resultado = i1.getId().compareTo(i2.getId());
		    		}
		    		return resultado ;
		    	} catch (Exception e){
		    		System.out.println(e.getMessage());
		    	}
		    	return resultado;
		    	  
		    }
		});
		return atividades;
	}

	public EnumTipoProgramacao getTipo() {
		return tipo;
	}

	public void setTipo(EnumTipoProgramacao tipo) {
		this.tipo = tipo;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((tipo == null) ? 0 : tipo.hashCode());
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
		Programacao other = (Programacao) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (tipo != other.tipo)
			return false;
		return true;
	}

}
