package com.ecommerce.sb_ecomm.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @NotBlank
    @Size(max = 20)
    private String userName;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @Size(max = 20)
    private String password;
    public User(String userName,String email,String password){
        this.email=email;
        this.password=password;
        this.userName=userName;
    }

    @Getter
    @Setter
    @ManyToMany(cascade = {CascadeType.PERSIST,CascadeType.MERGE},
    fetch = FetchType.EAGER
    )
    @JoinTable(name = "user_role",joinColumns = @JoinColumn(name = "user_Id"),
    inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role>roles=new HashSet<>();
}
