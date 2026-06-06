package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.Instalacao;
import br.gov.rio.cor.primus.dominio.Regiao;
import br.gov.rio.cor.primus.dominio.Workspace;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.transaction.UserTransaction;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todasAsInstalacoes")
@RequestScoped
public class TodasAsInstalacoes {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;
    
    public List<Instalacao> obterTodas() {
        return (List<Instalacao>) entityManager.createQuery("select i from Instalacao i order by i.descricao").getResultList();
    }
    
    /**
     * Lista as instalações do workspace selecionado e também as que não estão vinculadas a 
     * nenhum workspace
     */
    public List<Instalacao> obterTodasDoWorkspace(Workspace workspace) {
        return (List<Instalacao>) entityManager.createQuery("select i from Instalacao i where (i.workspace is null) or (i.workspace = :workspace) order by i.descricao").setParameter("workspace", workspace).getResultList();
    }
    
    public Instalacao obterPorId(Long id) {
        return (Instalacao) entityManager.createQuery("select i from Instalacao i where i.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public List<Instalacao> obterTodasDaRegiao(Regiao regiao) {
        List<Long> ids = new ArrayList<Long>();

        Query qry = entityManager.createNamedQuery("qryRegiaoInstalacao").setParameter("regiao", regiao);
        
        List<Object> respostaQry = qry.getResultList();

        for (Object o: respostaQry) {
            ids.add( ((BigInteger)o).longValue());
        }//for
            
        if (ids.isEmpty()) {
            return new ArrayList<Instalacao>();
        } else {
            return (List<Instalacao>) entityManager.createQuery("select i from Instalacao i where i.id in (:ids)").setParameter("ids", ids).getResultList();
        }//if
        
    }

    public boolean colocar(Instalacao instalacao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (instalacao.getId() != null) {
            	instalacao = entityManager.merge(instalacao);
            }//if
            entityManager.persist(instalacao);
            entityManager.flush();
            transaction.commit();
        } catch (Exception e) {
            try {
                transaction.rollback();
                return false;
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, ex.getMessage());
                return false;
            }//try
        }//try
        return true;
    }

    public void remover(Instalacao instalacao) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (instalacao.getId() != null) {
            	instalacao = entityManager.merge(instalacao);
            }//if
            entityManager.remove(instalacao);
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
}
