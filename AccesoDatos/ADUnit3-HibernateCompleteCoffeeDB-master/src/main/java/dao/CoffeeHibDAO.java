package dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import lombok.extern.log4j.Log4j2;
import model.Coffee;
import model.EncriptedCode;

import java.util.List;

@Log4j2
@ApplicationScoped
public class CoffeeHibDAO {
    private final JPAUtil jpautil;
    private EntityManager em;

    @Inject
    public CoffeeHibDAO(JPAUtil hu) {
        this.jpautil = hu;
    }

    //Check @ToString.Exclude in Encriptedcode & Supplier to avoid infinite recursion when printing Coffee
        public List<Coffee> getAll() {
        List<Coffee> list;
        try {
            em = jpautil.getEntityManager();
            list = em.createQuery("from Coffee", Coffee.class).getResultList();
        } finally {
            if (em != null) em.close();
        }

        return list;
    }

    private Coffee get(int id) {
        Coffee coffee;
        em = jpautil.getEntityManager();
        try {
            coffee = em.find(Coffee.class, id);
        } finally {
            if (em != null) em.close();
        }
        return coffee;
    }

    public Coffee getByName(String name) {
        Coffee coffee;
        em = jpautil.getEntityManager();
        try {
//            coffee = em
//                    .createNamedQuery("hql_get_coffee_by_name", Coffee.class)
//                    .setParameter("name", name)
//                    .getSingleResult();

//If name is duplicated, returns the first occurrence
            coffee = em
                    .createNamedQuery("hql_get_coffee_by_name", Coffee.class)
                    .setParameter("name", name)
                    .getResultList().get(0);
        } finally {
            if (em != null) em.close();
        }

        return coffee;
    }

    //Check cascade.PERSIST in Coffee to add a new EncriptedCode and/or Supplier when adding a new coffee
    public void add(Coffee coffee) {

        em = jpautil.getEntityManager();
        EntityTransaction tx = null;

        try {
            tx = em.getTransaction();
            tx.begin();
            EncriptedCode ec = coffee.getEncriptedcode();
            ec.setCoffee(coffee);
            em.persist(coffee);
            tx.commit();
        }catch (PersistenceException pe) {
            if (tx != null && tx.isActive()) tx.rollback();
            System.err.println("PersistenceException: " + pe.getMessage());
        }   catch (Exception e) {
                if (tx != null && tx.isActive()) tx.rollback();
                     log.error("Undefined error", e);
        } finally {
            if (em != null) em.close();
        }
    }

    //Check cascade.REMOVE in Coffee to delete the EncriptedCode and/or Supplier when deleting a coffee
    public void delete(Coffee coffee) {
        em = jpautil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            //Reattach the object before removing
            em.remove(em.merge(coffee));
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();

        } finally {
            if (em != null) em.close();
        }
    }
}
