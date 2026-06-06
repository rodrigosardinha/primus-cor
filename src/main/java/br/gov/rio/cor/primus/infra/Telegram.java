package br.gov.rio.cor.primus.infra;

import br.gov.rio.cor.primus.ws.telegram.Servico_PortType;
import br.gov.rio.cor.primus.ws.telegram.Servico_ServiceLocator;

public class Telegram {

	public static boolean enviarMensagem(String mensagem, Integer destinatario){

		Servico_PortType servico;
		try {
			servico = new Servico_ServiceLocator().getServicoPort();
			// -19682184  => ID Geoportal_BOT
			
			servico.enviarMensagemViaBot(destinatario, mensagem);
		} catch (Exception e){
			return false;
		}

		return true;
	}
	
	public static boolean enviarMensagemParaIntegracaoGrupo(String mensagem) {
		/* enviar para o grupo de erros da Integracao*/
		return enviarMensagem(mensagem,-107497343);
	}	
}
