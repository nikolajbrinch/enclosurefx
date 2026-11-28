import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

/** Build-time icon compositor; requires a full JDK, not the jlink runtime. */
public final class BuildIcons {
    private BuildIcons() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 3 && args.length != 4) {
            System.err.println("Usage: java BuildIcons.java <background.png> <foreground.png> <output-directory> [overlay.png]");
            System.exit(2);
        }
        Path background = Path.of(args[0]);
        Path foreground = Path.of(args[1]);
        Path output = Path.of(args[2]);
        BufferedImage bg = requirePng(background);
        BufferedImage fg = requirePng(foreground);
        BufferedImage overlay = args.length == 4 ? requirePng(Path.of(args[3])) : null;
        // High-resolution original layers are the source of truth; normalize
        // only generated output, never the tracked source files.
        bg = resize(bg, 1024);
        fg = resize(fg, 1024);
        if (overlay != null) {
            overlay = resize(overlay, 1024);
        }
        if (!fg.getColorModel().hasAlpha()) {
            throw new IllegalArgumentException("Foreground must have an alpha channel");
        }
        // Transparent raw artwork is intentional; compositing is needed only
        // for platforms that cannot use separate icon layers.
        Files.createDirectories(output);
        BufferedImage combined = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = combined.createGraphics();
        graphics.drawImage(bg, 0, 0, null);
        if (overlay != null) {
            graphics.drawImage(overlay, 0, 0, null);
        }
        // Original Icon Composer metadata scales the foreground to 75%.
        graphics.drawImage(fg, 128, 128, 768, 768, null);
        graphics.dispose();
        write(combined, output.resolve("composite.png"));
        // About-dialog artwork is a separate concern; do not generate it here.
        write(resize(combined, 512), output.resolve("linux-icon.png"));
        writeIco(combined, output.resolve("EnclosureFX.ico"));
        // iconutil expects these exact names in a directory ending in .iconset.
        Path iconset = output.resolve("EnclosureFX.iconset");
        Files.createDirectories(iconset);
        for (int size : new int[] {16, 32, 128, 256, 512}) {
            write(resize(combined, size), iconset.resolve("icon_" + size + "x" + size + ".png"));
            write(resize(combined, size * 2), iconset.resolve("icon_" + size + "x" + size + "@2x.png"));
        }
        // Preserve separate normalized layers for native Apple Icon Composer.
        Path nativeLayers = output.resolve("AppIcon.icon");
        Files.createDirectories(nativeLayers);
        write(bg, nativeLayers.resolve("background-graphs.png"));
        write(fg, nativeLayers.resolve("foreground.png"));
        // Xcode conventional app icon asset catalog (flat icon, not a layered .icon).
        Path appiconset = output.resolve("Assets.xcassets/AppIcon.appiconset");
        Files.createDirectories(appiconset);
        write(combined, appiconset.resolve("icon_1024.png"));
        Files.writeString(appiconset.resolve("Contents.json"), """
                {
                  "images": [{"idiom":"mac","size":"1024x1024","scale":"1x","filename":"icon_1024.png"}],
                  "info": {"author":"xcode","version":1}
                }
                """);
        System.out.println("Generated PNG assets, macOS .iconset and .xcassets in " + output);
    }

    private static void writeIco(BufferedImage source, Path target) throws Exception {
        int[] sizes = {16, 24, 32, 48, 64, 128, 256};
        List<byte[]> images = new ArrayList<>();
        for (int size : sizes) {
            var bytes = new ByteArrayOutputStream();
            ImageIO.write(resize(source, size), "png", bytes);
            images.add(bytes.toByteArray());
        }
        try (var stream = new DataOutputStream(Files.newOutputStream(target))) {
            le16(stream, 0);
            le16(stream, 1);
            le16(stream, sizes.length);
            int offset = 6 + sizes.length * 16;
            for (int i = 0; i < sizes.length; i++) {
                stream.writeByte(sizes[i] == 256 ? 0 : sizes[i]);
                stream.writeByte(sizes[i] == 256 ? 0 : sizes[i]);
                stream.writeByte(0);
                stream.writeByte(0);
                le16(stream, 1);
                le16(stream, 32);
                le32(stream, images.get(i).length);
                le32(stream, offset);
                offset += images.get(i).length;
            }
            for (byte[] bytes : images) stream.write(bytes);
        }
    }

    private static void le16(DataOutputStream out, int n) throws Exception {
        out.writeByte(n & 255);
        out.writeByte((n >>> 8) & 255);
    }

    private static void le32(DataOutputStream out, int n) throws Exception {
        le16(out, n & 65535);
        le16(out, n >>> 16);
    }

    private static BufferedImage requirePng(Path path) throws Exception {
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Missing icon source: " + path);
        }
        BufferedImage image = ImageIO.read(path.toFile());
        if (image == null) {
            throw new IllegalArgumentException("Not a readable image: " + path);
        }
        return image;
    }

    private static BufferedImage resize(BufferedImage source, int size) {
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(source, 0, 0, size, size, null);
        g.dispose();
        return result;
    }

    private static void write(BufferedImage image, Path path) throws Exception {
        if (!ImageIO.write(image, "png", path.toFile())) {
            throw new IllegalStateException("PNG encoder unavailable");
        }
    }
}
