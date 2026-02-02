package fit.hutech.spring.Nhom3_NguyenChiThanh.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {

    private Long bookId;
    private String bookName;
    private Double price;
    private int quantity;
}
