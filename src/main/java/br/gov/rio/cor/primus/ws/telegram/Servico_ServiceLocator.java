/**
 * Servico_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package br.gov.rio.cor.primus.ws.telegram;

public class Servico_ServiceLocator extends org.apache.axis.client.Service implements br.gov.rio.cor.primus.ws.telegram.Servico_Service {

    public Servico_ServiceLocator() {
    }


    public Servico_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public Servico_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for ServicoPort
    private java.lang.String ServicoPort_address = System.getProperty("telegram.ws.endpoint", "http://localhost:8080/TelegramWS/Servico");

    public java.lang.String getServicoPortAddress() {
        return ServicoPort_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ServicoPortWSDDServiceName = "ServicoPort";

    public java.lang.String getServicoPortWSDDServiceName() {
        return ServicoPortWSDDServiceName;
    }

    public void setServicoPortWSDDServiceName(java.lang.String name) {
        ServicoPortWSDDServiceName = name;
    }

    public br.gov.rio.cor.primus.ws.telegram.Servico_PortType getServicoPort() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ServicoPort_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getServicoPort(endpoint);
    }

    public br.gov.rio.cor.primus.ws.telegram.Servico_PortType getServicoPort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            br.gov.rio.cor.primus.ws.telegram.ServicoSoapBindingStub _stub = new br.gov.rio.cor.primus.ws.telegram.ServicoSoapBindingStub(portAddress, this);
            _stub.setPortName(getServicoPortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setServicoPortEndpointAddress(java.lang.String address) {
        ServicoPort_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (br.gov.rio.cor.primus.ws.telegram.Servico_PortType.class.isAssignableFrom(serviceEndpointInterface)) {
                br.gov.rio.cor.primus.ws.telegram.ServicoSoapBindingStub _stub = new br.gov.rio.cor.primus.ws.telegram.ServicoSoapBindingStub(new java.net.URL(ServicoPort_address), this);
                _stub.setPortName(getServicoPortWSDDServiceName());
                return _stub;
            }
        }
        catch (java.lang.Throwable t) {
            throw new javax.xml.rpc.ServiceException(t);
        }
        throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  " + (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        if (portName == null) {
            return getPort(serviceEndpointInterface);
        }
        java.lang.String inputPortName = portName.getLocalPart();
        if ("ServicoPort".equals(inputPortName)) {
            return getServicoPort();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://dominio/", "Servico");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://dominio/", "ServicoPort"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("ServicoPort".equals(portName)) {
            setServicoPortEndpointAddress(address);
        }
        else 
{ // Unknown Port Name
            throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
        }
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(javax.xml.namespace.QName portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        setEndpointAddress(portName.getLocalPart(), address);
    }

}
