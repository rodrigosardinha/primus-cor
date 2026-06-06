
package br.gov.rio.cor.primus.recursos.api;

import br.gov.rio.cor.primus.infra.Programador;
import org.json.JSONObject;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;


@Path("agendador")
@Consumes("application/json")
@RequestScoped
public class AgendadorResourceAPI {

    @Context
    private UriInfo context;
    
    @Inject
    Programador programador;
    
    public AgendadorResourceAPI() {
        
    }
    
    @GET
    @Path("/atualizar")
    public String atualizar() {
        programador.gerarAtividades();
        JSONObject retorno = new JSONObject();
        retorno.put("status", "OK");
        return retorno.toString();

    }
    
    

      
}