package model;

import jakarta.persistence.*;
import lombok.*;

@Data
@NoArgsConstructor
@Entity
@Table(name = "encriptedcodes", schema = "coffeedbhib26", uniqueConstraints = {@UniqueConstraint(name = "id_coffee",
        columnNames = {"id_coffee"})})
public class EncriptedCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_encrypted", nullable = false)
    private Integer id;

    @Column(name = "code", nullable = false, length = 200)
    private String code;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_coffee", nullable = false)
    private Coffee coffee;

    public EncriptedCode(String code) {
        this.code = code;
    }
}