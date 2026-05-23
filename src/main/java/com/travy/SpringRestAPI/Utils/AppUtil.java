package com.travy.SpringRestAPI.Utils;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import javax.imageio.ImageIO;

import org.imgscalr.Scalr;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.web.multipart.MultipartFile;

public class AppUtil {

    private static final Logger logger = LoggerFactory.getLogger(AppUtil.class);

    // Base folder for all game uploads (cross-platform safe)
    public static final String UPLOAD_DIR = "C:/SpringProjects/GameDownload/uploads/games";

    /**
     * Returns the absolute path for storing a file for a specific game.
     * Creates the folder if it does not exist.
     */
    public static String getUploadPath(String filename, Long gameId) throws IOException {
        Path folderPath = Paths.get(UPLOAD_DIR, String.valueOf(gameId));
        Files.createDirectories(folderPath);
        Path filePath = folderPath.resolve(filename);
        return filePath.toAbsolutePath().toString();
    }

    /**
     * Generates a thumbnail for an uploaded image
     */
    public static BufferedImage getThumbnail(MultipartFile originalFile, int width) throws IOException {
        BufferedImage img = ImageIO.read(originalFile.getInputStream());
        if (img == null) {
            throw new IOException("Invalid image file");
        }
        // Maintain aspect ratio and quality
        return Scalr.resize(img, Scalr.Method.QUALITY, Scalr.Mode.FIT_TO_WIDTH, width);
    }

    /**
     * Deletes a file associated with a game
     */
    public static boolean deleteFile(String filename, Long gameId) {
        try {
            Path filePath = Paths.get(UPLOAD_DIR, String.valueOf(gameId), filename);
            boolean deleted = Files.deleteIfExists(filePath);
            if (!deleted) {
                logger.warn("File not found: {}", filePath);
            }
            return deleted;
        } catch (IOException e) {
            logger.error("Failed to delete file: {}", filename, e);
            return false;
        }
    }

    /**
     * Returns a file as a Spring Resource for download or image display
     */
    public static Optional<Resource> getFileAsResource(Long gameId, String filename) {
        try {
            Path path = Paths.get(UPLOAD_DIR, String.valueOf(gameId), filename).toAbsolutePath();
            if (Files.exists(path)) {
                return Optional.of(new UrlResource(path.toUri()));
            } else {
                logger.warn("File not found: {}", path);
                return Optional.empty();
            }
        } catch (Exception e) {
            logger.error("Failed to load file as resource: {}", filename, e);
            return Optional.empty();
        }
    }
}
