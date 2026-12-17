package application.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDTO {

    private String oldName;
    private String prodName;
    private String manName;
    private List<String> catNames;
    private int price;
    private String description;
    private int stock;

}
