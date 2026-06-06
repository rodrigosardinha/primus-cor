package br.gov.rio.cor.primus.recursos.util;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;

public class AutenticacaoSmtp extends Authenticator {
	
	private String usuario;
	private String senha;
	
	public AutenticacaoSmtp(){
		this.usuario = "";
		this.senha = "";
	}
	
	public AutenticacaoSmtp(String usuario, String senha){
		this.usuario = usuario;
		this.senha = senha;
	}
	
        @Override
	protected PasswordAuthentication getPasswordAuthentication() {
	  return new PasswordAuthentication(this.usuario,this.senha);
	}
}


