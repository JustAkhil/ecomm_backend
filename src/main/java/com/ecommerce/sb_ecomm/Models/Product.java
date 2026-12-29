package com.ecommerce.sb_ecomm.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long productId;
    @NotBlank
    @Size(min = 3,message = "Product name must contain atleast 3 characters")
    private String productName;
    private String image;
    @NotBlank
    @Size(min = 6,message = "Description name must contain atleast 6 characters")
    private String Description;
    private Integer quantity;
    private Double price;
    private Double specialPrice;
    private Double discount;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User user;

    @OneToMany(mappedBy = "product",cascade = {
            CascadeType.MERGE,CascadeType.PERSIST
    },orphanRemoval = true,fetch = FetchType.EAGER)
    private List<CartItem> products;


}
