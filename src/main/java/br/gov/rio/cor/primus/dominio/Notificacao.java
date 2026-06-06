package br.gov.rio.cor.primus.dominio;


import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Notificacao implements Serializable {

    private static final long serialVersionUID = 9002295303475653769L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;

    @ManyToOne
    private Workspace workspace;

    @ManyToOne
    private TipoAtividade tipoAtividade;

    @Enumerated(EnumType.STRING)
    private EnumTipoDemanda tipoDemanda;

    @Enumerated(EnumType.STRING)
    private EnumTempoNotificacao tempoNotificacao;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "Notificacao_Label", joinColumns = @JoinColumn(name = "notificacao_id"), inverseJoinColumns = @JoinColumn(name = "label_id"))
    private Set<Label> labels = new HashSet<Label>();

    @Enumerated(EnumType.STRING)
    private EnumCriticidade criticidade;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "Notificacao_GrupoTelegram", joinColumns = @JoinColumn(name = "notificacao_id"), inverseJoinColumns = @JoinColumn(name = "grupoTelegram_id"))
    private Set<GrupoTelegram> gruposTelegram = new HashSet<GrupoTelegram>();

    @Enumerated(EnumType.STRING)
    private EnumTipo tipo;

    private Boolean ativa;

    public List<Label> getLabelsList() {
        return new ArrayList<Label>(labels);
    }

    public List<GrupoTelegram> getGrupoTelegramList() {
        return new ArrayList<GrupoTelegram>(gruposTelegram);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
    }

    public TipoAtividade getTipoAtividade() {
        return tipoAtividade;
    }

    public void setTipoAtividade(TipoAtividade tipoAtividade) {
        this.tipoAtividade = tipoAtividade;
    }

    public EnumTipoDemanda getTipoDemanda() {
        return tipoDemanda;
    }

    public void setTipoDemanda(EnumTipoDemanda tipoDemanda) {
        this.tipoDemanda = tipoDemanda;
    }

    public EnumTempoNotificacao getTempoNotificacao() {
        return tempoNotificacao;
    }

    public void setTempoNotificacao(EnumTempoNotificacao tempoNotificacao) {
        this.tempoNotificacao = tempoNotificacao;
    }

    public Set<Label> getLabels() {
        return labels;
    }

    public void setLabels(Set<Label> labels) {
        this.labels = labels;
    }

    public EnumCriticidade getCriticidade() {
        return criticidade;
    }

    public void setCriticidade(EnumCriticidade criticidade) {
        this.criticidade = criticidade;
    }

    public Set<GrupoTelegram> getGruposTelegram() {
        return gruposTelegram;
    }

    public void setGruposTelegram(Set<GrupoTelegram> gruposTelegram) {
        this.gruposTelegram = gruposTelegram;
    }

    public EnumTipo getTipo() {
        return tipo;
    }

    public void setTipo(EnumTipo tipo) {
        this.tipo = tipo;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Notificacao that = (Notificacao) o;

        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        if (descricao != null ? !descricao.equals(that.descricao) : that.descricao != null) return false;
        if (tipoAtividade != null ? !tipoAtividade.equals(that.tipoAtividade) : that.tipoAtividade != null)
            return false;
        if (tempoNotificacao != that.tempoNotificacao) return false;
        if (labels != null ? !labels.equals(that.labels) : that.labels != null) return false;
        if (criticidade != that.criticidade) return false;
        if (gruposTelegram != null ? !gruposTelegram.equals(that.gruposTelegram) : that.gruposTelegram != null)
            return false;
        if (tipo != that.tipo) return false;
        return ativa != null ? ativa.equals(that.ativa) : that.ativa == null;
    }

    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (descricao != null ? descricao.hashCode() : 0);
        result = 31 * result + (tipoAtividade != null ? tipoAtividade.hashCode() : 0);
        result = 31 * result + (tempoNotificacao != null ? tempoNotificacao.hashCode() : 0);
        result = 31 * result + (labels != null ? labels.hashCode() : 0);
        result = 31 * result + (criticidade != null ? criticidade.hashCode() : 0);
        result = 31 * result + (gruposTelegram != null ? gruposTelegram.hashCode() : 0);
        result = 31 * result + (tipo != null ? tipo.hashCode() : 0);
        result = 31 * result + (ativa != null ? ativa.hashCode() : 0);
        return result;
    }
}
