package ProductCatalog.example.ProductCatalog.DTO;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ProductPitchDto {
    private String productName;
    private UUID productId;
    private String pitchNotification;
}
