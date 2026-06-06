package br.gov.rio.cor.primus.dominio;

import javax.persistence.*;
import java.io.Serializable;
import java.util.*;

@Entity
public class Demanda extends Task implements Serializable {

    private static final long serialVersionUID = 4004433242539709972L;

    @Column(length = 5000)
    private String resolucao;

    @ManyToOne
    private Regiao regiao;

    @ManyToOne
    private Orgao origem;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "Demanda_Orgao",
            joinColumns = {@JoinColumn(name = "demanda_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name = "orgao_id", referencedColumnName = "id")})
    private Set<Orgao> envolvidos = new HashSet<Orgao>();

    @Transient
    private List<Orgao> envolvidosList = new ArrayList<Orgao>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "Demanda_Label",
            joinColumns = {@JoinColumn(name = "demanda_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name = "label_id", referencedColumnName = "id")})
    private Set<Label> labels = new HashSet<Label>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "demanda_id")
    private Set<Comentario> comentarios = new HashSet<Comentario>();

    @Transient
    private List<Label> labelsList = new ArrayList<Label>();

    @ManyToOne
    private Workspace workspace;

    @Enumerated(EnumType.STRING)
    private EnumStatusDemanda status;

    @Enumerated(EnumType.STRING)
    private EnumCriticidade criticidade;

    @Enumerated(EnumType.STRING)
    private EnumTipoDemanda tipo;

    @Temporal(TemporalType.TIMESTAMP)
    private Date fim;

    private String chaveEstrangeira;

    @Column(length = 5000)
    private String observacao;

    private Double latitude;

    private Double longitude;

    private String endereco;

    @ManyToOne
    private Instalacao instalacao;

    @Version
    private Integer versao;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "demanda_id")
    private Set<Arquivo> arquivos = new HashSet<Arquivo>();

    @ManyToMany
    @JoinTable(name = "arquivos_demanda_workspace_link", joinColumns = {@JoinColumn(name = "demanda_id")}, inverseJoinColumns = {@JoinColumn(name = "arquivo_id")})
    private Set<Arquivo> links = new HashSet<Arquivo>();

    public Regiao getRegiao() {
        return regiao;
    }

    public void setRegiao(Regiao regiao) {
        this.regiao = regiao;
    }

    public EnumCriticidade getCriticidade() {
        return criticidade;
    }

    public void setCriticidade(EnumCriticidade criticidade) {
        this.criticidade = criticidade;
    }

    public Date getFim() {
        return fim;
    }

    public void setFim(Date fim) {
        this.fim = fim;
    }

    public String getChaveEstrangeira() {
        return chaveEstrangeira;
    }

    public void setChaveEstrangeira(String chaveEstrangeira) {
        this.chaveEstrangeira = chaveEstrangeira;
    }

    public EnumTipoDemanda getTipo() {
        return tipo;
    }

    public void setTipo(EnumTipoDemanda tipo) {
        this.tipo = tipo;
    }

    public Orgao getOrigem() {
        return origem;
    }

    public void setOrigem(Orgao origem) {
        this.origem = origem;
    }

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }

    public EnumStatusDemanda getStatus() {
        return status;
    }

    public void setStatus(EnumStatusDemanda status) {
        this.status = status;
    }

    public String getColorCss() {
        /*Definir cores quanto ao status*/
        if (this.getStatus() == null) {
            return "";
        }

        if (this.getTipo().equals(EnumTipoDemanda.INFORMACAO)) {
            return "row_demanda_informacao";
        }

        if (this.getStatus().equals(EnumStatusDemanda.ABERTA)) {
            return "row_demanda_aberta";
        }

        if (this.getStatus().equals(EnumStatusDemanda.CONCLUIDA)) {
            return "row_demanda_concluida";
        }

        return "";
    }

    public Set<Label> getLabels() {
        return labels;
    }

    public void setLabels(Set<Label> labels) {
        this.labels = labels;
    }

    public String getResolucao() {
        return resolucao;
    }

    public void setResolucao(String resolucao) {
        this.resolucao = resolucao;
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

    public Set<Orgao> getEnvolvidos() {
        return envolvidos;
    }

    public void setEnvolvidos(Set<Orgao> envolvidos) {
        this.envolvidos = envolvidos;
        this.envolvidosList = new ArrayList<Orgao>(envolvidos);
    }

    public List<Orgao> getEnvolvidosList() {
        return new ArrayList<Orgao>(envolvidos);
    }

    public void setEnvolvidosList(List<Orgao> envolvidosList) {
        this.envolvidosList = envolvidosList;
        if (this.envolvidosList == null || this.envolvidosList.isEmpty()) {
            this.envolvidos = new HashSet<Orgao>();
        } else {
            this.envolvidos = new HashSet<Orgao>(envolvidosList);
        }
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    @Override
    public String getClassName() {
        return "Demanda";
    }

    public String getLabelFormatado() {
        try {
            String outputLabels = "";
            for (Label l : this.labels) {
                outputLabels = outputLabels.concat(l.getDescricao()).concat(",");
            }

            return outputLabels.substring(0, outputLabels.length() - 1);
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 71 * hash + (this.getId() != null ? this.getId().hashCode() : 0);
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
        final Demanda other = (Demanda) obj;
        if (this.getId() != other.getId() && (this.getId() == null || !this.getId().equals(other.getId()))) {
            return false;
        }
        return true;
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

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public Instalacao getInstalacao() {
        return instalacao;
    }

    public void setInstalacao(Instalacao instalacao) {
        this.instalacao = instalacao;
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

    public Long tempoGastoEmMinutos() {
        Long tempoGasto = 0L;

        if (this.tipo.equals(EnumTipoDemanda.OCORRENCIA)) {
            if (this.status.equals(EnumStatusDemanda.CONCLUIDA) && this.fim == null) {
				/* Para corrigir ocorrências fechadas antes de implementar o registro do fechamento*/
                return null;
            }

            if (this.fim != null) {
                tempoGasto = this.fim.getTime();
            } else {
                tempoGasto = Calendar.getInstance().getTimeInMillis();
            }
            tempoGasto -= this.getInicio().getTime();
            return tempoGasto / 1000 / 60;
        }

        return null;
    }

    public String tempoGastoFormatado() {
        Long tempoGasto = this.tempoGastoEmMinutos();
        if (tempoGasto == null) {
            return "";
        }

        if (tempoGasto > 59) {
            return (tempoGasto / 60L) + " hora(s) e " + (tempoGasto % 60) + " minuto(s)";
        }
        return tempoGasto + " minutos";
    }

    public Set<Arquivo> getArquivos() {
        return arquivos;
    }

    public void setArquivos(Set<Arquivo> arquivos) {
        this.arquivos = arquivos;
    }

    public Set<Arquivo> getLinks() {
        return links;
    }

    public void setLinks(Set<Arquivo> links) {
        this.links = links;
    }
}
