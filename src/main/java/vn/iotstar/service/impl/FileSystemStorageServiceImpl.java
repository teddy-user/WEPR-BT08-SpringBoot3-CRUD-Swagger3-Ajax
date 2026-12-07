package vn.iotstar.service.impl;

import org.apache.commons.io.FilenameUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.config.StorageProperties;
import vn.iotstar.exception.StorageException;
import vn.iotstar.exception.StorageFileNotFoundException;
import vn.iotstar.service.IStorageService;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;

@Service
public class FileSystemStorageServiceImpl implements IStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "png", "jpg", "jpeg", "gif", "webp", "svg"
    );

    private final Path rootLocation;

    public FileSystemStorageServiceImpl(StorageProperties properties) {
        String loc = StringUtils.hasText(properties.getLocation()) ? properties.getLocation() : "uploads";
        this.rootLocation = Paths.get(loc).toAbsolutePath().normalize();
    }

    @Override
    public String getStorageFilename(MultipartFile file, String id) {
        String rawExt = FilenameUtils.getExtension(file.getOriginalFilename());
        String ext = rawExt == null ? "" : rawExt.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        if (ext.isEmpty() || !ALLOWED_EXTENSIONS.contains(ext)) {
            throw new StorageException("Định dạng ảnh không hợp lệ. Chỉ chấp nhận: " + ALLOWED_EXTENSIONS);
        }
        return "p" + id + "." + ext;
    }

    @Override
    public void store(MultipartFile file, String storeFilename) {
        try {
            if (file == null || file.isEmpty()) {
                throw new StorageException("Failed to store empty file");
            }
            Files.createDirectories(rootLocation);
            Path destinationFile = resolveSafe(storeFilename);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (StorageException e) {
            throw e;
        } catch (Exception e) {
            throw new StorageException("Failed to store file: " + storeFilename, e);
        }
    }

    @Override
    public Resource loadAsResource(String filename) {
        try {
            Path file = resolveSafe(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new StorageFileNotFoundException("Could not find file: " + filename);
        } catch (StorageFileNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new StorageFileNotFoundException("Could not read file: " + filename, e);
        }
    }

    @Override
    public Path load(String filename) {
        return resolveSafe(filename);
    }

    @Override
    public void delete(String storeFilename) throws Exception {
        if (!StringUtils.hasText(storeFilename)) {
            return;
        }
        Path destinationFile = resolveSafe(storeFilename);
        Files.deleteIfExists(destinationFile);
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage directory: " + rootLocation, e);
        }
    }

    private Path resolveSafe(String filename) {
        if (!StringUtils.hasText(filename)) {
            throw new StorageException("Filename must not be blank");
        }
        Path resolved = this.rootLocation.resolve(filename).normalize().toAbsolutePath();
        if (!resolved.getParent().equals(this.rootLocation)) {
            throw new StorageException("Cannot access file outside storage directory");
        }
        return resolved;
    }
}
