package br.gov.rio.cor.primus.recursos.repositorios;


import br.gov.rio.cor.primus.dominio.Comentario;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todosOsComentarios")
@RequestScoped
public class TodosOsComentarios {

    @PersistenceContext
    EntityManager entityManager;
    
    @Resource
    UserTransaction transaction;

    public Comentario obterPorId(Long id) {
        return (Comentario) entityManager.createQuery("select c from Comentario c where c.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public boolean colocar(Comentario comentario) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (comentario.getId() != null) {
                comentario = entityManager.merge(comentario);
            }//if
            entityManager.persist(comentario);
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
