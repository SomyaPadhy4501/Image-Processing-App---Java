package com.imageprocessor.factory;

import com.imageprocessor.operations.ImageOperation;
import com.imageprocessor.operations.color.*;
import com.imageprocessor.operations.filter.*;
import com.imageprocessor.operations.transform.*;
import com.imageprocessor.operations.advanced.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FilterFactoryTest {

    @ParameterizedTest
    @EnumSource(OperationType.class)
    void testCreateAllOperationTypes(OperationType type) {
        ImageOperation op = FilterFactory.createOperation(type);
        assertNotNull(op);
        assertNotNull(op.getName());
    }

    @Test
    void testCreateGrayscale() {
        ImageOperation op = FilterFactory.createOperation(OperationType.GRAYSCALE);
        assertTrue(op instanceof GrayscaleOperation);
    }

    @Test
    void testCreateBrightnessWithParams() {
        ImageOperation op = FilterFactory.createOperation(OperationType.BRIGHTNESS, Map.of("delta", 75));
        assertTrue(op instanceof BrightnessOperation);
        assertEquals(75, ((BrightnessOperation) op).getDelta());
    }

    @Test
    void testCreateContrastWithParams() {
        ImageOperation op = FilterFactory.createOperation(OperationType.CONTRAST, Map.of("factor", 2.0));
        assertTrue(op instanceof ContrastOperation);
        assertEquals(2.0, ((ContrastOperation) op).getFactor());
    }

    @Test
    void testCreateByName() {
        ImageOperation op = FilterFactory.createOperation("GRAYSCALE", null);
        assertTrue(op instanceof GrayscaleOperation);
    }

    @Test
    void testCreateByDisplayName() {
        ImageOperation op = FilterFactory.createOperation("Grayscale", null);
        assertTrue(op instanceof GrayscaleOperation);
    }

    @Test
    void testUnknownNameThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> FilterFactory.createOperation("UnknownFilter", null));
    }

    @Test
    void testNullTypeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> FilterFactory.createOperation((OperationType) null, null));
    }

    @Test
    void testDefaultParams() {
        // Should use defaults when params is null
        ImageOperation op = FilterFactory.createOperation(OperationType.GAUSSIAN_BLUR, null);
        assertNotNull(op);
    }

    @Test
    void testStringParams() {
        // Params as strings (from UI input)
        ImageOperation op = FilterFactory.createOperation(OperationType.BRIGHTNESS,
                Map.of("delta", "30"));
        assertTrue(op instanceof BrightnessOperation);
    }
}

class OperationTypeTest {

    @Test
    void testFromNameEnum() {
        assertEquals(OperationType.GRAYSCALE, OperationType.fromName("GRAYSCALE"));
    }

    @Test
    void testFromNameDisplay() {
        assertEquals(OperationType.GRAYSCALE, OperationType.fromName("Grayscale"));
    }

    @Test
    void testFromNameNull() {
        assertNull(OperationType.fromName(null));
    }

    @Test
    void testFromNameUnknown() {
        assertNull(OperationType.fromName("NonexistentFilter"));
    }

    @Test
    void testRequiresParams() {
        assertFalse(OperationType.GRAYSCALE.requiresParameters());
        assertTrue(OperationType.BRIGHTNESS.requiresParameters());
    }

    @Test
    void testCategory() {
        assertEquals("Color", OperationType.GRAYSCALE.getCategory());
        assertEquals("Filter", OperationType.GAUSSIAN_BLUR.getCategory());
        assertEquals("Transform", OperationType.ROTATE_CW.getCategory());
        assertEquals("Advanced", OperationType.DITHER.getCategory());
    }

    @Test
    void testDisplayName() {
        assertEquals("Grayscale", OperationType.GRAYSCALE.getDisplayName());
    }

    @Test
    void testAllTypesHaveDisplayNames() {
        for (OperationType type : OperationType.values()) {
            assertNotNull(type.getDisplayName());
            assertFalse(type.getDisplayName().isEmpty());
        }
    }

    @Test
    void testAllTypesHaveCategories() {
        for (OperationType type : OperationType.values()) {
            assertNotNull(type.getCategory());
            assertFalse(type.getCategory().isEmpty());
        }
    }

    @Test
    void testOperationCount() {
        assertTrue(OperationType.values().length >= 24);
    }
}
