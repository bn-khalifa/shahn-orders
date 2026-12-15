package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Owner: M3. */
class RepositoryTest {
    private Repository<String, Product> products;
    private Product siliconCase;
    private Product charger;

    @BeforeEach
    void setUp() {
        products = new Repository<>();
        siliconCase = new Product("SH-101", "Silicone Case iPhone 15", Category.CASES, 25000L, 20);
        charger = new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000L, 4);
    }

    @Test
    void saveThenFindById_returnsTheProduct(){
        // Arrange
        products.save(siliconCase.sku(), siliconCase);

        // Act
        Optional<Product> found = products.findById(siliconCase.sku());

        // Assert
        assertTrue(found.isPresent());
        assertEquals(siliconCase, found.get());
    }

    @Test
    void findById_unknownSku_returnsEmpty(){
        // Arrange
        products.save(siliconCase.sku(), siliconCase);

        // Act
        Optional<Product> found = products.findById("SH-999");

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void findAll_keepsSaveOrder(){
        // Arrange
        products.save(charger.sku(), charger);
        products.save(siliconCase.sku(), siliconCase);

        // Act
        List<Product> result = products.findAll();

        // Assert
        assertEquals(List.of(charger, siliconCase), result);
    }

    @Test
    void findAll_cannotBeChanged(){
        // Arrange
        products.save(siliconCase.sku(), siliconCase);

        // Act
        List<Product> result = products.findAll();

        // Assert
        assertThrows(UnsupportedOperationException.class, () -> result.add(charger));
    }

    @Test
    void saveSameIdTwice_keepsTheLatest(){
        // Arrange
        Product plasticCase = new Product("SH-202", "Plastic Case", Category.CASES, 4000L, 0);
        products.save(charger.sku(), charger);
        products.save(plasticCase.sku(), plasticCase);

        // Act
        Optional<Product> found = products.findById("SH-202");

        // Assert
        assertTrue(found.isPresent());
        assertEquals(plasticCase, found.get());
        assertEquals(1, products.findAll().size());
    }

    @Test
    void saveNullItem_throwsWithMessage(){
        var e = assertThrows(NullPointerException.class, () -> products.save("SH-101", null));
        assertEquals("Item must not be null", e.getMessage());
    }
}