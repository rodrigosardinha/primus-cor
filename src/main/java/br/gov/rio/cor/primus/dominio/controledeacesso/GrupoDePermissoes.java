package br.gov.rio.cor.primus.dominio.controledeacesso;

import javax.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Entity
public class GrupoDePermissoes implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = -2124081786661752800L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @JoinColumn(name = "permissao_id")
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<Permissao> permissoes = new HashSet<Permissao>();

    @Enumerated(EnumType.STRING)
    private EnumTipoGrupoPermissao tipoGrupoPermissao;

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

    public Set<Permissao> getPermissoes() {
        return permissoes;
    }

    public void setPermissoes(Set<Permissao> permissoes) {
        this.permissoes = permissoes;
    }

    public String listaDePermissoes() {
        String resultado = "";

        for (Permissao p : this.permissoes) {
            if (!resultado.equals("")) {
                resultado = resultado.concat("\n");
            }
            resultado = resultado.concat(p.getModulo().getLabel() + " : " + p.getTipoAcesso().getLabel());
        }
        return resultado;
    }

    public EnumTipoGrupoPermissao getTipoGrupoPermissao() {
        return tipoGrupoPermissao;
    }

    public void setTipoGrupoPermissao(EnumTipoGrupoPermissao tipoGrupoPermissao) {
        this.tipoGrupoPermissao = tipoGrupoPermissao;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 59 * hash + (this.id != null ? this.id.hashCode() : 0);
        hash = 59 * hash + (this.nome != null ? this.nome.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final GrupoDePermissoes other = (GrupoDePermissoes) obj;
        if ((this.nome == null) ? (other.nome != null) : !this.nome.equals(other.nome)) {
            return false;
        }
        return !(this.id != other.id && (this.id == null || !this.id.equals(other.id)));
    }
}


