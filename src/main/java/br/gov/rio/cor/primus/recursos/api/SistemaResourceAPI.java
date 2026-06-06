package br.gov.rio.cor.primus.recursos.api;


import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.infra.Telegram;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsDemandas;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsNotificacoes;
import br.gov.rio.cor.primus.recursos.util.TelegramHelper;
import org.json.JSONObject;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Path("sistema")
@Consumes("application/json")
@RequestScoped
public class SistemaResourceAPI {

    @Context
    UriInfo context;

    @Inject
    TodasAsNotificacoes todasAsNotificacoes;

    @Inject
    TodasAsDemandas todasAsDemandas;

    @Inject
    TodasAsAtividades todasAsAtividades;

    public SistemaResourceAPI() {

    }

    @GET
    @Path("/notificar/")
    public String notificar() throws InterruptedException {

        JSONObject retorno = new JSONObject();
        try {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");

            List<Notificacao> notificacoes = new ArrayList<Notificacao>();
            notificacoes.addAll(todasAsNotificacoes.obterNotificacoesAtivas());

            for (Notificacao n : notificacoes) {

                Calendar agora = Calendar.getInstance();
                agora.add(Calendar.MINUTE, n.getTempoNotificacao().getMinutos());
                Date fim = agora.getTime();

                agora.add(Calendar.MINUTE, -15);
                Date inicio = agora.getTime();

                /*NOTIFICACAO DE ATIVIDADES*/
                if (n.getTipo() == EnumTipo.ATIVIDADE || n.getTipo() == EnumTipo.ATIVIDADE_DEMANDA) {

                    List<Atividade> atividades = new ArrayList<Atividade>();
                    atividades.addAll(todasAsNotificacoes.obterAtividades(n.getWorkspace(), n.getTipoAtividade(), n.getCriticidade(), n.getLabelsList(), inicio, fim));

                    for (Atividade a : atividades) {

                        boolean notificar = true;

                        if (a.obterInfo() != null) {
                            for (int i = 0; i < a.obterInfo().length(); i++) {
                                JSONObject object = a.obterInfo().getJSONObject(i);
                                if (object.has("notificacao_id")) {
                                    Long id = object.getLong("notificacao_id");
                                    if (id.equals(n.getId())) {
                                        notificar = false;
                                    }
                                }
                            }
                        }

                        if (notificar) {
                            StringBuilder mensagem = new StringBuilder();
                            JSONObject info = null;

                            String fimAtividade = a.getFim() != null ? "FIM: " + df.format(a.getFim()) : "";
                            String tipoAtividade = a.getTipoAtividade() != null ? "TIPO: " + a.getTipoAtividade().getDescricao() + "\n" : "";

                            mensagem.append("[PRIMUS - " + n.getDescricao() + "]");
                            mensagem.append("\n");
                            mensagem.append("ATIVIDADE: " + a.getDescricao());
                            mensagem.append("\n");
                            mensagem.append("STATUS: " + a.getStatus().getLabel());
                            mensagem.append("\n");
                            mensagem.append("RESPONSÁVEL: " + a.getResponsavel().getNome());
                            mensagem.append("\n");
                            mensagem.append(tipoAtividade);
                            mensagem.append("INÍCIO: " + df.format(a.getInicio()));
                            mensagem.append("\n");
                            mensagem.append(fimAtividade);

                            if (a.obterInfo() != null) {
                                info = new JSONObject(a.obterInfo());
                            } else {
                                info = new JSONObject();
                            }
                            info.put("notificacao_id", n.getId());
                            info.put("tipo", "notificacao");
                            info.put("data", df.format(Calendar.getInstance().getTime()));
                            a.adicionarInfo(info);

                            List<String> mensagens = new ArrayList<String>();
                            mensagens.add(mensagem.toString());

                            TelegramHelper.enviarMensagem(n.getGrupoTelegramList(), mensagens);

                            todasAsAtividades.colocar(a);
                        }
                    }
                }

                /*NOTIFICACAO DE DEMANDAS*/
                if (n.getTipo() == EnumTipo.DEMANDA || n.getTipo() == EnumTipo.ATIVIDADE_DEMANDA) {

                    List<Demanda> demandas = new ArrayList<Demanda>();
                    demandas.addAll(todasAsNotificacoes.obterDemandas(n.getWorkspace(), n.getTipoDemanda(), n.getCriticidade(), n.getLabelsList(), inicio, fim));

                    for (Demanda demanda : demandas) {

                        Demanda d = todasAsDemandas.obterEnvolvidos(demanda);

                        boolean notificar = true;

                        if (d.obterInfo() != null) {
                            for (int i = 0; i < d.obterInfo().length(); i++) {
                                JSONObject object = d.obterInfo().getJSONObject(i);
                                if (object.has("notificacao_id")) {
                                    Long id = object.getLong("notificacao_id");
                                    if (id.equals(n.getId())) {
                                        notificar = false;
                                    }
                                }
                            }
                        }

                        if (notificar) {
                            StringBuilder mensagem = new StringBuilder();
                            JSONObject info = null;

                            String fimDemanda = d.getFim() != null ? "FIM: " + df.format(d.getFim()) + "\n" : "";
                            String resolucao = d.getResolucao() != null ? "RESOLUCAO: " + d.getResolucao() : "";

                            mensagem.append("[PRIMUS - ").append(n.getDescricao()).append("]");
                            mensagem.append("\n");
                            mensagem.append("LABELS: ");
                            for (Label l : d.getLabelsList()) {
                                mensagem.append(l.getDescricao());
                                if (d.getLabelsList().indexOf(l) != d.getLabelsList().size() -1){
                                    mensagem.append(", ");
                                }
                            }
                            mensagem.append("\n");
                            mensagem.append("DEMANDA: ").append(d.getDescricao());
                            mensagem.append("\n");
                            mensagem.append("ORIGEM: ").append(d.getOrigem().getNome());
                            mensagem.append("\n");
                            mensagem.append("ENVOLVIDOS: ");
                            for (Orgao o : d.getEnvolvidosList()) {
                                mensagem.append(o.getSigla());
                                if (d.getEnvolvidosList().indexOf(o) != d.getEnvolvidosList().size() -1){
                                    mensagem.append(", ");
                                }
                            }
                            mensagem.append("\n");
                            if (!d.getObservacao().isEmpty()) {
                                mensagem.append("OBSERVAÇÕES: ").append(d.getObservacao());
                                mensagem.append("\n");
                            }
                            mensagem.append("ID: ").append(d.getId());
                            mensagem.append("\n");
                            mensagem.append("TIPO: ").append(d.getTipo().getLabel());
                            mensagem.append("\n");
                            mensagem.append("INÍCIO: ").append(df.format(d.getInicio()));
                            mensagem.append("\n");
                            mensagem.append(fimDemanda);
                            mensagem.append(resolucao);


                            if (d.obterInfo() != null) {
                                info = new JSONObject(d.obterInfo());
                            } else {
                                info = new JSONObject();
                            }
                            info.put("notificacao_id", n.getId());
                            info.put("tipo", "notificacao");
                            info.put("data", df.format(Calendar.getInstance().getTime()));
                            d.adicionarInfo(info);

                            List<String> mensagens = new ArrayList<String>();
                            mensagens.add(mensagem.toString());

                            TelegramHelper.enviarMensagem(n.getGrupoTelegramList(), mensagens);

                            todasAsDemandas.colocar(d);
                        }
                    }
                }
            }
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
