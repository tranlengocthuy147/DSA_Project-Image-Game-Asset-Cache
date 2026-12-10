import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Arrays;

public class ImagePreparer {

    private static final int TILE_SIZE = 16;
    private static final int MARGIN = 1;
    private static final int STEP = TILE_SIZE + MARGIN;


    // 1. Check whether a tile is empty
    public static boolean isEmptyTile(BufferedImage tile) {

        for (int y = 0; y < tile.getHeight(); y++) {
            for (int x = 0; x < tile.getWidth(); x++) {

                int pixel = tile.getRGB(x, y);
                int alpha = (pixel >>> 24) & 0xFF;

                if (alpha != 0) {
                    return false;
                }
            }
        }

        return true;
    }


    // 2. Prepare images for asset catalog
    public static void prepareImages(ArrayList<Asset> assets, String inputPath, String outputPath) throws IOException {

        // Read spritesheet
        File inputFile = new File(inputPath);
        BufferedImage sheet = ImageIO.read(inputFile);

        if (sheet == null) {
            throw new IOException("Cannot read spritesheet.");
        }


        // Get image dimensions
        int width = sheet.getWidth();
        int height = sheet.getHeight();

        System.out.println("Spritesheet width: " + width);
        System.out.println("Spritesheet height: " + height);


        // Create output directory
        Files.createDirectories(Paths.get(outputPath));


        // Initialize image validation
        HashSet<String> uniqueTiles = new HashSet<>();
        int count = 0;


        // Extract tiles
        for (int y = 0; y + TILE_SIZE <= height && count < assets.size(); y = y + STEP) {
            for (int x = 0; x + TILE_SIZE <= width && count < assets.size(); x = x + STEP) {

                BufferedImage tile = sheet.getSubimage(x, y, TILE_SIZE, TILE_SIZE);


                // Skip empty tiles
                boolean isEmpty = isEmptyTile(tile);

                if (isEmpty == true) {
                    continue;
                }


                // Skip duplicate tiles
                int[] pixels = tile.getRGB(0, 0, TILE_SIZE, TILE_SIZE, null, 0, TILE_SIZE);
                String tileKey = Arrays.toString(pixels);
                boolean isAdded = uniqueTiles.add(tileKey);

                if (isAdded == false) {
                    continue;
                }


                // Get corresponding asset ID
                Asset asset = assets.get(count);
                String id = asset.getAssetId();


                // Save image
                File outputFile = new File(outputPath + "/" + id + ".png");
                boolean isWritten = ImageIO.write(tile, "png", outputFile);

                if (isWritten == false) {
                    throw new IOException("Cannot write image: " + id);
                }

                count = count + 1;
            }
        }


        // Validate image count
        System.out.println("Total images generated: " + count);

        if (count == assets.size()) {
            System.out.println("PASS: All assets have corresponding images.");
        } else {
            throw new IOException("Not enough images generated.");
        }
    }
}
