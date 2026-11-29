package ProductCatalog.example.ProductCatalog.Utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class ArrayUtilTest {
    @Autowired
    private ArrayUtils arrayUtils;

    @Test
    @DisplayName("Middle element")
    void getElementAtMiddleIndex_returnElement(){
//        act
        int arr[]={10,20,30,40};

        //      arrange

        int result=arrayUtils.getElement(arr,1);
        assertThat(result).isEqualTo(20);

    }

    @Test
    @DisplayName("Edge element with IllegalArgumentException")
    void getElementAtEdgeIndex_returnError(){
//        act
        int arr[]={10,20,30,40};
        //      arrange

        assertThrows(IllegalArgumentException.class,()->arrayUtils.getElement(arr,10));

    }
}
