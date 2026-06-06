package br.gov.rio.cor.primus.apresentacao.controle;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsProgramacoes;
import br.gov.rio.cor.primus.recursos.repositorios.TodosOsLogs;
import br.gov.rio.cor.primus.recursos.seguranca.Autenticador;
import br.gov.rio.cor.primus.recursos.util.Message;
import org.json.JSONObject;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Callable;

@Named("manterProgramacaoControlador")
@SessionScoped
public class ManterProgramacaoControlador implements Serializable {

	private static final long serialVersionUID = 2900242355663931178L;
	
	private List<EnumDiasDaSemana> diasDaSemana = new ArrayList<EnumDiasDaSemana>();

	@Inject
	private TodasAsProgramacoes todasAsProgramacoes;

	@Inject
	private TodasAsAtividades todasAsAtividades;

	@Inject
	private TodosOsLogs todosOsLogs;
	
	@Inject
	ManterAtividadeControlador manterAtividadeControlador;
	
	@Inject
	private Autenticador autenticador;
	
	private Atividade atividadeRascunho;
	
	private List<Programacao> programacoes = new ArrayList<Programacao>();

	private List<Atividade> atividadesDaProgramacao;
	
	private Programacao programacao;

	private final EnumModulo modulo = EnumModulo.PROGRAMACAO;
	
	public String iniciar() {
		inicializarListas();
		return "programacao";
	}
	
	private void inicializarListas() {
		programacoes = new ArrayList<Programacao>();
		programacoes.addAll(todasAsProgramacoes.obterTodas(autenticador.getUsuario().getWorkspaceSelecionado()));
	}
	
	public List<Programacao> obterLista() {
		return this.programacoes;
	}

	private void registrarLog(Atividade _atividade, EnumLogOperacao operacao) {
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		JSONObject json = new JSONObject();
		json.put("ID", _atividade.getId());
		json.put("DESCRICAO", _atividade.getDescricao());
		json.put("INICIO", df.format(_atividade.getInicio()));
		json.put("FIM", _atividade.getFim() == null ? "" : df.format(_atividade.getFim()));
		json.put("TIPO_ATIVIDADE", _atividade.getTipoAtividade() == null ? "" : _atividade.getTipoAtividade().getDescricao());
		json.put("REGIAO", _atividade.getRegiao() == null ? "" : _atividade.getRegiao().getDescricao());
		if (_atividade.getWorkspace() != null) {
			json.put("WORKSPACE", _atividade.getWorkspace().getTitulo());
		}

		Log log = new Log(Calendar.getInstance().getTime(),
				Long.valueOf(autenticador.getUsuario().getId()),
				autenticador.getUsuario().getNome(),
				operacao,
				"Atividade",
				json.toString(), "Atividade", _atividade.getId());

		todosOsLogs.colocar(log);
	}
	
	public String nova(){
		diasDaSemana = new ArrayList<EnumDiasDaSemana>();
		this.programacao = new Programacao(autenticador.getUsuario().getWorkspaceSelecionado());
		return "programacao_edit";
	}
	
	public String editar(Programacao programacao) {
		this.programacao = todasAsProgramacoes.obterPorId(programacao.getId());

		atividadesDaProgramacao = new ArrayList<Atividade>();
		atividadesDaProgramacao.addAll(this.programacao.getAtividadesOrdenada());

		diasDaSemana = new ArrayList<EnumDiasDaSemana>();
		diasDaSemana.addAll(this.programacao.getDiasDaSemana());

		return "programacao_edit";
	}
	
	public void remover(Programacao _programacao) {

		try {
			todasAsProgramacoes.remover(_programacao);
			inicializarListas();
			Message.send(FacesMessage.SEVERITY_INFO,
					"Registro excluído!", "Programação excluída com sucesso");
		} catch (Exception e) {
			Message.send(FacesMessage.SEVERITY_ERROR, "Falha na exclusão", "Não foi possível excluir");
		}
	}

	public void atualizaProgramacao() {
		this.programacao = todasAsProgramacoes.obterPorId(programacao.getId());
		atividadesDaProgramacao = new ArrayList<Atividade>();
		atividadesDaProgramacao.addAll(programacao.getAtividadesOrdenada());
		diasDaSemana = new ArrayList<EnumDiasDaSemana>();
		diasDaSemana.addAll(this.programacao.getDiasDaSemana());
	}

	public void removerAtividadeDaProgramacao(Atividade _atividade) {
		try {
			todasAsAtividades.removerPorHql(_atividade);
			atualizaProgramacao();
			registrarLog(_atividade, EnumLogOperacao.EXCLUSAO);
			Message.send(FacesMessage.SEVERITY_INFO,
					"Registro excluído!", "Atividade excluída com sucesso");

		} catch (Exception e) {
			e.printStackTrace();
			Message.send(FacesMessage.SEVERITY_ERROR, "Falha na exclusão", "Não foi possível excluir");
		}
	}
	
	public String salvar() {
		programacao.setDiasDaSemana(new ArrayList<EnumDiasDaSemana>());
		programacao.getDiasDaSemana().addAll(diasDaSemana);
		
		try {
			if(!isRecorrente()) {
				/* Limpar início, fim e dias da semana caso não seja recorrente*/
				programacao.setInicio(null);
				programacao.setFim(null);
				programacao.setDiasDaSemana(new ArrayList<EnumDiasDaSemana>());
			}
			programacao = todasAsProgramacoes.colocar(this.programacao);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			Message.send("Não foi possível salvar a programação");
			e.printStackTrace();
			return "";
		}
		inicializarListas();
		Message.send("Programação salva com sucesso!");
		return "programacao";
	}

	public Programacao getProgramacao() {
		return programacao;
	}
	
	/* Métodos de atividades */
	
	public String novaAtividade() {
		manterAtividadeControlador.iniciar();
		this.atividadeRascunho = new Atividade();
		
		return manterAtividadeControlador.novaAtividadeProgramacao("programacao_edit", 
				atividadeRascunho, 
				new Callable<String>() {
					public String call(){
						return salvarAtividade();
					}
				} );
	}
	
	public String editarAtividade(Atividade atividade){
		manterAtividadeControlador.iniciar();
		this.atividadeRascunho = atividade;
		
		return manterAtividadeControlador.editarAtividadeProgramacao("programacao_edit", 
				atividadeRascunho, 
				new Callable<String>() {
					public String call(){
						return salvarAtividade();
					}
				} );
	}
	
	public String salvarAtividade(){
		if(!programacao.getAtividades().contains(atividadeRascunho)){
			programacao.getAtividades().add(atividadeRascunho);
		}
		salvar();
		return "programacao_edit";
	}
	
	/* fim de métodos de atividades*/

	public void setProgramacao(Programacao programacao) {
		this.programacao = programacao;
	}

	public List<EnumDiasDaSemana> getDiasDaSemana() {
		return diasDaSemana;
	}

	public void setDiasDaSemana(List<EnumDiasDaSemana> diasDaSemana) {
		this.diasDaSemana = diasDaSemana;
	}
	
	public boolean isRecorrente(){
		return EnumTipoProgramacao.RECORRENTE.equals(this.programacao.getTipo());
	}

	public EnumModulo getModulo() {
		return modulo;
	}

	public List<Atividade> getAtividadesDaProgramacao() {
		return atividadesDaProgramacao;
	}

	public void setAtividadesDaProgramacao(List<Atividade> atividadesDaProgramacao) {
		this.atividadesDaProgramacao = atividadesDaProgramacao;
	}
}
