package br.gov.rio.cor.primus.dominio;

import br.gov.rio.cor.primus.dominio.controledeacesso.GrupoDePermissoes;
import org.json.JSONObject;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
public class Usuario implements Serializable {

    private static final long serialVersionUID = -2470199811485902856L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String nome;
    
    private String login;
    
    private String senha;

    @ManyToOne
    private GrupoDePermissoes grupoDePermissoes;
    
    private String telefone;
    
    private String email;
    
    private Boolean ativo;
    
    @Transient
    private Date mensagemFechada;
    
    @OneToOne
    private Orgao orgao;
    
    @ManyToOne
    private Workspace workspaceSelecionado;
    
    @Column(length=2000)
    private String preferencias;
    
    public Usuario(){
    	this.ativo = true;
    }
    
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

	public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((ativo == null) ? 0 : ativo.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((login == null) ? 0 : login.hashCode());
		result = prime * result + ((nome == null) ? 0 : nome.hashCode());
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
		Usuario other = (Usuario) obj;
		if (ativo == null) {
			if (other.ativo != null)
				return false;
		} else if (!ativo.equals(other.ativo))
			return false;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (login == null) {
			if (other.login != null)
				return false;
		} else if (!login.equals(other.login))
			return false;
		if (nome == null) {
			if (other.nome != null)
				return false;
		} else if (!nome.equals(other.nome))
			return false;
		return true;
	}

    public Workspace getWorkspaceSelecionado() {
        return workspaceSelecionado;
    }

    public void setWorkspaceSelecionado(Workspace workspaceSelecionado) {
        this.workspaceSelecionado = workspaceSelecionado;
    }

    public GrupoDePermissoes getGrupoDePermissoes() {
        return grupoDePermissoes;
    }

    public void setGrupoDePermissoes(GrupoDePermissoes grupoDePermissoes) {
        this.grupoDePermissoes = grupoDePermissoes;
    }


	public Date getMensagemFechada() {
		return mensagemFechada;
	}

	public void setMensagemFechada(Date mensagemFechada) {
		this.mensagemFechada = mensagemFechada;
	}

	public String getPreferencias() {
		return preferencias;
	}

	public void setPreferencias(String preferencias) {
		this.preferencias = preferencias;
	}
	
    public JSONObject obterPreferencias() {
        if (this.preferencias == null) {
            return new JSONObject();
        }
        return new JSONObject(this.preferencias);
    }


}
