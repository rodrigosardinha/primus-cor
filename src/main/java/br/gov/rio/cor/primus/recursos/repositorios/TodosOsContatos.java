package br.gov.rio.cor.primus.recursos.repositorios;


import br.gov.rio.cor.primus.dominio.Contato;
import br.gov.rio.cor.primus.dominio.Orgao;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.transaction.UserTransaction;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("todosOsContatos")
@RequestScoped
public class TodosOsContatos {

    @PersistenceContext
    EntityManager entityManager;

    @Resource
    UserTransaction transaction;

    public List<Contato> obterTodos() {
        return (List<Contato>) entityManager.createQuery("select c from Contato c order by c.nome").getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Contato> obterTodos(Orgao orgao) {
        /** Obter todos com do orgão passado **/

        StringBuilder sql = new StringBuilder();

        sql.append("select c from Contato c ");

        if (orgao != null) {
            sql.append(" where c.orgao = :orgao ");
        }

        sql.append("order by c.nome");

        Query query = entityManager.createQuery(sql.toString());

        if (orgao != null) {
            query.setParameter("orgao", orgao);
        }

        List<Contato> contatos = new ArrayList<Contato>();

        contatos.addAll(query.getResultList());

        return contatos ;
    }

    @SuppressWarnings("unchecked")
    public List<Contato> obterTodosSimilares(String nome, Orgao orgao) {

        StringBuilder sql = new StringBuilder();

        sql.append("select c from Contato c where c.nome like :nome ");

        if (orgao != null) {
            sql.append(" and c.orgao = :orgao");
        }

        sql.append(" order by c.nome ");

        Query query = entityManager.createQuery(sql.toString());

        query.setParameter("nome", '%' + nome + '%');

        if (orgao != null) {
            query.setParameter("orgao", orgao);
        }

        return (List<Contato>) query.getResultList();
    }

    public Contato obterPorId(Long id) {
        return (Contato) entityManager.createQuery("select c from Contato c where c.id = :id ")
                .setParameter("id", id).getSingleResult();
    }

    public boolean colocar(Contato contato) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (contato.getId() != null) {
                contato = entityManager.merge(contato);
            }//if
            entityManager.persist(contato);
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

    public boolean remover(Contato contato) {
        try {
            transaction.begin();
            entityManager.joinTransaction();
            if (contato.getId() != null) {
                contato = entityManager.merge(contato);
            }//if
            entityManager.remove(contato);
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
