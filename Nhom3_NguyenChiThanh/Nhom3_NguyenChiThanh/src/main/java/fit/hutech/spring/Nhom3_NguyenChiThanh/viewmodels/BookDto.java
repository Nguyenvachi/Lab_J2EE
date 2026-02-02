package fit.hutech.spring.Nhom3_NguyenChiThanh.viewmodels;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDto {

    private Long id;
    private String title;
    private String author;
    private Double price;
    private String categoryName;
    private Long categoryId;
}
