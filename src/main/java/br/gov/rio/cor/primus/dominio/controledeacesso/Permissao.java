package br.gov.rio.cor.primus.dominio.controledeacesso;

import javax.persistence.*;
import java.io.Serializable;

@Entity
public class Permissao implements Serializable{
	
	private static final long serialVersionUID = -8830070007649290725L;

	@Id 
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	private EnumModulo modulo;

	@Enumerated(EnumType.STRING)
	private EnumTipoAcesso tipoAcesso;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public EnumModulo getModulo() {
		return modulo;
	}

	public void setModulo(EnumModulo modulo) {
		this.modulo = modulo;
	}

	public EnumTipoAcesso getTipoAcesso() {
		return tipoAcesso;
	}

	public void setTipoAcesso(EnumTipoAcesso tipoAcesso) {
		this.tipoAcesso = tipoAcesso;
	}

}
