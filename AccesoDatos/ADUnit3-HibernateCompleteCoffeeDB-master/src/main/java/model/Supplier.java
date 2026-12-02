package model;

import jakarta.persistence.*;
import lombok.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@Entity
@Table(name = "suppliers", schema = "coffeedbhib26")

@NamedQueries({@NamedQuery(name = "HQL_GET_ALL_SUPPLIERS",
        query = "from Supplier")})

public class Supplier {
    @Id
    @Column(name = "SUPP_ID", nullable = false)
    private Integer id;

    @Column(name = "SUPP_NAME", length = 40)
    private String suppName;

    @Column(name = "STREET", length = 40)
    private String street;

    @Column(name = "TOWN", length = 20)
    private String town;

    @Column(name = "COUNTRY", length = 2)
    private String country;

    @Column(name = "PCODE", length = 5)
    private String pcode;


    @OneToMany(mappedBy = "supp")
    private Set<Coffee> coffees = new LinkedHashSet<>();


    public Supplier(int i) {
        this.id = i;
    }

    public Supplier(int i, String bla, String bla1, String bl) {
        this.id = i;
        this.suppName = bla;
        this.street = bla1;
        this.town = bl;
    }
}