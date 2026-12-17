package ProductCatalog.example.ProductCatalog.Service.ProductService;

import ProductCatalog.example.ProductCatalog.Models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;

public interface IProductService {

    Page<Product> getAllProduct(int page,int size,String sortBy,String sortDir);
    Product getProductById(UUID id);
    Product createProduct(Product product);

    Page<Product> search(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    boolean deleteProduct(UUID id);

}
