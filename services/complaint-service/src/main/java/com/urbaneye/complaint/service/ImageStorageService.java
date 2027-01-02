package com.urbaneye.complaint.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.urbaneye.complaint.exception.BadRequestException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ImageStorageService {

    private final Path uploadDirectory;

    public ImageStorageService(
            @Value("${app.upload.dir}") String uploadDir) {

        this.uploadDirectory = Path.of(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    public String saveImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image is required");
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            throw new BadRequestException(
                    "Image size must not exceed 5 MB");
        }

        BufferedImage image = readImage(file);

        String filename = UUID.randomUUID() + ".png";

        Path target = uploadDirectory.resolve(filename);

        try {
            Files.createDirectories(uploadDirectory);

            if (!ImageIO.write(image, "png", target.toFile())) {
                throw new IOException("Image encoding failed");
            }

            return filename;

        } catch (IOException ex) {
            deleteImage(filename);
            throw new IllegalStateException(
                    "Unable to store image", ex);
        }
    }

    private BufferedImage readImage(MultipartFile file) {

        try (InputStream input = file.getInputStream();
             ImageInputStream stream =
                     ImageIO.createImageInputStream(input)) {

            if (stream == null) {
                throw new BadRequestException("Invalid image");
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(stream);

            if (!readers.hasNext()) {
                throw new BadRequestException(
                        "Only JPEG and PNG images are allowed");
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(stream);

                String format = reader.getFormatName();

                if (!format.equalsIgnoreCase("JPEG")
                        && !format.equalsIgnoreCase("PNG")) {

                    throw new BadRequestException(
                            "Only JPEG and PNG images are allowed");
                }

                long pixels = (long) reader.getWidth(0)
                        * reader.getHeight(0);

                if (pixels > 16_000_000L) {
                    throw new BadRequestException(
                            "Image resolution is too large");
                }

                return reader.read(0);

            } finally {
                reader.dispose();
            }

        } catch (IOException ex) {
            throw new BadRequestException(
                    "Invalid or corrupted image");
        }
    }

    public void deleteImage(String filename) {

        if (filename == null) {
            return;
        }

        Path target = uploadDirectory
                .resolve(filename)
                .normalize();

        if (!uploadDirectory.equals(target.getParent())) {
            throw new IllegalArgumentException(
                    "Invalid image filename");
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            log.error("Unable to delete stored image", ex);
        }
    }
}