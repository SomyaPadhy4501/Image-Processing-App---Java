package com.imageprocessor.builder;

import com.imageprocessor.model.ImageModel;
import com.imageprocessor.model.Pixel;
import com.imageprocessor.model.TestImageHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransformationBuilderTest {

    @Test
    void testEmptyBuild() {
        TransformationPipeline pipeline = new TransformationBuilder().build();
        assertTrue(pipeline.isEmpty());
        assertEquals(0, pipeline.size());
    }

    @Test
    void testSingleOperation() {
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .build();
        assertEquals(1, pipeline.size());
    }

    @Test
    void testChainedOperations() {
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .addContrast(1.5)
                .addSharpen()
                .build();
        assertEquals(3, pipeline.size());
    }

    @Test
    void testFluentAPI() {
        TransformationBuilder builder = new TransformationBuilder()
                .addBrightness(50)
                .addSepia()
                .addInvert();
        assertEquals(3, builder.size());
    }

    @Test
    void testClear() {
        TransformationBuilder builder = new TransformationBuilder()
                .addGrayscale()
                .addSharpen();
        assertEquals(2, builder.size());
        builder.clear();
        assertEquals(0, builder.size());
    }

    @Test
    void testAllConvenienceMethods() {
        TransformationBuilder builder = new TransformationBuilder()
                .addGrayscale()
                .addSepia()
                .addBrightness(50)
                .addContrast(1.5)
                .addInvert()
                .addHueShift(45)
                .addSaturation(1.5)
                .addGaussianBlur(3)
                .addSharpen()
                .addEdgeDetection()
                .addEmboss()
                .addBoxBlur(3)
                .addMedianFilter(3)
                .addRotateCW()
                .addRotateCCW()
                .addHorizontalFlip()
                .addVerticalFlip()
                .addHistogramEqualization()
                .addPosterize(4)
                .addDither()
                .addVignette(0.5);
        assertEquals(21, builder.size());
    }

    @Test
    void testApplyPipeline() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 100, 150, 200);
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .build();
        ImageModel result = pipeline.apply(src);
        Pixel p = result.getPixel(0, 0);
        assertEquals(p.getR(), p.getG());
    }

    @Test
    void testPipelineDoesNotModifySource() {
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 100, 150, 200);
        Pixel original = src.getPixel(0, 0);
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .addInvert()
                .build();
        pipeline.apply(src);
        assertEquals(original, src.getPixel(0, 0));
    }

    @Test
    void testResizeAndCrop() {
        TransformationPipeline pipeline = new TransformationBuilder()
                .addResize(20, 20)
                .addCrop(5, 5, 10, 10)
                .build();
        assertEquals(2, pipeline.size());
    }

    @Test
    void testPipelineToString() {
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .addSharpen()
                .build();
        String str = pipeline.toString();
        assertTrue(str.contains("Grayscale"));
        assertTrue(str.contains("Sharpen"));
    }
}

class TransformationPipelineTest {

    @Test
    void testGetOperations() {
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .addSharpen()
                .build();
        assertEquals(2, pipeline.getOperations().size());
    }

    @Test
    void testUnmodifiableList() {
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .build();
        assertThrows(UnsupportedOperationException.class,
                () -> pipeline.getOperations().clear());
    }

    @Test
    void testEmptyPipeline() {
        TransformationPipeline pipeline = new TransformationBuilder().build();
        ImageModel src = TestImageHelper.createSolidImage(5, 5, 128, 128, 128);
        ImageModel result = pipeline.apply(src);
        // Empty pipeline should return the same image (reference)
        assertEquals(128, result.getPixel(0, 0).getR());
    }

    @Test
    void testComplexPipeline() {
        TransformationPipeline pipeline = new TransformationBuilder()
                .addGrayscale()
                .addContrast(1.5)
                .addSharpen()
                .addVignette(0.3)
                .build();

        ImageModel src = TestImageHelper.createColorTestImage(10, 10);
        ImageModel result = pipeline.apply(src);
        assertNotNull(result);
        assertEquals(10, result.getWidth());
    }
}
