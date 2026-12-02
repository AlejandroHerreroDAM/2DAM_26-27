package dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import model.Supplier;

import java.util.List;

@ApplicationScoped
public class SupplierHibDAO {
    private JPAUtil hu;
    private EntityManager em;

    @Inject
    public SupplierHibDAO(JPAUtil hu) {
        this.hu = hu;
    }

    public List<Supplier> getAll() {
        List<Supplier> list;
        try {
            em = hu.getEntityManager();
            list = em
                    .createNamedQuery("HQL_GET_ALL_SUPPLIERS", Supplier.class)
                    .getResultList();

            // To fetch the list of coffees
            // list.forEach(e -> System.out.println("This is a list"+e.getCoffees()));
             list.forEach(e -> e.getCoffees().size());
        } finally {
            em.close();
        }

        return list;
    }

    //Can also be done with queries - See Coffee
    public Supplier get(int id) {
        Supplier s = null;

        em = hu.getEntityManager();

        try {
            //Using JPA
             s = em.find(Supplier.class,id);

            // Using Hibernate: Hibernate session uses get instead of find
//            Session session = em.unwrap(Session.class);
//            s = session.get(Supplier.class, id);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
        }
        return s;
    }


    public void add(Supplier supp) {
        em = hu.getEntityManager();
        EntityTransaction tx = null;
        tx = em.getTransaction();
        tx.begin();

        try {

            em.persist(supp);
            tx.commit();
            System.out.println(supp.getId());
        } catch (Exception e) {
            if ( tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
        }
    }


    public void delete(Supplier supp) {
        em = hu.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            //Reattach the object before removing
            em.remove(em.merge(supp));
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            if (e.getCause() instanceof PersistenceException)  //Supplier has some coffees
                System.out.println("Supplier has coffees");
                // TODO: Ask the user if delete anyway...

            else
                e.printStackTrace();
        } finally {
            if (em != null) em.close();
        }
    }

    public void update(Supplier supp) {
        em = hu.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            em.merge(supp);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
        }
    }
}
