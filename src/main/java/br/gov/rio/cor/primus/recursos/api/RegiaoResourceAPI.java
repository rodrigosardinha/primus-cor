
package br.gov.rio.cor.primus.recursos.api;

import br.gov.rio.cor.primus.dominio.Escala;
import br.gov.rio.cor.primus.dominio.Instalacao;
import br.gov.rio.cor.primus.dominio.Regiao;
import br.gov.rio.cor.primus.dominio.Usuario;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsEscalas;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsInstalacoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsRegioes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsUsuarios;
import br.gov.rio.cor.primus.recursos.util.DateUtil;
import br.gov.rio.cor.primus.recursos.util.JSONHelper;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


@Path("regiao")
@Consumes("application/json")
@RequestScoped
public class RegiaoResourceAPI {

    @Context
    private UriInfo context;
    
    @Inject
    TodosOsUsuarios todosOsUsuarios;
    
    @Inject
    TodasAsRegioes todasAsRegioes;
    
    @Inject
    TodasAsInstalacoes todasAsInstalacoes;
    
    @Inject
    TodasAsEscalas todasAsEscalas;
    
    public RegiaoResourceAPI() {
        
    }

    @GET
    @Path("/listar")
    public String listar(@QueryParam("usuario_id") String usuario_id) {
        JSONObject retorno = new JSONObject();
        
        try {
            Usuario usuario = todosOsUsuarios.obterPorId(Integer.valueOf(usuario_id));

            JSONObject regiaoJSON;
            JSONArray regioes = new JSONArray();

            for (Regiao r: todasAsRegioes.obterTodasDoWorkspace(usuario.getWorkspaceSelecionado())) {
                regiaoJSON = new JSONObject();
                regiaoJSON.put("id", r.getId());
                regiaoJSON.put("descricao", r.getDescricao());
                regioes.put(regiaoJSON);
            }//for

            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", regioes);
            return retorno.toString();
        } catch(Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try        
        
    }

    @GET
    @Path("/instalacoes/{Regiao}")
    public String listarInstalacoes(@QueryParam("usuario_id") String usuario_id, @PathParam("Regiao") String regiao) {
        JSONObject retorno = new JSONObject();
        Usuario usuario = todosOsUsuarios.obterPorId(Integer.valueOf(usuario_id));
        try { 
            if (!JSONHelper.isJSONValid(regiao)) {
                throw new Exception("Objeto JSON inválido");
            }//if
            JSONObject regiaoJSON = new JSONObject(regiao);
            if ( !((regiaoJSON.has("descricao")) && (regiaoJSON.has("id")) ) ) {
                throw new Exception("Objeto JSON incompleto");
            }//if
            validaCamposRegiao(regiaoJSON);
            
            Regiao regiaoSelecionada = todasAsRegioes.obterPorId(regiaoJSON.getLong("id"));
            boolean achou = false;
            
            for (Regiao r: todasAsRegioes.obterTodasDoWorkspace(usuario.getWorkspaceSelecionado())) {
                if (r.equals(regiaoSelecionada)) {
                    achou = true;
                    break;
                }//if
            }//for
            
            if (!achou) {
                throw new Exception("Consulta a informações inválidas ou fora do seu workspace atual");
            }//if
            
            JSONArray regioes = new JSONArray();
            JSONObject instalacaoJSON;
        
            for (Instalacao instalacao: todasAsInstalacoes.obterTodasDaRegiao(regiaoSelecionada)) {
                instalacaoJSON = new JSONObject();
                instalacaoJSON.put("id", instalacao.getId());
                instalacaoJSON.put("descricao", instalacao.getDescricao());
                if (instalacao.getLatitude() == null) {
                    instalacaoJSON.put("latitude", "");
                } else {
                    instalacaoJSON.put("latitude", instalacao.getLatitude());
                }//if
                if (instalacao.getLongitude() == null) {
                    instalacaoJSON.put("longitude", "");
                } else {
                    instalacaoJSON.put("longitude", instalacao.getLongitude());
                }//if
                instalacaoJSON.put("tipo", instalacao.getTipo().getLabel());
                regioes.put(instalacaoJSON);
            }//for            
            
            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", regioes);
            return retorno.toString();
        } catch(Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try
    }
    
    
    @GET
    @Path("/contatos/{Data}/{Regiao}")
    public String listarContatos(@QueryParam("usuario_id") String usuario_id, @PathParam("Regiao") String regiao, @PathParam("Data") String dataParam) {
        JSONObject retorno = new JSONObject();
        Usuario usuario = todosOsUsuarios.obterPorId(Integer.valueOf(usuario_id));
        try { 
            if (!JSONHelper.isJSONValid(dataParam)) {
                throw new Exception("Objeto JSON inválido: Data");
            }//if
            if (!JSONHelper.isJSONValid(regiao)) {
                throw new Exception("Objeto JSON inválido: Regiao");
            }//if
            JSONObject regiaoJSON = new JSONObject(regiao);
            if ( !((regiaoJSON.has("descricao")) && (regiaoJSON.has("id")) ) ) {
                throw new Exception("Objeto JSON incompleto: Regiao");
            }//if
            JSONObject dataJSON = new JSONObject(dataParam);
            if ( !(dataJSON.has("data"))   ) {
                throw new Exception("Objeto JSON incompleto: Data");
            }//if
            validaCamposRegiao(regiaoJSON);
            validaCamposData(dataJSON);
            
            Regiao regiaoObj = todasAsRegioes.obterPorId(regiaoJSON.getLong("id"));
            
            boolean achou = false;
            
            for (Regiao r: todasAsRegioes.obterTodasDoWorkspace(usuario.getWorkspaceSelecionado())) {
                if (r.equals(regiaoObj)) {
                    achou = true;
                    break;
                }//if
            }//for
            
            if (!achou) {
                throw new Exception("Consulta a informações inválidas ou fora do seu workspace atual");
            }//if
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            dateFormat.setLenient(false);
            Date dataObj = dateFormat.parse(dataJSON.getString("data").trim());            
            
            List<Escala> escalas = todasAsEscalas.obterPorDataCluster(dataObj, regiaoObj);
            
            JSONArray contatosJSON = new JSONArray();
            JSONObject contatoJSON;
        
            for (Escala escala: escalas) {
                contatoJSON = new JSONObject();
                contatoJSON.put("nome", escala.getContato().getNome());
                contatoJSON.put("orgao", escala.getContato().getOrgao().getSigla());
                contatoJSON.put("cargo", escala.getContato().getCargo());
                contatoJSON.put("telefones", escala.getContato().getTelefonesTexto());
                contatosJSON.put(contatoJSON);
            }//for            
            
            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", contatosJSON);
            return retorno.toString();
        } catch(Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try
    }
    
    
    private void validaCamposRegiao(JSONObject regiaoJSON) throws Exception {
        try {
           long l = regiaoJSON.getLong("id");
        } catch(Exception e) {
           throw new Exception("Erro no objeto recebido: Campo ID inválido");
        }//try

        if (regiaoJSON.getString("descricao").isEmpty()) {
            throw new Exception("Erro no objeto recebido: Campo DESCRICAO inválido");
        }//if
    }
      
    private void validaCamposData(JSONObject dataJSON) throws Exception {
        try {
           DateUtil.isDataValida(dataJSON.getString("data"), "yyyy-MM-dd");
        } catch(Exception e) {
           throw new Exception("Erro no objeto recebido: Campo DATA inválido");
        }//try
    }

    
}