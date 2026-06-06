
package br.gov.rio.cor.primus.recursos.api;

import br.gov.rio.cor.primus.dominio.Instalacao;
import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsInstalacoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;


@Path("instalacao")
@Consumes("application/json")
@RequestScoped
public class InstalacaoResourceAPI {

    @Context
    private UriInfo context;
    
    @Inject
    TodosOsUsuarios todosOsUsuarios;
    
    @Inject
    TodasAsInstalacoes todasAsInstalacoes;
    
    public InstalacaoResourceAPI() {
        
    }

    @GET
    @Path("/listar")
    public String listar(@QueryParam("usuario_id") String usuario_id) {
        JSONObject retorno = new JSONObject();
        
        try {
            Usuario usuario = todosOsUsuarios.obterPorId(Integer.valueOf(usuario_id));

            JSONObject instalacaoJSON;
            JSONArray instalacoes = new JSONArray();

            for (Instalacao i: todasAsInstalacoes.obterTodasDoWorkspace(usuario.getWorkspaceSelecionado())) {
                instalacaoJSON = new JSONObject();
                instalacaoJSON.put("id", i.getId());
                instalacaoJSON.put("descricao", i.getDescricao());
                if (i.getLatitude() == null) {
                    instalacaoJSON.put("latitude", "");
                } else {
                    instalacaoJSON.put("latitude", i.getLatitude());
                }//if
                if (i.getLongitude() == null) {
                    instalacaoJSON.put("longitude", "");
                } else {
                    instalacaoJSON.put("longitude", i.getLongitude());
                }//if
                instalacaoJSON.put("tipo", i.getTipo().getLabel());
                instalacoes.put(instalacaoJSON);
            }//for

            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", instalacoes);
            return retorno.toString();
        } catch(Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try        
        
    }

    
}