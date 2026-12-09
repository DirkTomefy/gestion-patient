package com.qrcode.storage;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import com.qrcode.util.Template;

public class ImageStorage {
    private static final Set<String> FORMATS = Set.of("png", "jpg", "jpeg", "bmp", "gif");

    private final Path root;
    private final String pathTemplate;
    private final String extension;
    private final boolean overwrite;

    public ImageStorage(Path root, String pathTemplate, String extension, boolean overwrite) {
        if (!FORMATS.contains(extension)) {
            throw new IllegalArgumentException("Format d'image non supporté : " + extension + " " + FORMATS);
        }
        this.root = root;
        this.pathTemplate = pathTemplate;
        this.extension = extension;
        this.overwrite = overwrite;
    }

    public Path pathFor(String id) {
        return root.resolve(Template.fill(pathTemplate, Map.of("id", id, "ext", extension)));
    }

    public boolean shouldWrite(String id) {
        return overwrite || !Files.exists(pathFor(id));
    }

    public Path save(String id, BufferedImage image) throws IOException {
        Path path = pathFor(id);
        Files.createDirectories(path.getParent());
        if (!ImageIO.write(image, extension, path.toFile())) {
            throw new IOException("Aucun encodeur ImageIO pour " + extension);
        }
        return path;
    }

    public boolean delete(String id) throws IOException {
        Path racine = root.toAbsolutePath().normalize();
        Path path = pathFor(id).toAbsolutePath().normalize();
        if (!path.startsWith(racine) || !Files.deleteIfExists(path)) return false;
        for (Path d = path.getParent(); d != null && !d.equals(racine) && d.startsWith(racine); d = d.getParent()) {
            try {
                Files.delete(d);
            } catch (DirectoryNotEmptyException e) {
                break;
            }
        }
        return true;
    }
}
