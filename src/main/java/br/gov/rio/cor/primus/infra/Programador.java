package br.gov.rio.cor.primus.infra;

import br.gov.rio.cor.primus.dominio.Atividade;
import br.gov.rio.cor.primus.dominio.EnumDiasDaSemana;
import br.gov.rio.cor.primus.dominio.Programacao;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsAtividades;
import br.gov.rio.cor.primus.recursos.repositorios.TodasAsProgramacoes;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@Named("programador")
@SessionScoped
public class Programador implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6403734245310553957L;
	
	@Inject
	private TodasAsProgramacoes todasAsProgramacoes;
	
	@Inject
	private TodasAsAtividades todasAsAtividades;

	public void gerarAtividades(){
		/*
		 * Gerando atividade sempre do próximo dia
		 * 
		 * */
		List<Programacao> programacoes = new ArrayList<Programacao>();
		List<Atividade> atividades = new ArrayList<Atividade>();
		Calendar inicio = Calendar.getInstance();
		Calendar fim = Calendar.getInstance();
		
		inicio.add(Calendar.DAY_OF_YEAR, 1);
		fim.add(Calendar.DAY_OF_YEAR, 1);
		
		inicio.set(Calendar.HOUR_OF_DAY, 0);
		inicio.set(Calendar.MINUTE, 0);
		inicio.set(Calendar.SECOND, 0);
		
		fim.set(Calendar.HOUR_OF_DAY, 23);
		fim.set(Calendar.MINUTE, 59);
		fim.set(Calendar.SECOND, 59);
		
		programacoes.addAll(todasAsProgramacoes.obterTodasDoPeriodo(inicio.getTime(), fim.getTime()));
		atividades.addAll(todasAsAtividades.obterTodas(inicio.getTime(), fim.getTime(), null, null, null, null, null, null, null));
		
		for(Programacao p:programacoes){
			if(!confereDiaDaSemana(p.getDiasDaSemana(),inicio.get(Calendar.DAY_OF_WEEK))){
				continue;
			}
			for(Atividade a:p.getAtividades()){
				if(!buscaAtividade(a, atividades)){
					criarAtividade(a,p,inicio);
				}
			}
		}
	}
	
	private boolean confereDiaDaSemana(List<EnumDiasDaSemana> diasDaSemana, Integer dayOfWeek){
		for(EnumDiasDaSemana dia:diasDaSemana){
			if(dia.getDayOfWeek() == dayOfWeek){
				return true;
			}
		}
		return false;
	}
	
	private boolean buscaAtividade(Atividade alvo, List<Atividade> atividades){
		for(Atividade a:atividades){
			if(alvo.getId().equals(a.getAtividadeOrigem())){
				return true;
			}
		}
		return false;
	}
	
	private void criarAtividade(Atividade a, Programacao p, Calendar inicio){
		try {
			Atividade atividade = (Atividade) todasAsAtividades.obterPorId(a.getId()).clone();
			atividade.setId(null);
			atividade.setWorkspace(p.getWorkspace());
			atividade.setAtividadeOrigem(a.getId());
			/*Ajustando a data*/
			Calendar data = Calendar.getInstance();
			data.setTime(atividade.getInicio());
			data.set(Calendar.YEAR, inicio.get(Calendar.YEAR));
			data.set(Calendar.MONTH, inicio.get(Calendar.MONTH));
			data.set(Calendar.DAY_OF_YEAR, inicio.get(Calendar.DAY_OF_YEAR));

			atividade.setInicio(data.getTime());

			if(atividade.getFim() != null){
				data.setTime(atividade.getFim());
				data.set(Calendar.YEAR, inicio.get(Calendar.YEAR));
				data.set(Calendar.MONTH, inicio.get(Calendar.MONTH));
				data.set(Calendar.DAY_OF_YEAR, inicio.get(Calendar.DAY_OF_YEAR));
				atividade.setFim(data.getTime());
			}

			todasAsAtividades.colocar(atividade);

		} catch (CloneNotSupportedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
