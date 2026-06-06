/**
 * Servico_Service.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package br.gov.rio.cor.primus.ws.telegram;

public interface Servico_Service extends javax.xml.rpc.Service {
    public java.lang.String getServicoPortAddress();

    public br.gov.rio.cor.primus.ws.telegram.Servico_PortType getServicoPort() throws javax.xml.rpc.ServiceException;

    public br.gov.rio.cor.primus.ws.telegram.Servico_PortType getServicoPort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException;
}
