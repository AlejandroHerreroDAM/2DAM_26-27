package model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@Entity
@Table(name = "coffees", schema = "coffeedbhib26", indexes = {@Index(name = "SUPP_ID",
        columnList = "SUPP_ID")})

@NamedQueries({@NamedQuery(name = "hql_get_coffee_by_name",
        query = "from Coffee where cofName= :name")})

public class Coffee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COF_ID", nullable = false)
    private Integer id;

    @Column(name = "COF_NAME", length = 32)
    private String cofName;

    @EqualsAndHashCode.Exclude  //Otherwise, avoid @Data and use @Getter and @Setter
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SUPP_ID", nullable = false)
    private Supplier supp;

    @Column(name = "PRICE", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "SALES", nullable = false)
    private Integer sales;

    @Column(name = "TOTAL", nullable = false)
    private Integer total;


    @OneToOne(mappedBy = "coffee", cascade = CascadeType.PERSIST)
    private EncriptedCode encriptedcode;

    public Coffee(String cofName, Supplier supp, BigDecimal price, Integer sales, Integer total, EncriptedCode encriptedcode) {
        this.cofName = cofName;
        this.supp = supp;
        this.price = price;
        this.sales = sales;
        this.total = total;
        this.encriptedcode = encriptedcode;
    }
    @ToString.Include(name = "supplierId")
    private Integer getSupplierId() {
        return supp != null ? supp.getId() : null;
    }
    }