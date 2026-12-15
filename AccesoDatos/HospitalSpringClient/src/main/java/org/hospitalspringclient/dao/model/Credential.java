package org.hospitalspringclient.dao.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@Entity
@Table(name = "user_login", schema = "alejandroherrero_hospital")
public class Credential {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int userId;

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "patient_id", insertable = false, updatable = false)
    private Integer patientId;

    @Column(name = "doctor_id")
    private Integer doctorId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Patient patient;

    public Credential(int userId, String username, String password, Integer patientId, Integer doctorId) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.patientId = patientId;
        this.doctorId = doctorId;
    }


}
