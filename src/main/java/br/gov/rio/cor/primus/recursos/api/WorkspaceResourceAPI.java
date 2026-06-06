package br.gov.rio.cor.primus.recursos.api;


import br.gov.rio.cor.primus.dominio.Workspace;
import br.gov.rio.cor.primus.dominio.vo.WorkspaceVO;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsWorkspaces;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import java.lang.reflect.Type;
import java.util.List;

@Path("workspace")
@RequestScoped
public class WorkspaceResourceAPI {

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @GET
    @Path("/listar")
    @Produces({"application/json"})
    public String listar(){
        List<WorkspaceVO> workspaces = todosOsWorkspaces.obterTodosOsWorkspacesVO();
        Type listType = new TypeToken<List<WorkspaceVO>>() {}.getType();
        Gson gson = new Gson();
        return gson.toJson(workspaces, listType);
    }

}
