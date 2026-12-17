package tinkers_create.client.texture;

import java.awt.image.BufferedImage;

/**
 * 灰色 → 色 の対応表(パレット)による画像変換。TiCの grey_to_color と同じ考え方:
 *  1. 画素の灰色 = R・G・Bの最大値
 *  2. パレットの前後の点の間を線形補間して色を決める
 *  3. 元の画素で灰色より暗いチャンネルは、同じ比率で暗くする
 *  4. アルファは保持する(半透明は掛け合わせる)
 */
public final class GreyToColorPalette {

    private final int[] greys;   // 昇順
    private final int[] colors;  // ARGB

    public GreyToColorPalette(int[] greys, int[] colors) {
        if (greys.length == 0 || greys.length != colors.length) {
            throw new IllegalArgumentException("palette must be non-empty and sizes must match");
        }
        this.greys = greys;
        this.colors = colors;
    }

    /** 基準色1つからパレットを作る(TiCにデータが無い素材・鋳型用)。63〜216を暗→明に、255は白寄りにする。 */
    public static GreyToColorPalette fromBaseColor(int rgb) {
        int[] greys = {0, 63, 102, 140, 178, 216, 255};
        double[] factor = {0.0, 0.30, 0.50, 0.70, 0.85, 1.00, -0.40}; // 負の値 = 白に向けて混ぜる割合
        int[] colors = new int[greys.length];
        for (int i = 0; i < greys.length; i++) {
            colors[i] = 0xFF000000 | shade(rgb, factor[i]);
        }
        return new GreyToColorPalette(greys, colors);
    }

    private static int shade(int rgb, double f) {
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        if (f >= 0) {
            return ((int) (r * f) << 16) | ((int) (g * f) << 8) | (int) (b * f);
        }
        double t = -f; // 白へ混ぜる割合
        return ((int) (r + (255 - r) * t) << 16) | ((int) (g + (255 - g) * t) << 8) | (int) (b + (255 - b) * t);
    }

    private int lookup(int grey) {
        if (grey <= greys[0]) return colors[0];
        int last = greys.length - 1;
        if (grey >= greys[last]) return colors[last];
        for (int i = 0; i < last; i++) {
            int g0 = greys[i], g1 = greys[i + 1];
            if (grey >= g0 && grey <= g1) {
                if (g1 == g0) return colors[i + 1];
                int span = g1 - g0, pos = grey - g0;
                int c0 = colors[i], c1 = colors[i + 1];
                int a = lerp(c0 >>> 24, c1 >>> 24, pos, span);
                int r = lerp((c0 >> 16) & 255, (c1 >> 16) & 255, pos, span);
                int g = lerp((c0 >> 8) & 255, (c1 >> 8) & 255, pos, span);
                int b = lerp(c0 & 255, c1 & 255, pos, span);
                return (a << 24) | (r << 16) | (g << 8) | b;
            }
        }
        return colors[last];
    }

    private static int lerp(int a, int b, int pos, int span) {
        return a + (b - a) * pos / span;
    }

    public int map(int argb) {
        int a = argb >>> 24;
        if (a == 0) return argb;
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        int grey = Math.max(r, Math.max(g, b));
        int c = lookup(grey);
        int na = c >>> 24, nr = (c >> 16) & 255, ng = (c >> 8) & 255, nb = c & 255;
        if (grey > 0) {
            if (r < grey) nr = nr * r / grey;
            if (g < grey) ng = ng * g / grey;
            if (b < grey) nb = nb * b / grey;
        }
        if (a < 255) na = na * a / 255;
        return (na << 24) | (nr << 16) | (ng << 8) | nb;
    }

    public BufferedImage apply(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                out.setRGB(x, y, map(src.getRGB(x, y)));
            }
        }
        return out;
    }
}
