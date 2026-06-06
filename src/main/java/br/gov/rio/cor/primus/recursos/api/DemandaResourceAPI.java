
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
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;


@Path("demanda")
@Consumes("application/json")
@RequestScoped
public class DemandaResourceAPI {

    @Context
    private UriInfo context;

    @Inject
    TodosOsUsuarios todosOsUsuarios;

    @Inject
    TodasAsDemandas todasAsDemandas;

    @Inject
    TodosOsWorkspaces todosOsWorkspaces;

    @Inject
    TodosOsOrgaos todosOsOrgaos;

    @Inject
    TodasAsRegioes todasAsRegioes;


    public DemandaResourceAPI() {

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

            List<Demanda> demandas = todasAsDemandas.obterTodasDoPeriodo(usuario.getWorkspaceSelecionado(), dataInicioPesquisa, dataFimPesquisa);

            JSONArray demandasJSON = new JSONArray();
            JSONArray labelsJSON = new JSONArray();
            JSONObject labelJSON;
            JSONObject demandaJSON;
            JSONObject regiaoJSON;
            JSONObject instalacaoJSON;

            for (Demanda demanda : demandas) {
                demandaJSON = new JSONObject();
                demandaJSON.put("inicio", DateUtil.dataFormatada(demanda.getInicio(), "yyyy-MM-dd HH:mm"));
                if (demanda.getDescricao() == null) {
                    demandaJSON.put("descricao", "");
                } else {
                    demandaJSON.put("descricao", demanda.getDescricao());
                }//if
                if (demanda.getOrigem() == null) {
                    demandaJSON.put("origem", "");
                } else {
                    demandaJSON.put("origem", demanda.getOrigem().getSigla());
                }//if
                if (demanda.getResolucao() == null) {
                    demandaJSON.putOpt("resolucao", "");
                } else {
                    demandaJSON.putOpt("resolucao", demanda.getResolucao());
                }//if

                try {
                    regiaoJSON = new JSONObject();
                    regiaoJSON.put("id", demanda.getRegiao().getId());
                    regiaoJSON.put("descricao", demanda.getRegiao().getDescricao());
                    demandaJSON.put("regiao", regiaoJSON);
                } catch (Exception e) {
                    demandaJSON.put("regiao", "");
                }//try
                if (demanda.getStatus() == null) {
                    demandaJSON.put("status", "");
                } else {
                    demandaJSON.put("status", demanda.getStatus().getLabel());
                }//if
                if (demanda.getTipo() == null) {
                    demandaJSON.put("tipo", "");
                } else {
                    demandaJSON.put("tipo", demanda.getTipo().getLabel());
                }//if
                if (demanda.getEndereco() == null) {
                    demandaJSON.put("endereco", "");
                } else {
                    demandaJSON.put("endereco", demanda.getEndereco());
                }//if
                if (demanda.getLatitude() == null) {
                    demandaJSON.put("latitude", "");
                } else {
                    demandaJSON.put("latitude", demanda.getLatitude());
                }//if
                if (demanda.getLongitude() == null) {
                    demandaJSON.put("longitude", "");
                } else {
                    demandaJSON.put("longitude", demanda.getLongitude());
                }//if
                if (demanda.getInstalacao() == null) {
                    demandaJSON.put("instalacao", "");
                } else {
                    instalacaoJSON = new JSONObject();
                    instalacaoJSON.put("id", demanda.getInstalacao().getId());
                    instalacaoJSON.put("descricao", demanda.getInstalacao().getDescricao());
                    if (demanda.getInstalacao().getLatitude() == null) {
                        instalacaoJSON.put("latitude", "");
                    } else {
                        instalacaoJSON.put("latitude", demanda.getInstalacao().getLatitude());
                    }//if
                    if (demanda.getInstalacao().getLongitude() == null) {
                        instalacaoJSON.put("longitude", "");
                    } else {
                        instalacaoJSON.put("longitude", demanda.getInstalacao().getLongitude());
                    }//if
                    demandaJSON.put("instalacao", instalacaoJSON);
                }//if
                demanda.getLabels().size();
                if ((demanda.getLabels() == null) || (demanda.getLabelsList().isEmpty())) {
                    demandaJSON.put("labels", "");
                } else {
                    labelsJSON = new JSONArray();
                    for (Label l : demanda.getLabelsList()) {
                        labelJSON = new JSONObject();
                        labelJSON.put("descricao", l.getDescricao());
                        labelsJSON.put(labelJSON);
                    }//for
                    demandaJSON.put("labels", labelsJSON);
                }//if
                demandaJSON.put("id", demanda.getId());
                if (demanda.getCriticidade() == null) {
                    demandaJSON.put("criticidade", "");
                } else {
                    demandaJSON.put("criticidade", demanda.getCriticidade());
                }//if

                demandasJSON.put(demandaJSON);
            }//for            

            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", demandasJSON);
            return retorno.toString();
        } catch (Exception e) {
            retorno.put("retorno", "ERRO");
            retorno.put("mensagem", e.getMessage());
            retorno.put("objeto", "");
            return retorno.toString();
        }//try
    }

    @GET
    @Path("/listarDemandasDoDiaPorWorkspace/{workspaceId}")
    public String listar(@PathParam("workspaceId") Long workspaceId) {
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

            List<Demanda> demandas = todasAsDemandas.obterTodasDoWorkspaceNoPeriodo(workspaceId, dataInicioPesquisa, dataFimPesquisa);

            JSONArray demandasJSON = new JSONArray();
            JSONArray labelsJSON = new JSONArray();
            JSONObject labelJSON;
            JSONObject demandaJSON;
            JSONObject regiaoJSON;
            JSONObject instalacaoJSON;

            for (Demanda demanda : demandas) {
                demandaJSON = new JSONObject();
                demandaJSON.put("workspaceId", demanda.getWorkspace().getId());
                demandaJSON.put("workspace", demanda.getWorkspace().getTitulo());
                demandaJSON.put("inicio", DateUtil.dataFormatada(demanda.getInicio(), "yyyy-MM-dd HH:mm"));
                if (demanda.getDescricao() == null) {
                    demandaJSON.put("descricao", "");
                } else {
                    demandaJSON.put("descricao", demanda.getDescricao());
                }//if
                if (demanda.getOrigem() == null) {
                    demandaJSON.put("origem", "");
                } else {
                    demandaJSON.put("origem", demanda.getOrigem().getSigla());
                }//if
                if (!demanda.getEnvolvidos().isEmpty()) {
                    JSONArray jsonArray = new JSONArray();
                    for (Orgao o : demanda.getEnvolvidos()) {
                        jsonArray.put(o.getSigla());
                    }
                    demandaJSON.put("envolvidos", jsonArray);
                }
                if (demanda.getResolucao() == null) {
                    demandaJSON.putOpt("resolucao", "");
                } else {
                    demandaJSON.putOpt("resolucao", demanda.getResolucao());
                }//if

                try {
                    regiaoJSON = new JSONObject();
                    regiaoJSON.put("id", demanda.getRegiao().getId());
                    regiaoJSON.put("descricao", demanda.getRegiao().getDescricao());
                    demandaJSON.put("regiao", regiaoJSON);
                } catch (Exception e) {
                    demandaJSON.put("regiao", "");
                }//try
                if (demanda.getStatus() == null) {
                    demandaJSON.put("status", "");
                } else {
                    demandaJSON.put("status", demanda.getStatus().getLabel());
                }//if
                if (demanda.getTipo() == null) {
                    demandaJSON.put("tipo", "");
                } else {
                    demandaJSON.put("tipo", demanda.getTipo().getLabel());
                }//if
                if (demanda.getEndereco() == null) {
                    demandaJSON.put("endereco", "");
                } else {
                    demandaJSON.put("endereco", demanda.getEndereco());
                }//if
                if (demanda.getLatitude() == null) {
                    demandaJSON.put("latitude", "");
                } else {
                    demandaJSON.put("latitude", demanda.getLatitude());
                }//if
                if (demanda.getLongitude() == null) {
                    demandaJSON.put("longitude", "");
                } else {
                    demandaJSON.put("longitude", demanda.getLongitude());
                }//if
                if (demanda.getInstalacao() == null) {
                    demandaJSON.put("instalacao", "");
                } else {
                    instalacaoJSON = new JSONObject();
                    instalacaoJSON.put("id", demanda.getInstalacao().getId());
                    instalacaoJSON.put("descricao", demanda.getInstalacao().getDescricao());
                    if (demanda.getInstalacao().getLatitude() == null) {
                        instalacaoJSON.put("latitude", "");
                    } else {
                        instalacaoJSON.put("latitude", demanda.getInstalacao().getLatitude());
                    }//if
                    if (demanda.getInstalacao().getLongitude() == null) {
                        instalacaoJSON.put("longitude", "");
                    } else {
                        instalacaoJSON.put("longitude", demanda.getInstalacao().getLongitude());
                    }//if
                    demandaJSON.put("instalacao", instalacaoJSON);
                }//if
                demanda.getLabels().size();
                if ((demanda.getLabels() == null) || (demanda.getLabelsList().isEmpty())) {
                    demandaJSON.put("labels", "");
                } else {
                    labelsJSON = new JSONArray();
                    for (Label l : demanda.getLabelsList()) {
                        labelJSON = new JSONObject();
                        labelJSON.put("descricao", l.getDescricao());
                        labelsJSON.put(labelJSON);
                    }//for
                    demandaJSON.put("labels", labelsJSON);
                }//if
                demandaJSON.put("id", demanda.getId());
                if (demanda.getCriticidade() == null) {
                    demandaJSON.put("criticidade", "");
                } else {
                    demandaJSON.put("criticidade", demanda.getCriticidade());
                }//if

                demandasJSON.put(demandaJSON);
            }//for

            retorno.put("retorno", "OK");
            retorno.put("mensagem", "");
            retorno.put("objeto", demandasJSON);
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

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        JSONObject demandaJson = new JSONObject(json);
        JSONObject retorno = new JSONObject();

        try {
            /*Validando campos obrigatórios*/
            if (!demandaJson.has("descricao") || !demandaJson.has("inicio") || !demandaJson.has("tipo") || demandaJson.getString("tipo").trim().isEmpty() || !demandaJson.has("chave") || !demandaJson.has("origem_id") || !demandaJson.has("workspace_id")) {
                retorno.put("retorno", "ERRO");
                retorno.put("mensagem", "Campos workspace, descrição, tipo, origem, início e chave são obrigatórios");
                return retorno.toString();
            }

            /*Criando demanda*/
            long workspace_id = demandaJson.getLong("workspace_id");
            String chave = demandaJson.getString("chave");

            Workspace workspace = todosOsWorkspaces.obterPorId(workspace_id);
            Demanda demanda = todasAsDemandas.obterPorWorkspaceChaveEstrangeira(workspace, chave);

            if (demanda == null) {
                demanda = new Demanda();
                demanda.setWorkspace(workspace);
                demanda.setChaveEstrangeira(chave);
            }

            demanda.setDescricao(demandaJson.getString("descricao"));
            demanda.setInicio(sdf.parse(demandaJson.getString("inicio")));

            if (demandaJson.has("fim") && !demandaJson.getString("fim").trim().equals("")) {
                demanda.setFim(sdf.parse(demandaJson.getString("fim")));
            }

            if (demandaJson.has("observacoes")) {
                demanda.setObservacao(demandaJson.getString("observacoes"));
            }

            Orgao origem = todosOsOrgaos.obterPorId(demandaJson.getLong("origem_id"));
            demanda.setOrigem(origem);

            if (demandaJson.has("endereco")) {
                demanda.setEndereco(demandaJson.getString("endereco"));
            }

            if (demandaJson.has("tipo") && !demandaJson.getString("tipo").trim().isEmpty()) {

                if (demandaJson.getString("tipo").equals("INFORMACAO")) {
                    demanda.setTipo(EnumTipoDemanda.INFORMACAO);
                } else if (demandaJson.getString("tipo").equals("OCORRENCIA")) {
                    demanda.setTipo(EnumTipoDemanda.OCORRENCIA);
                    demanda.setStatus(EnumStatusDemanda.ABERTA);
                } else {
                    demanda.setTipo(null);
                }
            }

            /*Criticidade*/
            if (demandaJson.has("criticidade") && !demandaJson.getString("criticidade").trim().isEmpty()) {
                if (demandaJson.getString("criticidade").equals("NORMAL")) {
                    demanda.setCriticidade(EnumCriticidade.NORMAL);
                }
                if (demandaJson.getString("criticidade").equals("MEDIA")) {
                    demanda.setCriticidade(EnumCriticidade.MEDIA);
                }
                if (demandaJson.getString("criticidade").equals("ALTA")) {
                    demanda.setCriticidade(EnumCriticidade.ALTA);
                }
                if (demandaJson.getString("criticidade").equals("MUITO_ALTA")) {
                    demanda.setCriticidade(EnumCriticidade.MUITO_ALTA);
                } else {
                    demanda.setCriticidade(EnumCriticidade.NORMAL);
                }
            }

            /*Lat_Long*/
            if (demandaJson.has("latitude") && demandaJson.getDouble("latitude") != 0
                    && demandaJson.has("longitude") && demandaJson.getDouble("longitude") != 0) {
                demanda.setLatitude(demandaJson.getDouble("latitude"));
                demanda.setLongitude(demandaJson.getDouble("longitude"));
            }

            /*Região*/
            if (demandaJson.has("regiao_id") && demandaJson.getLong("regiao_id") != 0) {
                Regiao regiao = todasAsRegioes.obterPorId(demandaJson.getLong("regiao_id"));
                demanda.setRegiao(regiao);
            } else {
                demanda.setRegiao(null);
            }

            /* Label */
            demanda.setLabels(new HashSet<Label>());
            if (demandaJson.has("labels")) {
                JSONArray labels = demandaJson.getJSONArray("labels");
                for (int x = 0; x < labels.length(); x++) {
                    for (Label l : workspace.getLabels()) {
                        if (l.getDescricao().equalsIgnoreCase(labels.getString(x))) {
                            demanda.getLabels().add(l);
                        }
                    }
                }
            }

            todasAsDemandas.colocar(demanda);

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