/**
 * Servico_PortType.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package br.gov.rio.cor.primus.ws.telegram;

public interface Servico_PortType extends java.rmi.Remote {
    public boolean enviarMensagem(java.lang.String destinatario, java.lang.String mensagem) throws java.rmi.RemoteException;
    public java.lang.String enviarMensagemViaBot(java.lang.Integer destinatarioChatId, java.lang.String mensagem) throws java.rmi.RemoteException;
}
