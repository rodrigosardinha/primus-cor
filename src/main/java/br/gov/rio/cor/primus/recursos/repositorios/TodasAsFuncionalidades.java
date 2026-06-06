package br.gov.rio.cor.primus.recursos.repositorios;

import br.gov.rio.cor.primus.dominio.Funcionalidade;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todasAsFuncionalidades")
@RequestScoped
public class TodasAsFuncionalidades {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public List<Funcionalidade> obterTodas() {
        return (List<Funcionalidade>) entityManager.createQuery("select f from Funcionalidade f ").getResultList();
    }

    public Funcionalidade obterPorId(Long id) {
        return (Funcionalidade) entityManager.createQuery("select f from Funcionalidade f where f.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public Funcionalidade obterPorDescricao(String descricao) {
        return (Funcionalidade) entityManager.createQuery("select f from Funcionalidade f where f.descricao = :descricao ")
                .setParameter("descricao", descricao).getSingleResult();
    }

    public void colocar(Funcionalidade funcionalidade) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (funcionalidade.getId() != null) {
                funcionalidade = entityManager.merge(funcionalidade);
            }//if
            entityManager.persist(funcionalidade);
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

    public void remover(Funcionalidade funcionalidade) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (funcionalidade.getId() != null) {
                funcionalidade = entityManager.merge(funcionalidade);
            }//if
            entityManager.remove(funcionalidade);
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
