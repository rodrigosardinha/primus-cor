package br.gov.rio.cor.primus.ws.telegram;

public class ServicoProxy implements br.gov.rio.cor.primus.ws.telegram.Servico_PortType {
  private String _endpoint = null;
  private br.gov.rio.cor.primus.ws.telegram.Servico_PortType servico_PortType = null;
  
  public ServicoProxy() {
    _initServicoProxy();
  }
  
  public ServicoProxy(String endpoint) {
    _endpoint = endpoint;
    _initServicoProxy();
  }
  
  private void _initServicoProxy() {
    try {
      servico_PortType = (new br.gov.rio.cor.primus.ws.telegram.Servico_ServiceLocator()).getServicoPort();
      if (servico_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)servico_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)servico_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (servico_PortType != null)
      ((javax.xml.rpc.Stub)servico_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public br.gov.rio.cor.primus.ws.telegram.Servico_PortType getServico_PortType() {
    if (servico_PortType == null)
      _initServicoProxy();
    return servico_PortType;
  }
  
  public boolean enviarMensagem(java.lang.String destinatario, java.lang.String mensagem) throws java.rmi.RemoteException{
    if (servico_PortType == null)
      _initServicoProxy();
    return servico_PortType.enviarMensagem(destinatario, mensagem);
  }
  
  public java.lang.String enviarMensagemViaBot(java.lang.Integer destinatarioChatId, java.lang.String mensagem) throws java.rmi.RemoteException{
    if (servico_PortType == null)
      _initServicoProxy();
    return servico_PortType.enviarMensagemViaBot(destinatarioChatId, mensagem);
  }
  
  
}