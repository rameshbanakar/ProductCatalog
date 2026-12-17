package ProductCatalog.example.ProductCatalog.Controller;

import ProductCatalog.example.ProductCatalog.Client.AuthClient;
import ProductCatalog.example.ProductCatalog.DTO.ProductRequestDto;
import ProductCatalog.example.ProductCatalog.DTO.UserDto;
import ProductCatalog.example.ProductCatalog.Mapper.ProductMapper;
import ProductCatalog.example.ProductCatalog.Models.Product;
import ProductCatalog.example.ProductCatalog.Service.ProductService.IProductService;
import ProductCatalog.example.ProductCatalog.Service.ProductService.ProductPitchService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.client.RestTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import tools.jackson.databind.json.JsonMapper;

@Import(ProductMapper.class)
@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @TestConfiguration
    static class TestConfig {
        @Bean("storageProductService")
        @Primary
        public IProductService storageProductService() {
            return Mockito.mock(IProductService.class);
        }
    }
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RestTemplate restTemplate;

    @MockitoBean
    private AuthClient authClient;

    @Autowired
    @Qualifier("storageProductService")
    IProductService storageProductService;

    @MockitoBean(name = "dummyJsonApiService")
    @Qualifier("dummyJsonApiService")
    IProductService dummyJsonApiService;

    @MockitoBean
    ProductPitchService productPitchService;

    @Autowired
    private JsonMapper jsonMapper;


    @Test
    void getProductById_existingProduct_returns200AndTheJson() throws Exception{
//      arrange
        UUID id = UUID.randomUUID();
        Product product = new Product();
        product.setId(id);
        product.setName("Mascara");
        product.setPrice(new BigDecimal("9.99"));

        when(storageProductService.getProductById(id)).thenReturn(product);

//      act
        mockMvc.perform(get("/v1/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect( jsonPath("$.name").value("Mascara"))
                .andExpect( jsonPath("$.price").value(9.99));

    }

    @Test
    void getProductById_nonExistingProduct_return404() throws Exception{
        UUID id = UUID.randomUUID();
        when(storageProductService.getProductById(id)).thenReturn(null);

        mockMvc.perform(get("/v1/products/{id}",id))
                .andExpect(status().isNotFound());

    }

    @Test
    void createProduct_validRequest_returns201AndJson() throws Exception {
        // 1. Arrange: Build the @RequestBody object and expected output
        ProductRequestDto requestDto = new ProductRequestDto();
        requestDto.setName("Mascara");
        requestDto.setPrice(new BigDecimal("9.99"));

        UUID generatedId = UUID.randomUUID();
        Product savedProduct = new Product();
        savedProduct.setId(generatedId);
        savedProduct.setName("Mascara");
        savedProduct.setPrice(new BigDecimal("9.99"));

        UserDto userDto=new UserDto();
        userDto.setEmail("test@example.com");
        when(authClient.getAuthUserDto(anyString())).thenReturn(userDto);

        when(storageProductService.createProduct(any(Product.class)))
                .thenReturn(savedProduct);

        // 2. Act & Assert: Send POST with @RequestParam + @RequestBody
        mockMvc.perform(post("/v1/products")
                        .param("category", "Beauty")               // Sets @RequestParam("category")
                        .param("isFeatured", "true")               // Sets @RequestParam("isFeatured")
                        .header("Authorization", "Bearer token")   // Include if TokenCheckFilter requires it
                        .contentType(MediaType.APPLICATION_JSON)   // Required for @RequestBody
                        .content(jsonMapper.writeValueAsString(requestDto))) // Serializes DTO to JSON
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(generatedId.toString()))
                .andExpect(jsonPath("$.name").value("Mascara"))
                .andExpect(jsonPath("$.price").value(9.99));
    }
}
