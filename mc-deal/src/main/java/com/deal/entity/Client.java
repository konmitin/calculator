package com.deal.entity;

import com.deal.dto.PassportDto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "client")
@Getter
@Setter
public class Client {
    @Id
    @Column(name = "client_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;
    public String firstName;
    public String lastName;
    public String middleName;
    public LocalDate birthDate;
    public String email;
    @JdbcTypeCode(SqlTypes.JSON)
    private PassportDto passport;
}
