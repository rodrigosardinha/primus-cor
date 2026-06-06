package br.gov.rio.cor.primus.infra;

import br.gov.rio.cor.primus.dominio.*;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumModulo;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumTipoAcesso;
import br.gov.rio.cor.primus.dominio.controledeacesso.EnumTipoGrupoPermissao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Named("factoryEnum")
@ApplicationScoped
public class FactoryEnum {

    public List<EnumCriticidade> getEnumCriticidadeAtividade() {
        return Arrays.asList(EnumCriticidade.values());
    }

    public List<EnumStatusAtividade> getEnumStatusAtividade() {
    	List<EnumStatusAtividade> status = new ArrayList<EnumStatusAtividade>();
    	// Arrays.asList(EnumStatusAtividade.values());
    	
    	for(EnumStatusAtividade s:EnumStatusAtividade.values()){
    		if(s.equals(EnumStatusAtividade.EM_ANDAMENTO)) {
    			/*Não aparecer mais "Em andamento" */
    			continue;
    		}
    		status.add(s);
    	}

        return status; 
    }

    public List<EnumCriticidade> getEnumCriticidade() {
        return Arrays.asList(EnumCriticidade.values());
    }

    public List<EnumTipoDemanda> getEnumTipoDemanda() {
        return Arrays.asList(EnumTipoDemanda.values());
    }

    public List<EnumStatusDemanda> getEnumStatusDemanda() {
        return Arrays.asList(EnumStatusDemanda.values());
    }

    public List<EnumPerfil> getEnumPerfil() {
        return Arrays.asList(EnumPerfil.values());
    }

    public List<EnumDiasDaSemana> getEnumDiasDaSemana() {
        return Arrays.asList(EnumDiasDaSemana.values());
    }

    public List<EnumTempoNotificacao> getEnumTempoNotificacao() {
        return Arrays.asList(EnumTempoNotificacao.values());
    }

    public List<EnumTipo> getEnumTipo() {
        return Arrays.asList(EnumTipo.values());
    }

	public List<EnumLogOperacao> getEnumLogOperacoes(){
		return Arrays.asList( EnumLogOperacao.values());
	}

	public List<EnumTipoProgramacao> getEnumTipoProgramacao(){
		return Arrays.asList( EnumTipoProgramacao.values());
	}
	
	public List<EnumModulo> getEnumModulosDeSistema(){
		List<EnumModulo> modulos = new ArrayList<EnumModulo>();
		for(EnumModulo m:Arrays.asList( EnumModulo.values()) ){
			if(m.isSistema()){
				modulos.add(m);
			}
		}
		return modulos;
	}
	
	public List<EnumModulo> getEnumModulosDeWorkspace(){
		List<EnumModulo> modulos = new ArrayList<EnumModulo>();
		for(EnumModulo m:Arrays.asList( EnumModulo.values()) ){
			if(!m.isSistema()){
				modulos.add(m);
			}
		}
		return modulos;
	}
	
	public List<EnumTipoAcesso> getEnumTipoAcessos(){
		return Arrays.asList( EnumTipoAcesso.values());
	}
	
	public List<EnumTipoGrupoPermissao> getEnumTipoGrupoPermissao(){
		return Arrays.asList( EnumTipoGrupoPermissao.values());
	}

}
