
package br.gov.rio.cor.primus.recursos.api;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.recursos.repositorios.*;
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
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


@Path("atividade")
@Consumes("application/json")
@RequestScoped
public class AtividadeResourceAPI {

    @Context
    private UriInfo context;

    @Inject
    TodosOsUsuarios todosOsUsuarios;

    @Inject
    TodasAsAtividades todasAsAtividades;

    @Inject
    TodasAsRegioes todasAsRegioes;

    @Inject
    TodosOsTiposDeAtividades todosOsTiposDeAtividades;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    TodosOsOrgaos todosOsOrgaos;

    public AtividadeResourceAPI() {

    }

    @GET
    @Path("/listar/{Data}")
    public String listar(@QueryParam("usuario_id") String usuario_id, @PathParam("Data") String dataParam) {
        JSONObject retorno = new JSONObject();
        Usuario usuario = todosOsUsuarios.obterPorId(Integer.valueOf(usuario_id));
        try {
            if (!JSONHelper.isJSONValid(dataParam)) {
                throw new Exception("Objeto JSON inválido: Data");
            }//if
            JSONObject dataJSON = new JSONObject(dataParam);
            if (!(dataJSON.has("data"))) {
                throw new Exception("Objeto JSON incompleto: Data");
            }//if
            validaCamposData(dataJSON);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            dateFormat.setLenient(false);
            Date dataObj = dateFormat.parse(dataJSON.getString("data").trim());

            Calendar cal = Calendar.getInstance();
            cal.setTime(dataObj);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            Date dataInicioPesquisa = cal.getTime();

            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            Date dataFimPesquisa = cal.getTime();

            List<Atividade> atividades = todasAsAtividades.obterTodasDoPeriodo(usuario.getWorkspaceSelecionado(), dataInicioPesquisa, dataFimPesquisa);

            JSONArray atividadesJSON = new JSONArray();
            JSONArray labelsJSON = new JSONArray();
            JSONObject labelJSON;
            JSONObject atividadeJSON;
            JSONObject regiaoJSON;
            JSONObject instalacaoJSON;

            for (Atividade atividade : atividades) {
                atividadeJSON = new JSONObject();
                atividadeJSON.put("inicio", DateUtil.dataFormatada(atividade.getInicio(), "yyyy-MM-dd HH:mm"));
                if (atividade.getFim() == null) {
                    atividadeJSON.put("fim", "");
                } else {
                    atividadeJSON.put("fim", DateUtil.dataFormatada(atividade.getFim(), "yyyy-MM-dd HH:mm"));
                }
                if (atividade.getDescricao() == null) {
                    atividadeJSON.put("descricao", "");
                } else {
                    atividadeJSON.put("descricao", atividade.getDescricao());
                }//if
                if (atividade.getResponsavel() == null) {
                    atividadeJSON.put("responsavel", "");
                } else {
                    atividadeJSON.put("responsavel", atividade.getResponsavel().getSigla());
                }//if
                try {
                    regiaoJSON = new JSONObject();
                    regiaoJSON.put("id", atividade.getRegiao().getId());
                    regiaoJSON.put("descricao", atividade.getRegiao().getDescricao());
                    atividadeJSON.put("regiao", regiaoJSON);
                } catch (Exception e) {
                    atividadeJSON.put("regiao", "");
                }//try
                if (atividade.getStatus() == null) {
                    atividadeJSON.put("status", "");
                } else {
                    atividadeJSON.put("status", atividade.getStatus().getLabel());
                }//if
                if (atividade.getTipoAtividade() == null) {
                    atividadeJSON.put("tipo", "");
                } else {
                    atividadeJSON.put("tipo", atividade.getTipoAtividade().getDescricao());
                }//if
                atividadeJSON.put("atrasada", (atividade.isAtrasada() ? "SIM" : "NAO"));
                if (atividade.getObservacao() == null) {
                    atividadeJSON.put("observacao", "");
                } else {
                    atividadeJSON.put("observacao", atividade.getObservacao());
                }//if
                if (atividade.getEndereco() == null) {
                    atividadeJSON.put("endereco", "");
                } else {
                    atividadeJSON.put("endereco", atividade.getEndereco());
                }//if
                if (atividade.getLatitude() == null) {
                    atividadeJSON.put("latitude", "");
                } else {
                    atividadeJSON.put("latitude", atividade.getLatitude());
                }//if
                if (atividade.getLongitude() == null) {
                    atividadeJSON.put("longitude", "");
                } else {
                    atividadeJSON.put("longitude", atividade.getLongitude());
                }//if
                if (atividade.getInstalacao() == null) {
                    atividadeJSON.put("instalacao", "");
                } else {
                    instalacaoJSON = new JSONObject();
                    instalacaoJSON.put("id", atividade.getInstalacao().getId());
                    instalacaoJSON.put("descricao", atividade.getInstalacao().getDescricao());
                    if (atividade.getInstalacao().getLatitude() == null) {
                        instalacaoJSON.put("latitude", "");
                    } else {
                        instalacaoJSON.put("latitude", atividade.getInstalacao().getLatitude());
                    }//if
                    if (atividade.getInstalacao().getLongitude() == null) {
                        instalacaoJSON.put("longitude", "");
                    } else {
                        instalacaoJSON.put("longitude", atividade.getInstalacao().getLongitude());
                    }//if
                    atividadeJSON.put("instalacao", instalacaoJSON);
                }//if

                if ((atividade.getLabels() == null) || (atividade.getLabelsList().isEmpty())) {
                    atividadeJSON.put("labels", "");
                } else {
                    labelsJSON = new JSONArray();
                    for (Label l : atividade.getLabelsList()) {
                        labelJSON = new JSONObject();
                        labelJSON.put("descricao", l.getDescricao());
                        labelsJSON.put(labelJSON);
                    }//for
                    atividadeJSON.put("labels", labelsJSON);
                }//if
                atividadeJSON.put("id", atividade.getId());
                if (atividade.getCriticidade() == null) {
                    atividadeJSON.put("criticidade", "");
                } else {
                    atividadeJSON.put("criticidade", atividade.getCriticidade());
                }//if

                atividadesJSON.put(atividadeJSON);
            }//for            

            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", atividadesJSON);
            return retorno.toString();
        } catch (Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try
    }

    @GET
    @Path("/listarAtividadesDoDiaPorWorkspace/{workspaceId}")
    @Produces("application/json")
    public String listarPorWorkspace(@PathParam("workspaceId") Long workspaceId) {

        JSONObject retorno = new JSONObject();

        try {

            Date dataObj = new Date();

            Calendar cal = Calendar.getInstance();
            cal.setTime(dataObj);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            Date dataInicioPesquisa = cal.getTime();

            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            Date dataFimPesquisa = cal.getTime();

            List<Atividade> atividades = todasAsAtividades.obterTodasDoWorkspaceNoPeriodo(workspaceId, dataInicioPesquisa, dataFimPesquisa);

            JSONArray atividadesJSON = new JSONArray();
            JSONArray labelsJSON = new JSONArray();
            JSONObject labelJSON;
            JSONObject atividadeJSON;
            JSONObject regiaoJSON;
            JSONObject instalacaoJSON;

            for (Atividade atividade : atividades) {
                atividadeJSON = new JSONObject();
                atividadeJSON.put("workspaceId", atividade.getWorkspace().getId());
                atividadeJSON.put("workspace", atividade.getWorkspace().getTitulo());
                atividadeJSON.put("inicio", DateUtil.dataFormatada(atividade.getInicio(), "yyyy-MM-dd HH:mm"));
                if (atividade.getFim() == null) {
                    atividadeJSON.put("fim", "");
                } else {
                    atividadeJSON.put("fim", DateUtil.dataFormatada(atividade.getFim(), "yyyy-MM-dd HH:mm"));
                }
                if (atividade.getDescricao() == null) {
                    atividadeJSON.put("descricao", "");
                } else {
                    atividadeJSON.put("descricao", atividade.getDescricao());
                }//if
                if (atividade.getResponsavel() == null) {
                    atividadeJSON.put("responsavel", "");
                } else {
                    atividadeJSON.put("responsavel", atividade.getResponsavel().getSigla());
                }//if
                try {
                    regiaoJSON = new JSONObject();
                    regiaoJSON.put("id", atividade.getRegiao().getId());
                    regiaoJSON.put("descricao", atividade.getRegiao().getDescricao());
                    atividadeJSON.put("regiao", regiaoJSON);
                } catch (Exception e) {
                    atividadeJSON.put("regiao", "");
                }//try
                if (atividade.getStatus() == null) {
                    atividadeJSON.put("status", "");
                } else {
                    atividadeJSON.put("status", atividade.getStatus().getLabel());
                }//if
                if (atividade.getTipoAtividade() == null) {
                    atividadeJSON.put("tipo", "");
                } else {
                    atividadeJSON.put("tipo", atividade.getTipoAtividade().getDescricao());
                }//if
                atividadeJSON.put("atrasada", (atividade.isAtrasada() ? "SIM" : "NAO"));
                if (atividade.getObservacao() == null) {
                    atividadeJSON.put("observacao", "");
                } else {
                    atividadeJSON.put("observacao", atividade.getObservacao());
                }//if
                if (atividade.getEndereco() == null) {
                    atividadeJSON.put("endereco", "");
                } else {
                    atividadeJSON.put("endereco", atividade.getEndereco());
                }//if
                if (atividade.getLatitude() == null) {
                    atividadeJSON.put("latitude", "");
                } else {
                    atividadeJSON.put("latitude", atividade.getLatitude());
                }//if
                if (atividade.getLongitude() == null) {
                    atividadeJSON.put("longitude", "");
                } else {
                    atividadeJSON.put("longitude", atividade.getLongitude());
                }//if
                if (atividade.getInstalacao() == null) {
                    atividadeJSON.put("instalacao", "");
                } else {
                    instalacaoJSON = new JSONObject();
                    instalacaoJSON.put("id", atividade.getInstalacao().getId());
                    instalacaoJSON.put("descricao", atividade.getInstalacao().getDescricao());
                    if (atividade.getInstalacao().getLatitude() == null) {
                        instalacaoJSON.put("latitude", "");
                    } else {
                        instalacaoJSON.put("latitude", atividade.getInstalacao().getLatitude());
                    }//if
                    if (atividade.getInstalacao().getLongitude() == null) {
                        instalacaoJSON.put("longitude", "");
                    } else {
                        instalacaoJSON.put("longitude", atividade.getInstalacao().getLongitude());
                    }//if
                    atividadeJSON.put("instalacao", instalacaoJSON);
                }//if

                if ((atividade.getLabels() == null) || (atividade.getLabelsList().isEmpty())) {
                    atividadeJSON.put("labels", "");
                } else {
                    labelsJSON = new JSONArray();
                    for (Label l : atividade.getLabelsList()) {
                        labelJSON = new JSONObject();
                        labelJSON.put("descricao", l.getDescricao());
                        labelsJSON.put(labelJSON);
                    }//for
                    atividadeJSON.put("labels", labelsJSON);
                }//if
                atividadeJSON.put("id", atividade.getId());
                if (atividade.getCriticidade() == null) {
                    atividadeJSON.put("criticidade", "");
                } else {
                    atividadeJSON.put("criticidade", atividade.getCriticidade());
                }//if

                atividadesJSON.put(atividadeJSON);
            }//for

            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", atividadesJSON);
            return retorno.toString();
        } catch (Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try
    }



    private void validaCamposData(JSONObject dataJSON) throws Exception {
        try {
            DateUtil.isDataValida(dataJSON.getString("data"), "yyyy-MM-dd");
        } catch (Exception e) {
            throw new Exception("Erro no objeto recebido: Campo DATA inválido");
        }//try
    }

    @Path("/salvar")
    @Consumes("application/json")
    @POST
    public String salvar(String json) {

    	/*Exemplo de json
         *
    	 * { "chave":"BL0001B1",
			 "descricao":"Desfile do bloco ",
			 "inicio":"2017-02-04 10:00",
			 "fim":"2017-02-04 13:00",
			 "maisInformacoes":"",
			 "workspace_id":22,
			 "latitude":0,
			 "longitude":0,
			 "endereco": "Rua Ulisses guimarães, 160",
			 "regiao_id":27,
			 "responsavel_id":12,
			 "tipoAtividade_id":123,
			 "criticidade":"normal"
			}
    	 * 
    	 * */

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        JSONObject atividadeJson = new JSONObject(json);

        JSONObject retorno = new JSONObject();

        try {
        	/* Obrigatórios Descrição, Criticidade e início*/
            if (!atividadeJson.has("descricao") || !atividadeJson.has("inicio") || !atividadeJson.has("chave") || !atividadeJson.has("responsavel_id") || !atividadeJson.has("workspace_id")) {
                retorno.put("retorno", "ERROR");
                retorno.put("mensagem", "Campos workspace, descrição, responsável, início e chave são obrigatórios");
                return retorno.toString();
            }
        	
        	/* Criando atividade */
            long workspace_id = atividadeJson.getLong("workspace_id");
            String chave = atividadeJson.getString("chave");

            Workspace workspace = todosOsWorkspaces.obterPorId(workspace_id);
            Atividade atividade = todasAsAtividades.obterPorWorkspaceChaveEstrangeira(workspace, chave);

            if (atividade == null) {
                atividade = new Atividade();
                atividade.setWorkspace(workspace);
                atividade.setChaveEstrangeira(chave);
            }

            atividade.setDescricao(atividadeJson.getString("descricao"));
            atividade.setInicio(sdf.parse(atividadeJson.getString("inicio")));


            if (atividadeJson.has("fim") && atividadeJson.getString("fim").trim() != "") {
                atividade.setFim(sdf.parse(atividadeJson.getString("fim")));
            }

            atividade.setMaisInformacoes(atividadeJson.getString("maisInformacoes"));

            Orgao o = todosOsOrgaos.obterPorId(atividadeJson.getLong("responsavel_id"));
            atividade.setResponsavel(o);

            atividade.setEndereco(atividadeJson.getString("endereco"));
        	
        	/*TODO criticidade*/

            if (atividadeJson.has("latitude") && atividadeJson.getDouble("latitude") != 0
                    && atividadeJson.has("longitude") && atividadeJson.getDouble("longitude") != 0) {
                atividade.setLatitude(atividadeJson.getDouble("latitude"));
                atividade.setLongitude(atividadeJson.getDouble("longitude"));
            }
        	
        	/* Região */
            if (atividadeJson.has("regiao_id") && atividadeJson.getLong("regiao_id") != 0) {
                Regiao regiao = todasAsRegioes.obterPorId(atividadeJson.getLong("regiao_id"));
                atividade.setRegiao(regiao);
            } else {
                atividade.setRegiao(null);
            }
        	
        	/* Tipo de atividade */
            if (atividadeJson.has("tipoAtividade_id") && atividadeJson.getLong("tipoAtividade_id") != 0) {
                TipoAtividade tp = todosOsTiposDeAtividades.obterPorId(atividadeJson.getLong("tipoAtividade_id"));
                atividade.setTipoAtividade(tp);
            } else {
                atividade.setTipoAtividade(null);
            }
        	
        	/* Criticidade */
            if (atividadeJson.has("criticidade") && !atividadeJson.getString("criticidade").trim().isEmpty()) {
                String criticidade = atividadeJson.getString("criticidade").trim().toUpperCase();
                if (criticidade.equals("NORMAL")) {
                    atividade.setCriticidade(EnumCriticidade.NORMAL);
                } else if (criticidade.equals("ALTA")) {
                    atividade.setCriticidade(EnumCriticidade.ALTA);
                } else if (criticidade.equals("MUITO ALTA") || criticidade.equals("MUITO_ALTA")) {
                    atividade.setCriticidade(EnumCriticidade.MUITO_ALTA);
                }
            } else {
                atividade.setCriticidade(EnumCriticidade.NORMAL);
            }

            todasAsAtividades.colocar(atividade);

        } catch (Exception e) {
            System.out.println(e.getMessage());
            retorno.put("retorno", "ERROR");
            retorno.put("mensagem", e.getMessage());
            return retorno.toString();
        }

        retorno.put("retorno", "OK");
        retorno.put("mensagem", "");
        return retorno.toString();
    }

}