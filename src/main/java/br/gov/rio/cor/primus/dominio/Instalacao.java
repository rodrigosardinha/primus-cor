package br.gov.rio.cor.primus.dominio;

import javax.persistence.*;

@Entity

@NamedNativeQuery (
      name="qryRegiaoInstalacao",
      query = "SELECT instalacoes_id as id from Regiao_Local where Regiao_id = :regiao",
      resultSetMapping = "RegiaoInstalacao_Mapping"
)

@SqlResultSetMapping(
       name="RegiaoInstalacao_Mapping",
                columns={
                    @ColumnResult(name="id")
                }
          )


public class Instalacao extends Local {
    
    @ManyToOne
    private Workspace workspace;
    
    private Double latitude;
    
    private Double longitude;

    private String endereco;
    
    @Enumerated(EnumType.STRING)
    private EnumTipoInstalacao tipo;
    

    public Workspace getWorkspace() {
        return workspace;
    }

    public void setWorkspace(Workspace workspace) {
        this.workspace = workspace;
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

        public EnumTipoInstalacao getTipo() {
            return tipo;
        }

        public void setTipo(EnumTipoInstalacao tipo) {
            this.tipo = tipo;
        }

    }
