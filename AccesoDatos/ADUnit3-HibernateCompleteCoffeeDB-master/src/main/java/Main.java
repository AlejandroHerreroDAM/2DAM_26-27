import dao.CoffeeHibDAO;
import dao.SupplierHibDAO;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import model.Coffee;
import model.EncriptedCode;
import model.Supplier;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    public static void main(final String[] args) {

        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            CoffeeHibDAO cdao = container.select(CoffeeHibDAO.class).get();
            SupplierHibDAO sdao = container.select(SupplierHibDAO.class).get();

//List coffees
            List<Coffee> listCoffees;
            listCoffees = cdao.getAll();
            System.out.println("List of coffees: ");
            listCoffees.forEach((c) -> {
                System.out.println(c);
            });


//---------One to one relationship

// Add coffee - Supplier must exist. Encripted code is created when adding a new coffee because of cascade.PERSIST in Coffee
//        Supplier s= sdao.get(49);
//        Encriptedcode ec = new Encriptedcode("Code1");
//        Coffee newCoffee= new Coffee("coffNew", s, new BigDecimal(30),50, 4000, ec);
//        cdao.add(newCoffee);

//Delete coffee: EncriptedCode is deleted when deleting a coffee because of cascade.REMOVE in Coffee
//           Coffee c= cdao.getByName("coffNew");
//           System.out.println("Deleting Coffee: "+c);
//          cdao.delete(c);





// ---------Many to one relationship

//Add coffee: If the supplier does not exist, an exception is thrown. If cascade.PERSIST, the new supplier is added
//            Supplier s= new Supplier(102);  //Just for testing, empty supplier with id=102.
//            Encriptedcode ec = new Encriptedcode("Code2");
//            Coffee newCoffee= new Coffee("coffNew", s, new BigDecimal(30),50, 4000, ec);
//            cdao.add(newCoffee);

//Delete: When deleting a coffee, the supplier is not deleted. If cascade.REMOVE, the supplier would be deleted if no other references to it exist.
//            cdao.delete(cdao.getByName("coffNew"));


// ---------One to many relationship

// List suppliers (Exclude Supplier from coffee @ToString method)
//        List<Supplier> listSuppliers;
//        listSuppliers = sdao.getAll();
//        System.out.println("List of suppliers: ");
//        listSuppliers.forEach((s) -> {
//            System.out.println(s);
//        });

            //ADD: Add a supplier
//        Supplier s= new Supplier(53, "bla", "bla", "bl");
//        sdao.add(s);

            //REMOVE: Delete a supplier. If coffees, ask the user --Avoid Cascade.REMOVE
        sdao.delete(sdao.get(101));
        }
    }
}