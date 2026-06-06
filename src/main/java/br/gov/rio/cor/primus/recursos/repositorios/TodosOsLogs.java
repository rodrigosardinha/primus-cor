package br.gov.rio.cor.primus.recursos.repositorios;


import br.gov.rio.cor.primus.dominio.EnumLogOperacao;
import br.gov.rio.cor.primus.dominio.Log;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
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

@Named("todosOsLogs")
@RequestScoped
public class TodosOsLogs {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public Log obterPorId(Long id) {
        return (Log) entityManager.createQuery("select l from Log l where l.id = :id ")
                .setParameter("id", id).getSingleResult();
    }
    
    @SuppressWarnings("unchecked")
	public List<Log> obterTodos(Date inicio, Date fim,EnumLogOperacao operacao, String contendo) {

    	List<Log> logs= new ArrayList<Log>();
    	StringBuilder sql = new StringBuilder();
    	sql.append( "SELECT l FROM Log l where l.dataHora between :inicio and :fim");
    	
    	if(operacao != null) {
    		sql.append(" and l.operacao = :operacao");
    	}
    	
    	if(contendo != null) {
    		sql.append(" and l.dados like :contendo");
    	}
    	sql.append(" order by l.dataHora desc");

    	Query query = entityManager.createQuery(sql.toString());
    	query.setParameter("inicio", inicio);
    	query.setParameter("fim", fim);

    	if(operacao != null) {
    		query.setParameter("operacao", operacao);
    	}
    	
    	if(contendo != null) {
    		query.setParameter("contendo", "%"+contendo.trim()+"%");
    	}

    	logs.addAll(query.getResultList());
    	
        return logs;
    }


    public boolean colocar(Log log) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (log.getId() != null) {
                log = entityManager.merge(log);
            }//if
            entityManager.persist(log);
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

}
