package ProductCatalog.example.ProductCatalog.Utils;

import org.springframework.stereotype.Component;

@Component
public class ArrayUtils {
    public int getElement(int [] arr,int index){
        if(index<0 || index>=arr.length){
            throw new IllegalArgumentException("Index out of range");
        }else{
            return arr[index];
        }
    }
}
