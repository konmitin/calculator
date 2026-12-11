package com.deal.entity;

import com.deal.dto.PassportDto;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "client")
public class Client {
    @Id
    @Column(name = "client_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    public String firstName;
    public String lastName;
    public String middleName;

    public LocalDate birthDate;

    public String email;

    @JdbcTypeCode(SqlTypes.JSON)
    public PassportDto passport;

}
