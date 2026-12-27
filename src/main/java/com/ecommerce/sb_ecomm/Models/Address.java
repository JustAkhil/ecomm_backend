package com.ecommerce.sb_ecomm.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @NotBlank
    @Size(min = 5,message = "Street name must bw atleast 5 character")
    private String street;

    @NotBlank
    @Size(min = 5,message = "Building name must be atleast 5 character")
    private String buildingName;

    @NotBlank
    @Size(min = 3,message = "Building name must be atleast 3 character")
    private String city;

    @NotBlank
    @Size(min = 2,message = "State name must be atleast 2 character")
    private String state;

    @NotBlank
    @Size(min = 2,message = "country name must be atleast 2 character")
    private String country;

    @NotBlank
    @Size(min = 6,message = "Pincode name must be atleast 6 character")
    private String pincode;

    @ToString.Exclude
    @ManyToMany(mappedBy = "addresses")
    private List<User>users=new ArrayList<>();

    public Address(Long addressId, String buildingName, String city, String country, String pincode, String state, String street) {
        this.addressId = addressId;
        this.buildingName = buildingName;
        this.city = city;
        this.country = country;
        this.pincode = pincode;
        this.state = state;
        this.street = street;
    }
}
