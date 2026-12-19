package com.andreszs.plugins.mlkitsuite;

public final class BarcodeScanRegionTest {
    public static void main(String[] args) {
        require(BarcodeScanRegion.contains(
            1080, 2340, 108, 622, 972, 1486,
            1080, 1920, 270, 600, 810, 1200
        ), "a centered barcode must be accepted");

        require(!BarcodeScanRegion.contains(
            1080, 2340, 108, 622, 972, 1486,
            1080, 1920, 0, 600, 540, 1200
        ), "a barcode crossing the left guide edge must be rejected");

        require(!BarcodeScanRegion.contains(
            1080, 2340, 108, 622, 972, 1486,
            1080, 1920, 270, 600, 810, 1500
        ), "a barcode crossing the bottom guide edge must be rejected");

        float[] mapped = BarcodeScanRegion.map(
            1080, 2340, 1080, 1920, 270, 600, 810, 1200
        );
        require(mapped != null, "a valid barcode must map to preview coordinates");
        require(closeTo(mapped[0], 210.9375f) && closeTo(mapped[1], 731.25f)
            && closeTo(mapped[2], 869.0625f) && closeTo(mapped[3], 1462.5f),
            "mapped coordinates must use the preview's center-crop transform");

        float[] square = BarcodeScanRegion.guide(1080, 2134, 2.75f, false);
        require(closeTo(square[0], 108) && closeTo(square[2], 972)
            && closeTo(square[3] - square[1], 864), "the default guide must stay square");
        float[] wide = BarcodeScanRegion.guide(1080, 2134, 2.75f, true);
        require(closeTo(wide[0], 243) && closeTo(wide[1], 209)
            && closeTo(wide[2], 837) && closeTo(wide[3], 1980),
            "the wide guide must span almost the full screen height");
        require(!BarcodeScanRegion.contains(
            1080, 2134, square[0], square[1], square[2], square[3],
            1080, 1920, 440, 250, 640, 1700
        ) && BarcodeScanRegion.contains(
            1080, 2134, wide[0], wide[1], wide[2], wide[3],
            1080, 1920, 440, 250, 640, 1700
        ), "a long barcode must only fit in the wide guide");

        System.out.println("Barcode scan region tests passed.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static boolean closeTo(float actual, float expected) {
        return Math.abs(actual - expected) < 0.01f;
    }
}
