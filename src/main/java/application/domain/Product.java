package application.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table
@Data
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int prodId;

    private String prodName;

    private int price;

    private String description;

    private int stock;

    @ManyToOne
    @JoinColumn(name = "man_id")
    @ToString.Exclude
    private Manufacturer manufacturer;

    @ManyToMany(cascade = CascadeType.ALL, mappedBy = "products", targetEntity = Category.class)
    @ToString.Exclude
    private List<Category> categories = new ArrayList<>();
}
