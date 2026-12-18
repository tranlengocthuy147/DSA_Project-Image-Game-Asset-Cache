import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

public class AssetExporter {

    // 1. Export asset catalog to CSV
    public static void exportToCSV(ArrayList<Asset> assets, String filePath) throws IOException {

        try (FileWriter fileWriter = new FileWriter(filePath);
             BufferedWriter writer = new BufferedWriter(fileWriter)) {

            // Write CSV header
            writer.write("asset_id,size_bytes,fetch_cost,simulated_delay_ms");
            writer.newLine();

            // Write all assets
            for (Asset asset : assets) {
                String id = asset.getAssetId();
                int size = asset.getSizeBytes();
                double cost = asset.getFetchCost();
                double delay = asset.getSimulatedDelayMs();

                String line = String.format(Locale.US, "%s,%d,%.2f,%.2f", id, size, cost, delay);

                writer.write(line);
                writer.newLine();
            }
        }

        System.out.println("CSV exported successfully.");
        System.out.println("File path: " + filePath);
    }


    // 2. Export asset catalog to JSON
    public static void exportToJSON(ArrayList<Asset> assets, String filePath) throws IOException {

        try (FileWriter fileWriter = new FileWriter(filePath);
             BufferedWriter writer = new BufferedWriter(fileWriter)) {

            // Start JSON array
            writer.write("[");
            writer.newLine();

            // Write all asset objects
            for (int i = 0; i < assets.size(); i++) {
                Asset asset = assets.get(i);

                String id = asset.getAssetId();
                int size = asset.getSizeBytes();
                double cost = asset.getFetchCost();
                double delay = asset.getSimulatedDelayMs();

                // Start JSON object
                writer.write("    {");
                writer.newLine();

                writer.write("        \"asset_id\": \"" + id + "\",");
                writer.newLine();

                writer.write("        \"size_bytes\": " + size + ",");
                writer.newLine();

                writer.write(String.format(Locale.US, "        \"fetch_cost\": %.2f,", cost));
                writer.newLine();

                writer.write(String.format(Locale.US, "        \"simulated_delay_ms\": %.2f", delay));
                writer.newLine();

                // End JSON object
                writer.write("    }");

                // Add comma except after the last object
                int lastIndex = assets.size() - 1;

                if (i < lastIndex) {
                    writer.write(",");
                }

                writer.newLine();
            }

            // End JSON array
            writer.write("]");
            writer.newLine();
        }

        System.out.println("JSON exported successfully.");
        System.out.println("File path: " + filePath);
    }
}
