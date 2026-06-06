package br.gov.rio.cor.primus.dominio;

import javax.persistence.*;
import java.io.Serializable;
import java.util.*;

@Entity
public class Atividade extends Task implements Serializable, Cloneable {

    private static final long serialVersionUID = 5873818918501999676L;

    @ManyToOne
    private Workspace workspace;

    @ManyToOne
    private Orgao responsavel;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "Atividade_Orgao",
            joinColumns = @JoinColumn(name = "atividade_id"),
            inverseJoinColumns = @JoinColumn(name = "envolvido_id"))
    private Set<Orgao> envolvidos = new HashSet<Orgao>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "Atividade_Label",
            joinColumns = @JoinColumn(name = "atividade_id"),
            inverseJoinColumns = @JoinColumn(name = "label_id"))
    private Set<Label> labels = new HashSet<Label>();

    @ManyToOne
    private TipoAtividade tipoAtividade;

    @Enumerated(EnumType.STRING)
    private EnumStatusAtividade status;

    @Enumerated(EnumType.STRING)
    private EnumCriticidade criticidade;

    @ManyToOne
    private Regiao regiao;

    @ManyToOne
    private Instalacao instalacao;

    private String endereco;

    @Column(length = 5000)
    private String observacao;

    private Double latitude;

    private Double longitude;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "atividade_id")
    private Set<Arquivo> arquivos = new HashSet<Arquivo>();

    @Transient
    private List<Label> labelsList = new ArrayList<Label>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "atividade_id")
    private Set<Comentario> comentarios = new HashSet<Comentario>();

    /* quando gerado pela programação*/
    private Long atividadeOrigem;

    @Temporal(TemporalType.TIMESTAMP)
    private Date fim;

    @Column(length = 5000)
    private String maisInformacoes;

    private String chaveEstrangeira;

    @ManyToMany
    @JoinTable(name = "arquivos_atividade_workspace_link", joinColumns = {@JoinColumn(name = "atividade_id")}, inverseJoinColumns = {@JoinColumn(name = "arquivo_id")})
    private Set<Arquivo> links = new HashSet<Arquivo>();

    public Atividade() {
        status = EnumStatusAtividade.AGUARDANDO;
    }
    
    /*
    public Integer inicioEmMinutos(){
    	Integer horas, minutos;
    	try{
    		horas = Integer.valueOf(this.inicio.split(":")[0]);
    		minutos = Integer.valueOf(this.inicio.split(":")[1]);
    	} catch (Exception e) {
    		horas=0;
    		minutos=0;
    	}
    	if(this.inicio.contains("-")) {
    		return (horas * 60) - minutos;
    	} else {
    		return (horas * 60) + minutos;
    	}
    }
    
    private Integer fimEmMinutos(){
    	Integer horas, minutos;
    	try{
    		horas = Integer.valueOf(this.duracao.split(":")[0]);
    		minutos = Integer.valueOf(this.duracao.split(":")[1]);
    	} catch (Exception e) {
    		horas=0;
    		minutos=0;
    	}
   		return (horas * 60) + minutos;
    }
    
    public Calendar dataHoraFim(){
    	Calendar hora = Calendar.getInstance();
    	hora.add(Calendar.MINUTE, this.inicioEmMinutos() + this.fimEmMinutos());
    	return hora;
    }
    
    public Calendar dataHoraInicio(){
    	Calendar hora = Calendar.getInstance();
    	hora.add(Calendar.MINUTE, this.inicioEmMinutos());
    	return hora;
    }
    
    public String inicioHoraReal(){
    	return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(this.dataHoraInicio().getTime());
    }
    */

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }

    public EnumStatusAtividade getStatus() {
        return status;
    }

    public void setStatus(EnumStatusAtividade status) {
        this.status = status;
    }

    public Orgao getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Orgao responsavel) {
        this.responsavel = responsavel;
    }


//    @Override
//    public int compareTo(Atividade o) {
//        int comp = this.getInicio().compareTo(o.getInicio());
//        if(comp == 0){
//        	comp = this.descricao.compareTo(o.descricao);
//        }
//        return comp; 
//    }


    public String getColorCss() {
        try {
            if (this.isAtrasada()) {
                return "row_atividade_atrasada";
            } else {
                if (this.getStatus().equals(EnumStatusAtividade.CONCLUIDA)) {
                    return "row_atividade_concluida";
                } else {
                    if (this.getStatus().equals(EnumStatusAtividade.EM_ANDAMENTO) || this.getStatus().equals(EnumStatusAtividade.INICIADA)) {
                        return "row_atividade_andamento";
                    } else {
                        if (this.getStatus().equals(EnumStatusAtividade.AGUARDANDO)) {
                            return "row_atividade_aguardando";
                        }//if
                    }//if
                }//if
            }//if
        } catch (Exception e) {
            // background-color: #39cccc !important;
        }
        return "";
    }

    public boolean isAtrasada() {
        Calendar agora = Calendar.getInstance();
        try {
            if (this.getStatus().equals(EnumStatusAtividade.AGUARDANDO) && this.getInicio().compareTo(agora.getTime()) < 0) {
                return true;
            }
            if (this.getStatus().equals(EnumStatusAtividade.INICIADA) && this.fim != null && this.fim.compareTo(agora.getTime()) < 0) {
                return true;
            }
        } catch (Exception e) {

        }
        return false;
    }

    public Set<Label> getLabels() {
        return labels;
    }

    public void setLabels(Set<Label> labels) {
        this.labels = labels;
    }

    public TipoAtividade getTipoAtividade() {
        return tipoAtividade;
    }

    public void setTipoAtividade(TipoAtividade tipoAtividade) {
        this.tipoAtividade = tipoAtividade;
    }

    public Regiao getRegiao() {
        return regiao;
    }

    public void setRegiao(Regiao regiao) {
        this.regiao = regiao;
    }

    public Instalacao getInstalacao() {
        return instalacao;
    }

    public void setInstalacao(Instalacao instalacao) {
        this.instalacao = instalacao;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public EnumCriticidade getCriticidade() {
        return criticidade;
    }

    public void setCriticidade(EnumCriticidade criticidade) {
        this.criticidade = criticidade;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public List<Label> getLabelsList() {
        return new ArrayList<Label>(labels);
    }

    public void setLabelsList(List<Label> labelsList) {
        this.labelsList = labelsList;
        if (this.labelsList == null || this.labelsList.isEmpty()) {
            this.labels = new HashSet<Label>();
        } else {
            this.labels = new HashSet<Label>(labelsList);
        }
    }

    @Override
    public String getClassName() {
        return "Atividade";
    }

    public String getLabelFormatado() {
        try {
            String outputLabels = "";
            for (Label l : this.labels) {
                outputLabels = outputLabels.concat(l.getDescricao()).concat(", ");
            }

            return outputLabels.substring(0, outputLabels.length() - 1);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * @return the envolvidos
     */
    public Set<Orgao> getEnvolvidos() {
        return envolvidos;
    }

    /**
     * @param envolvidos the envolvidos to set
     */
    public void setEnvolvidos(Set<Orgao> envolvidos) {
        this.envolvidos = envolvidos;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 89 * hash + (this.getId() != null ? this.getId().hashCode() : 0);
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
        final Atividade other = (Atividade) obj;
        if (this.getId() != other.getId() && (this.getId() == null || !this.getId().equals(other.getId()))) {
            return false;
        }
        return true;
    }

    public Object clone() throws CloneNotSupportedException {
        Atividade clone = (Atividade) super.clone();
        /* Clonando lista de arquivos */
        clone.setArquivos(new HashSet<Arquivo>());
        clone.setComentarios(new HashSet<Comentario>());
        
        /* Label, envolvidos e links*/
        clone.setLabels(new HashSet<Label>());
        clone.getLabels().addAll(this.getLabels());

        clone.setLinks(new HashSet<Arquivo>());
        clone.getLinks().addAll(this.getLinks());
        
//        for(Arquivo a:this.arquivos){
//        	Arquivo arqClone = (Arquivo) a.clone();
//        	arqClone.setId(null);
//        	clone.getArquivos().add(arqClone);
//        }

        return clone;
    }

    public Set<Arquivo> getArquivos() {
        return arquivos;
    }

    public void setArquivos(Set<Arquivo> arquivos) {
        this.arquivos = arquivos;
    }

    public Long getAtividadeOrigem() {
        return atividadeOrigem;
    }

    public void setAtividadeOrigem(Long atividadeOrigem) {
        this.atividadeOrigem = atividadeOrigem;
    }

    public Set<Comentario> getComentarios() {
        return comentarios;
    }

    public void setComentarios(Set<Comentario> comentarios) {
        this.comentarios = comentarios;
    }

    public List<Comentario> getComentariosOrdenados() {
        if (this.comentarios != null && !this.comentarios.isEmpty()) {
            List<Comentario> listaComentarios = new ArrayList<Comentario>(this.comentarios);
            Collections.sort(listaComentarios);
            Collections.reverse(listaComentarios);
            return listaComentarios;
        } else {
            return new ArrayList<Comentario>();
        }
    }

    public Integer getNumeroDeComentarios() {
        return this.comentarios.size();
    }

    public Date getFim() {
        return fim;
    }

    public void setFim(Date fim) {
        this.fim = fim;
    }

    public String getMaisInformacoes() {
        return maisInformacoes;
    }

    public void setMaisInformacoes(String maisInformacoes) {
        this.maisInformacoes = maisInformacoes;
    }

    public Set<Arquivo> getLinks() {
        return links;
    }

    public void setLinks(Set<Arquivo> links) {
        this.links = links;
    }

    public String getChaveEstrangeira() {
        return chaveEstrangeira;
    }

    public void setChaveEstrangeira(String chaveEstrangeira) {
        this.chaveEstrangeira = chaveEstrangeira;
    }

}
