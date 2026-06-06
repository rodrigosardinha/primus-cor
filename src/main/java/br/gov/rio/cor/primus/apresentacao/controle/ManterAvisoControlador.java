package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.Calendar;
import java.util.Date;

@ApplicationScoped
@Named("manterAvisoControlador")
public class ManterAvisoControlador {
	
	private String mensagem;
	
	private Boolean ativo;
	
	private Date data;

	private final EnumModulo modulo = EnumModulo.AVISO;
	
	@Inject
	private Autenticador autenticador;

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}
	
	public String fecharAviso(){
		Calendar c = Calendar.getInstance();
		c.setTime(data);
		autenticador.getUsuario().setMensagemFechada(c.getTime());
		return "home";
	}
	
	@PostConstruct
	public void inicializar(){
		data = Calendar.getInstance().getTime();
		ativo = false;
		mensagem = "Paralisação programada para às 22:00. Duração de 15 minutos. Em caso de dúvidas ligar para o Luiza.";
	}
	
	public String salvar(){
		data = Calendar.getInstance().getTime();
		return "home";
	}

	public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public EnumModulo getModulo() {
		return modulo;
	}
}
