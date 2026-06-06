package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.Atividade;
import br.gov.rio.cor.primus.dominio.Comentario;
import br.gov.rio.cor.primus.dominio.Demanda;
import br.gov.rio.cor.primus.dominio.Task;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsDemandas;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.*;

@Named("consultaPorPalavraChaveControlador")
@SessionScoped
public class ConsultaPorPalavraChaveControlador implements Serializable {

	private static final long serialVersionUID = -4365654788441728526L;
	
	@Inject
	private TodasAsAtividades todasAsAtividades;
	
	@Inject
	private TodasAsDemandas todasAsDemandas;

	@Inject
	private ManterAtividadeControlador manterAtividadeControlador;
	
	@Inject
	private ManterDemandaControlador manterDemandaControlador;
	
	@Inject
	Autenticador autenticador;

	private Date inicio;
	
	private Date fim;
	
	private String keyword;
	
	private List<Task> resultados;

	private final EnumModulo modulo = EnumModulo.CONSULTA_PALAVRA_CHAVE;
	
	public void buscar(){
		if(!validar()){
			return;
		}
		resultados = new ArrayList<Task>();
		resultados.addAll(todasAsAtividades.buscarPorPalavraChave(inicio, fim, keyword, autenticador.getUsuario().getWorkspaceSelecionado()));
		resultados.addAll(todasAsDemandas.buscarPorPalavraChave(inicio, fim, keyword, autenticador.getUsuario().getWorkspaceSelecionado()));
		
		refinar();
		
		ordenar();
		marcarTextoDeBusca();
	}
	
	private void refinar(){
		/* Deixar somente o resultado que tenha todas as palavras */
		List<Task> novoResultado = new ArrayList<Task>();
		String[] words = keyword.split(",");
		
		for(Task t:resultados){
			boolean[] palavrasLocalizadas = new boolean[words.length];
			
			for(int x=0; x< words.length; x++){
				if(t.getDescricao().replace("\n","").replace("\r", "").matches("(.*)(?i)"+words[x].trim()+"(.*)")){
					palavrasLocalizadas[x] = true;
				} else {
					palavrasLocalizadas[x] = false;
				}
			}
			List<Comentario> comentarios = new ArrayList<Comentario>();
			if(t.getClassName().equals("Atividade")){
				Atividade  a = (Atividade) t;
				comentarios.addAll(a.getComentarios());
			} else {
				Demanda d = (Demanda) t;
				comentarios.addAll(d.getComentarios());
			}

			for(Comentario c:comentarios){
				for(int x=0; x< words.length; x++){
					if(c.getTexto().replace("\n","").replace("\r", "").matches("(.*)(?i)"+words[x].trim()+"(.*)")){
						palavrasLocalizadas[x] = true;
					}
				}
			}
			
			boolean mantem = true; 
			for(int x=0; x< words.length; x++){
				mantem = mantem && palavrasLocalizadas[x];
			}
			if(mantem){
				novoResultado.add(t);
			}
		}
		resultados = new ArrayList<Task>();
		resultados.addAll(novoResultado);
	}
	
	private boolean validar(){
		if(keyword.isEmpty()){
			return false;
		} 
		String[] palavras = keyword.split(",");
		for(int x=0; x<palavras.length; x++){
			if(palavras[x].length() < 3){
				Message.send(FacesMessage.SEVERITY_ERROR,"Tamanho da palavra menor que 3 caracteres",palavras[x]);
				return false;
			}
		}
		return true;
	}
	
	public List<Comentario> pegarComentarios(Task t){
		if( t== null){
			return null;
		}
		if(t.getClassName().equals("Atividade")){
			return ((Atividade) t).getComentariosOrdenados();
		} else {
			return ((Demanda) t).getComentariosOrdenados();
		}
	}
	
	public void marcarTextoDeBusca(){
		for(Task t:resultados){
			String[] words = keyword.split(",");
			for(int x=0; x< words.length; x++){
				t.setDescricao(t.getDescricao().replaceAll("(?i)("+words[x].trim()+")", "<span class='destaque'>" + words[x].toUpperCase().trim()+ "</span>") );
			}
			List<Comentario> comentarios = new ArrayList<Comentario>();
			if(t.getClassName().equals("Atividade")){
				Atividade  a = (Atividade) t;
				comentarios.addAll(a.getComentarios());
			} else {
				Demanda d = (Demanda) t;
				comentarios.addAll(d.getComentarios());
			}

			for(Comentario c:comentarios){
				for(int x=0; x< words.length; x++){
					c.setTexto(c.getTexto().replaceAll("(?i)("+words[x].trim()+")", "<span class='destaque'>" + words[x].toUpperCase().trim()+ "</span>") );
				}
			}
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

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public List<Task> getResultados() {
		return resultados;
	}

	public void setResultados(List<Task> resultados) {
		this.resultados = resultados;
	}
	
	public String detalhes(Task t){
		if(t.getClassName() == "Atividade"){
			Atividade a = todasAsAtividades.obterPorId(t.getId());
			return manterAtividadeControlador.comentar(a);
		} else {
			Demanda d = todasAsDemandas.obterPorId(t.getId());
			return manterDemandaControlador.comentar(d);
		}
	}
	
	private void ordenar(){
		Collections.sort(resultados,new Comparator<Task>()
				{
				    @Override
				    public int compare(Task t1,Task t2) 
				    {  
				    	if (t1.getInicio() != null && t2.getInicio() != null){
				    		return t1.getInicio().compareTo(t2.getInicio());
				    	} else {
				    		return -1;
				    	}
				    }
				});
	}

	public EnumModulo getModulo() {
		return modulo;
	}
}
