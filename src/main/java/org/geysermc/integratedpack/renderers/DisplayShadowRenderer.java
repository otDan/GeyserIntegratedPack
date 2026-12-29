/*
 * Copyright (c) 2026 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/GeyserIntegratedPack
 */

package org.geysermc.integratedpack.renderers;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Generates the 16 alpha-tiered circular ground shadow textures used by {@code geyser:display}.
 * <p>
 * Bedrock's {@code entity_alphablend} material ignores {@code render_controllers} color alpha,
 * so display shadow opacity is selected via a texture array indexed by {@code v.g_sh_idx}.
 */
public class DisplayShadowRenderer implements Renderer {
    private static final int SHADOW_ALPHA_TIERS = 16;
    private static final int TEXTURE_SIZE = 32;
    private static final double INNER_SOLID_RADIUS = 0.86;

    @Override
    public String getName() {
        return "Display Entity Shadows";
    }

    @Override
    public String getDestination() {
        return "textures/geyser/entity/display";
    }

    @Override
    public void render() throws IOException {
        Path outputDir = getDestinationPath();
        Files.createDirectories(outputDir);

        for (int tier = 0; tier < SHADOW_ALPHA_TIERS; tier++) {
            double maxOpacity = (tier + 1) / (double) SHADOW_ALPHA_TIERS;
            BufferedImage image = createShadowTexture(maxOpacity);
            ImageIO.write(image, "PNG", outputDir.resolve("shadow_" + tier + ".png").toFile());
        }
    }

    private static BufferedImage createShadowTexture(double maxOpacity) {
        double half = TEXTURE_SIZE * 0.5;
        BufferedImage image = new BufferedImage(TEXTURE_SIZE, TEXTURE_SIZE, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < TEXTURE_SIZE; y++) {
            double dy = (y + 0.5 - half) / half;
            for (int x = 0; x < TEXTURE_SIZE; x++) {
                double dx = (x + 0.5 - half) / half;
                double radius = Math.sqrt(dx * dx + dy * dy);
                double mask;
                if (radius <= INNER_SOLID_RADIUS) {
                    mask = 1.0;
                } else if (radius >= 1.0) {
                    mask = 0.0;
                } else {
                    double t = (1.0 - radius) / (1.0 - INNER_SOLID_RADIUS);
                    mask = t * t * (3.0 - 2.0 * t);
                }
                int alpha = Math.max(0, Math.min(255, (int) Math.round(255.0 * maxOpacity * mask)));
                image.setRGB(x, y, alpha << 24);
            }
        }

        return image;
    }
}
