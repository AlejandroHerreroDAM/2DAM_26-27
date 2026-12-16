package org.hospitalspringclient.dao.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "doctors", schema = "alejandroherrero_hospital")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "doctor_id")
    private int doctorId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "specialization", unique = true, length = 100)
    private String specialization;

    @Column(name = "phone", length = 20)
    private String phone;
}
