package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.*;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.transaction.UserTransaction;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todasAsDemandas")
@RequestScoped
public class TodasAsDemandas {

    @PersistenceContext
    EntityManager entityManager;

    @Resource
    UserTransaction transaction;

    @Inject
	TodosOsWorkspaces todosOsWorkspaces;

    @SuppressWarnings("unchecked")
	public List<Demanda> obterTodas() {
        return (List<Demanda>) entityManager.createQuery("select d from Demanda d ").getResultList();
    }

    @SuppressWarnings("unchecked")
	public List<Demanda> obterTodasDesc(Workspace workspace) {
        return (List<Demanda>) entityManager.createQuery("select d from Demanda d where d.workspace = :workspace ORDER BY d.inicio DESC").setParameter("workspace", workspace).getResultList();
    }

    @SuppressWarnings("unchecked")
	public List<Demanda> obterTodasDesc(Workspace workspace, Date inicio, Date fim, Orgao responsavel) {
        //return (List<Demanda>) entityManager.createQuery("select d from Demanda d where d.workspace = :workspace ORDER BY d.inicio DESC").setParameter("workspace", workspace).getResultList();

    	List<Demanda> demandas = new ArrayList<Demanda>();
    	StringBuilder sql = new StringBuilder();
    	sql.append( "SELECT d FROM Demanda d WHERE 1=1 ");

    	if(responsavel != null ){
    		sql.append(" and d.origem = :responsavel");
    	}

    	if(workspace != null && workspace.getId() != null) {
    		sql.append(" and d.workspace = :workspace");
    	}

    	if(inicio != null ){
    		sql.append(" and d.inicio >= :inicio");
    	}

    	if(fim != null ){
    		sql.append(" and d.inicio <= :fim");
    	}

    	sql.append(" ORDER BY d.inicio DESC ");

    	Query query = entityManager.createQuery(sql.toString());

    	if(responsavel != null ){
    		query.setParameter("responsavel", responsavel);
    	}

    	if(workspace != null && workspace.getId() != null){
    		query.setParameter("workspace", workspace);
    	}

    	if(inicio != null) {
    		query.setParameter("inicio", inicio);
    	}

    	if(fim != null) {
    		query.setParameter("fim", fim);
    	}

    	demandas.addAll(query.getResultList());

        return demandas;


    }


    @SuppressWarnings("unchecked")
	public List<Demanda> obterTodasDoPeriodo(Workspace workspace, Date inicio, Date fim) {
        return (List<Demanda>) entityManager.createQuery("select d from Demanda d where d.workspace = :workspace and d.inicio >= :inicio and d.inicio <= :fim ORDER BY d.inicio")
                .setParameter("workspace", workspace)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim).getResultList();
    }

	@SuppressWarnings("unchecked")
	public List<Demanda> obterTodasDoWorkspaceNoPeriodo(Long workspaceId, Date inicio, Date fim) {

		Workspace workspace = todosOsWorkspaces.obterPorId(workspaceId);

		return (List<Demanda>) entityManager.createQuery("select d from Demanda d left join fetch d.envolvidos e where d.workspace = :workspace and d.inicio >= :inicio and d.inicio <= :fim ORDER BY d.inicio")
				.setParameter("workspace", workspace)
				.setParameter("inicio", inicio)
				.setParameter("fim", fim).getResultList();
	}

    @SuppressWarnings("unchecked")
	public List<Demanda> obterTodas(Date inicio, Date fim, Orgao responsavel, Workspace workspace, EnumCriticidade criticidade, EnumStatusDemanda status, Regiao regiao, List<Label> labels) {

    	/* 
    	 * TODO implementar filtro por inicio, fim e labels
    	 * 
    	 */

    	List<Demanda> demandas = new ArrayList<Demanda>();
    	StringBuilder sql = new StringBuilder();
    	sql.append( "SELECT d FROM Demanda d WHERE 1=1 ");

    	if(responsavel != null ){
    		sql.append(" and d.origem = :responsavel");
    	}

    	if(criticidade != null) {
    		sql.append(" and d.criticidade = :criticidade");
    	}

    	if(status != null) {
    		sql.append(" and d.status = :status");
    	}

    	if(workspace != null && workspace.getId() != null) {
    		sql.append(" and d.workspace = :workspace");
    	}

    	if(regiao != null) {
    		sql.append(" and d.regiao = :regiao");
    	}

    	if(inicio != null ){
    		sql.append(" and d.inicio >= :inicio");
    	}

    	if(fim != null ){
    		sql.append(" and d.inicio <= :fim");
    	}

    	Query query = entityManager.createQuery(sql.toString());

    	if(responsavel != null ){
    		query.setParameter("responsavel", responsavel);
    	}

    	if(criticidade != null) {
    		query.setParameter("criticidade", criticidade);
    	}

    	if(status != null ){
    		query.setParameter("status", status);
    	}

    	if(workspace != null && workspace.getId() != null){
    		query.setParameter("workspace", workspace);
    	}

    	if(regiao != null) {
    		query.setParameter("regiao", regiao);
    	}

    	if(inicio != null) {
    		query.setParameter("inicio", inicio);
    	}

    	if(fim != null) {
    		query.setParameter("fim", fim);
    	}

    	demandas.addAll(query.getResultList());

        return demandas;
    }

    @SuppressWarnings("unchecked")
	public List<Demanda> obterTodasMonitoramento(Date inicio, Date fim, Orgao responsavel, Workspace workspace, EnumCriticidade criticidade, EnumStatusDemanda status, List<Regiao> regioes, List<Label> labels) {
    	
    	/* 
    	 * TODO implementar filtro por inicio, fim e labels
    	 * 
    	 */

    	List<Demanda> demandas = new ArrayList<Demanda>();
    	StringBuilder sql = new StringBuilder();
    	sql.append( "SELECT distinct d FROM Demanda d left join fetch d.comentarios left join fetch d.arquivos WHERE 1=1 ");

    	if(responsavel != null ){
    		sql.append(" and d.origem = :responsavel");
    	}

    	if(criticidade != null) {
    		sql.append(" and d.criticidade = :criticidade");
    	}

    	if(status != null) {
    		sql.append(" and d.status = :status");
    	}

    	if(workspace != null && workspace.getId() != null) {
    		sql.append(" and d.workspace = :workspace");
    	}

    	if(regioes != null && regioes.size() >0) {
    		sql.append(" and d.regiao.id in :ids");
    	}

    	if(inicio != null ){
    		sql.append(" and d.inicio >= :inicio");
    	}

    	if(fim != null ){
    		sql.append(" and d.inicio <= :fim");
    	}

    	Query query = entityManager.createQuery(sql.toString());

    	if(responsavel != null ){
    		query.setParameter("responsavel", responsavel);
    	}

    	if(criticidade != null) {
    		query.setParameter("criticidade", criticidade);
    	}

    	if(status != null ){
    		query.setParameter("status", status);
    	}

    	if(workspace != null && workspace.getId() != null){
    		query.setParameter("workspace", workspace);
    	}

    	if(regioes != null && regioes.size() >0) {
    		List<Long> ids = new ArrayList<Long>();
    		for(Regiao r:regioes){
    			ids.add(r.getId());
    		}
    		query.setParameter("ids", ids);
    	}

    	if(inicio != null) {
    		query.setParameter("inicio", inicio);
    	}

    	if(fim != null) {
    		query.setParameter("fim", fim);
    	}

    	demandas.addAll(query.getResultList());

        return demandas;
    }

	@SuppressWarnings("unchecked")
	public List<Demanda> obterTodasParaConsulta(Date inicio, Date fim, Orgao responsavel, Workspace workspace, EnumStatusDemanda status, List<Regiao> regioes) {

		List<Demanda> demandas = new ArrayList<Demanda>();
		StringBuilder sql = new StringBuilder();
		sql.append( "SELECT distinct d FROM Demanda d WHERE 1=1 ");

		if(responsavel != null ){
			sql.append(" and d.origem = :responsavel");
		}

		if(status != null) {
			sql.append(" and d.status = :status");
		}

		if(workspace != null && workspace.getId() != null) {
			sql.append(" and d.workspace = :workspace");
		}

		if(regioes != null && regioes.size() >0) {
			sql.append(" and d.regiao.id in :ids");
		}

		if(inicio != null ){
			sql.append(" and d.inicio >= :inicio");
		}

		if(fim != null ){
			sql.append(" and d.inicio <= :fim");
		}

		Query query = entityManager.createQuery(sql.toString());

		if(responsavel != null ){
			query.setParameter("responsavel", responsavel);
		}

		if(status != null ){
			query.setParameter("status", status);
		}

		if(workspace != null && workspace.getId() != null){
			query.setParameter("workspace", workspace);
		}

		if(regioes != null && regioes.size() >0) {
			List<Long> ids = new ArrayList<Long>();
			for(Regiao r:regioes){
				ids.add(r.getId());
			}
			query.setParameter("ids", ids);
		}

		if(inicio != null) {
			query.setParameter("inicio", inicio);
		}

		if(fim != null) {
			query.setParameter("fim", fim);
		}

		demandas.addAll(query.getResultList());

		return demandas;
	}

    public Demanda obterPorId(Long id) {
        try {
            return (Demanda) entityManager.createQuery("select d from Demanda d left join fetch d.envolvidos left join fetch d.labels left join fetch d.comentarios left join fetch d.arquivos left join fetch d.links where d.id = :id ")
                    .setParameter("id", id).getSingleResult();
        } catch (Exception e) {
            return new Demanda();
        }//try
    }

    public Demanda obterEnvolvidos(Demanda demanda) {
        return (Demanda) entityManager.createQuery("select d from Demanda d left join fetch d.envolvidos where d = :demanda").setParameter("demanda", demanda).getSingleResult();
    }


    public boolean colocar(Demanda demanda) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (demanda.getId() != null) {
                demanda = entityManager.merge(demanda);
            }//if
            entityManager.persist(demanda);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
            return false;
        }//try
        return true;
    }

    public void remover(Demanda demanda) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (demanda.getId() != null) {
                demanda = entityManager.merge(demanda);
            }//if
            entityManager.remove(demanda);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
            }//try
        }//try
    }

    @SuppressWarnings("unchecked")
	public List<Demanda> buscarPorPalavraChave(Date inicio, Date fim, String palavraChave, Workspace workspace){
    	String[] palavras = palavraChave.split(",");
        StringBuilder sql = new StringBuilder();
        sql.append("select distinct d from Demanda d left join fetch d.comentarios c where d.workspace = :workspace and d.inicio between :inicio and :fim ");
        if(palavras.length > 0){
	        sql.append(" and ( ");
	        for(int x=0; x<palavras.length;x++){
	        	if(x > 0){
	        		sql.append(" and ");
	        	}
	        	sql.append("( d.descricao like '%"+palavras[x].trim()+"%'");
	        	sql.append(" or c.texto like '%"+palavras[x].trim()+"%') ");
	        }
	        sql.append(" )");
        }
        Query q = entityManager.createQuery(sql.toString());

        return (List<Demanda>) q.setParameter("inicio", inicio).setParameter("fim", fim).setParameter("workspace", workspace).getResultList();

    }

	public Demanda obterPorWorkspaceChaveEstrangeira(Workspace workspace, String fk) {
		try {
			return (Demanda) entityManager.createQuery("select d from Demanda d left join fetch d.envolvidos where d.workspace = :workspace and d.chaveEstrangeira = :fk ")
					.setParameter("workspace", workspace).setParameter("fk", fk).getSingleResult();
		} catch (Exception e) {
			System.out.println(e.getMessage());
			return null;
		}
	}
}
