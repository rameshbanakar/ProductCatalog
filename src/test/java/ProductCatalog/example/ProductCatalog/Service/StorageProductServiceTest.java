package ProductCatalog.example.ProductCatalog.Service;

import ProductCatalog.example.ProductCatalog.Models.Category;
import ProductCatalog.example.ProductCatalog.Models.Product;
import ProductCatalog.example.ProductCatalog.Repositories.CategoryRepository;
import ProductCatalog.example.ProductCatalog.Repositories.ProductRepository;
import ProductCatalog.example.ProductCatalog.Service.ProductService.StorageProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class StorageProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private StorageProductService storageProductService;

    @Test
    void createProduct_existingCategory_setsActiveStatusAndSavesWithExistingCategory(){

//      Arrange
        Category category=new Category();
        category.setName("Beauty");

        Product product=new Product();
        product.setCategory(category);
        product.setId(UUID.randomUUID());

        when(categoryRepository.findByName("Beauty")).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));

//      Act
        Product result=storageProductService.createProduct(product);
        System.out.println(result);
//      Assert
        assertNotNull(result);
        assertEquals("ACTIVE", result.getStatus());

        verify(categoryRepository).findByName("Beauty");
        verify(categoryRepository, never()).save(any(Category.class));
        verify(productRepository).save(product);
    }

    @Test
    void deleteProduct_existingProduct_returnTrueOnSuccess(){
        Category category=new Category();
        category.setName("Beauty");

        UUID id=UUID.randomUUID();
        Product product=new Product();
        product.setCategory(category);
        product.setId(UUID.randomUUID());

        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        boolean result = storageProductService.deleteProduct(id);

        assertTrue(result);
        verify(productRepository).delete(product);
    }

    @Test
    void deleteProduct_nonExistingProduct_returnFalseOnFail(){
        Category category=new Category();
        category.setName("Beauty");

        UUID id=UUID.randomUUID();
        Product product=new Product();
        product.setCategory(category);
        product.setId(UUID.randomUUID());

        when(productRepository.findById(id)).thenReturn(Optional.empty());

        boolean result = storageProductService.deleteProduct(id);

        assertFalse(result);
//        verify(productRepository).delete(product);
    }

}
