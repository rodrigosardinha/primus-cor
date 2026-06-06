package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsDemandas;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Named("dashboardControlador")
@SessionScoped
public class DashboardControlador implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	private TodasAsAtividades todasAsAtividades;
	
	@Inject
	private TodasAsDemandas todasAsDemandas;
	
	private Date inicio;
	
	private Date fim;
	
	@Inject
	private Autenticador autenticador;
	
	private Integer aguardando,emAndamento,atrasada,concluida,informacao,demandaAberta,demandaFechada;
	
	private String jsonAtividadeDashboard, jsonDemandaDashboard;
	
	@PostConstruct
	public void buscar(){
		Calendar c = Calendar.getInstance();
		c.add(Calendar.DAY_OF_YEAR, -1);
		inicio = c.getTime();
		c.add(Calendar.DAY_OF_YEAR, +7);
		fim = c.getTime();
		
		List<Atividade> atividades = new ArrayList<Atividade>(); 
		atividades.addAll(todasAsAtividades.obterTodasDoPeriodo(autenticador.getUsuario().getWorkspaceSelecionado(), inicio, fim));
		
		List<Demanda> demandas = new ArrayList<Demanda>(); 
		demandas.addAll(todasAsDemandas.obterTodasDoPeriodo(autenticador.getUsuario().getWorkspaceSelecionado(), inicio, fim));
		
		List<Task> tasks = new ArrayList<Task>();
		tasks.addAll(atividades);
		tasks.addAll(demandas);
		contabilizar(tasks);
		criarJson();
		
	}
	
	private void criarJson(){
		JSONArray jsonArray = new JSONArray();

		jsonArray.put(criarItemPizza(aguardando,"#E0E0E0","#E0E0E5","Aguardando"));
		jsonArray.put(criarItemPizza(atrasada,"#dd4b39","#dd4b3d","Atrasada"));
		jsonArray.put(criarItemPizza(emAndamento,"#39cccc","#39ccff","Em andamento"));
		jsonArray.put(criarItemPizza(concluida,"#46ea9f","#46eaa4","Concluída"));
		
		jsonAtividadeDashboard = jsonArray.toString();
		
		jsonArray = new JSONArray();

		jsonArray.put(criarItemPizza(informacao,"#E0E0E0","#E0E0E5","Informação"));
		jsonArray.put(criarItemPizza(demandaAberta,"#dd4b39","#dd4b3d","Aberta"));
		jsonArray.put(criarItemPizza(demandaFechada,"#46ea9f","#46eaa4","Fechada"));

		jsonDemandaDashboard = jsonArray.toString();
		
		System.out.println(jsonDemandaDashboard);
		
		/*
		 * {
            value: 700,
            color: "#f56954",
            highlight: "#f56954",
            label: "Chrome"
          },
		 * 
		 * */
	}
	
	private JSONObject criarItemPizza(Integer valor, String cor, String highlight, String label){
		
		JSONObject jsonItem = new JSONObject();
		jsonItem.put("name", label);
		jsonItem.put("value", valor);
		jsonItem.put("color", cor);
		jsonItem.put("highlight", highlight);
		jsonItem.put("label", label);
		
		return jsonItem;
	}
	
	private void contabilizar(List<Task> tasks){
		aguardando = atrasada = emAndamento = concluida = informacao = demandaAberta = demandaFechada = 0; 
		for(Task t:tasks){
			if(t instanceof Atividade){
                Atividade a = (Atividade) t;
                if( a.getStatus().equals(EnumStatusAtividade.AGUARDANDO) && !a.isAtrasada()){
                	aguardando++;
                }
                if( a.getStatus().equals(EnumStatusAtividade.AGUARDANDO) && a.isAtrasada()){
                	atrasada++;
                }
                if( a.getStatus().equals(EnumStatusAtividade.INICIADA) && a.isAtrasada()){
                    atrasada++;
                }

                if( a.getStatus().equals(EnumStatusAtividade.EM_ANDAMENTO)){
                	emAndamento++;
                }
                
                /*Iniciada e em andamento juntos*/
                if( a.getStatus().equals(EnumStatusAtividade.INICIADA)){
                	emAndamento++;
                }

                if( a.getStatus().equals(EnumStatusAtividade.CONCLUIDA)){
                	concluida++;
                }
			} else {
                Demanda d = (Demanda) t;
                if( d.getTipo().equals(EnumTipoDemanda.OCORRENCIA)){
                    if( d.getStatus().equals(EnumStatusDemanda.ABERTA)){
                            demandaAberta++;
                    }
                    if( d.getStatus().equals(EnumStatusDemanda.CONCLUIDA)){
                            demandaFechada++;
                    }
                } else {
                    if( d.getTipo().equals(EnumTipoDemanda.INFORMACAO)){
                            informacao++;
                    }
                }
            }//if
		}
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
	}

	public String getJsonAtividadeDashboard() {
		return jsonAtividadeDashboard;
	}

	public void setJsonAtividadeDashboard(String jsonAtividadeDashboard) {
		this.jsonAtividadeDashboard = jsonAtividadeDashboard;
	}

	public String getJsonDemandaDashboard() {
		return jsonDemandaDashboard;
	}

	public void setJsonDemandaDashboard(String jsonDemandaDashboard) {
		this.jsonDemandaDashboard = jsonDemandaDashboard;
	}

}
