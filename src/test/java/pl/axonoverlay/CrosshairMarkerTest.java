package pl.axonoverlay;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CrosshairMarkerTest {

    private static byte[] pixels(OverlayGrid grid) {
        return new byte[grid.width() * grid.height()];
    }

    @Test
    void markerOnlyWhenRequested() {
        OverlayGrid grid = OverlayGrid.STANDARD;
        byte[] plain = OverlayMapRenderer.tileView(pixels(grid), 3, grid);
        byte[] cross = OverlayMapRenderer.tileView(pixels(grid), 3, grid, true);
        assertArrayEquals(plain, OverlayMapRenderer.tileView(pixels(grid), 3, grid, false));
        boolean differs = false;
        for (int x = 24; x < 32; x++) {
            differs |= plain[x] != cross[x];
        }
        assertTrue(differs, "znacznik krzyżyka powinien zmienić piksele 24–31");
        for (int x = 0; x < 24; x++) {
            assertEquals(plain[x], cross[x], "znacznik kafla (0–23) nie może się zmienić");
        }
    }

    @Test
    void patternIsInverseOfPlotMarker() {
        assertEquals(0xFF, OverlayMapRenderer.CROSSHAIR_PATTERN ^ 150);
    }

    @Test
    void specDefaultsToNoCrosshair() {
        assertFalse(OverlaySpec.builder("a").build().crosshair());
        assertTrue(OverlaySpec.builder("a").crosshair(true).build().crosshair());
    }
}
