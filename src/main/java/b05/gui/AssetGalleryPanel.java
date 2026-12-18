package b05.gui;

import b05.model.Asset;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AssetGalleryPanel extends JPanel {

    private final JPanel assetContainer;
    private final Path imagesDirectory;
    private final Map<String, JPanel> cardsByAssetId = new HashMap<>();
    private List<Asset> assets = List.of();
    private Set<String> residentIds = Set.of();

    public AssetGalleryPanel(List<Asset> assets, Path imagesDirectory) {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("Images directory cannot be null");
        }

        this.imagesDirectory = imagesDirectory;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Asset Gallery"));

        assetContainer = new JPanel(new GridLayout(0, 3, 10, 10));

        JScrollPane scrollPane = new JScrollPane(assetContainer);
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        add(scrollPane, BorderLayout.CENTER);

        displayAssets(assets);
    }

    public void displayAssets(List<Asset> assetList) {
        if (assetList == null) {
            throw new IllegalArgumentException("Asset list cannot be null");
        }

        assets = List.copyOf(assetList);
        cardsByAssetId.clear();
        assetContainer.removeAll();

        for (Asset asset : assets) {
            JPanel card = createAssetCard(asset);
            cardsByAssetId.put(asset.getAssetId(), card);
            updateCardBorder(asset.getAssetId(), card);
            assetContainer.add(card);
        }

        assetContainer.revalidate();
        assetContainer.repaint();
    }

    private JPanel createAssetCard(Asset asset) {
        JPanel card = new JPanel(new BorderLayout(5, 5));

        JLabel thumbnail = createThumbnail(asset);

        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 2, 2));

        JLabel nameLabel = new JLabel(asset.getName());
        JLabel idLabel = new JLabel("ID: " + asset.getAssetId());
        JLabel sizeLabel = new JLabel(
                "Size: " + formatMB(asset.getSizeBytes()));

        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        idLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        sizeLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        infoPanel.add(nameLabel);
        infoPanel.add(idLabel);
        infoPanel.add(sizeLabel);

        card.add(thumbnail, BorderLayout.CENTER);
        card.add(infoPanel, BorderLayout.SOUTH);

        return card;
    }

    public void setResidentIds(Set<String> residentIds) {
        if (residentIds == null) {
            throw new IllegalArgumentException("Resident IDs cannot be null");
        }

        this.residentIds = Set.copyOf(residentIds);
        for (Map.Entry<String, JPanel> entry : cardsByAssetId.entrySet()) {
            updateCardBorder(entry.getKey(), entry.getValue());
        }
        assetContainer.repaint();
    }

    private JLabel createThumbnail(Asset asset) {
        Path imagePath = imagesDirectory.resolve(asset.getAssetId() + ".png");
        if (!Files.isRegularFile(imagePath)) {
            throw new IllegalStateException(
                    "Image file does not exist: " + imagePath);
        }

        ImageIcon originalIcon = new ImageIcon(imagePath.toString());
        if (originalIcon.getIconWidth() <= 0 || originalIcon.getIconHeight() <= 0) {
            throw new IllegalStateException(
                    "Could not read image file: " + imagePath);
        }

        Image scaledImage = originalIcon.getImage().getScaledInstance(
                100, 65, Image.SCALE_SMOOTH);
        JLabel thumbnail = new JLabel(new ImageIcon(scaledImage));
        thumbnail.setPreferredSize(new Dimension(100, 65));
        return thumbnail;
    }

    private void updateCardBorder(String assetId, JPanel card) {
        Color borderColor = residentIds.contains(assetId)
                ? new Color(0, 140, 0)
                : Color.GRAY;
        int borderWidth = residentIds.contains(assetId) ? 2 : 1;

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, borderWidth),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
    }

    private String formatMB(long bytes) {
        double mb = bytes / (1024.0 * 1024.0);
        return String.format("%.2f MB", mb);
    }

    public void clearGallery() {
        assets = List.of();
        residentIds = Set.of();
        cardsByAssetId.clear();
        assetContainer.removeAll();
        assetContainer.revalidate();
        assetContainer.repaint();
    }
}