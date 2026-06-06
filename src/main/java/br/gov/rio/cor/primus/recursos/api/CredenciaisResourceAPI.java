
package br.gov.rio.cor.primus.recursos.api;

import org.json.JSONObject;

import javax.enterprise.context.RequestScoped;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;

@Path("credenciais")
@Consumes("application/json")
@RequestScoped
public class CredenciaisResourceAPI {

    @Context
    private UriInfo context;
    
    public CredenciaisResourceAPI() {
        
    }

    @GET
    @Path("/validar")
    public String validaCredenciais() {
        JSONObject retorno = new JSONObject();
        retorno.put("retorno", "OK");
        retorno.put("mensagem", "Credenciais válidas");
        retorno.put("objeto", "");
        return retorno.toString();
    }
    
}