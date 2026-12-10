
package com.number;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NumberOperationsTest {

    NumberOperations operations = new NumberOperations();

    @Test
    void testAddition() {
        assertEquals(15, operations.add(10, 5));
    }

    @Test
    void testSubtraction() {
        assertEquals(5, operations.subtract(10, 5));
    }

    @Test
    void testMultiplication() {
        assertEquals(50, operations.multiply(10, 5));
    }

    @Test
    void testSquare() {
        assertEquals(100, operations.findSquare(10));
    }
}
