package common;

import board.vo.FileVO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

public final class FileUtils {
    private FileUtils() {}

    private static Path attachment(FileVO file) throws IOException {
        String directory = System.getenv("BOARD_UPLOAD_DIR");
        Path root = directory == null || directory.trim().isEmpty()
                ? Paths.get(System.getProperty("user.home"), ".board-study", "uploads")
                : Paths.get(directory);
        root = root.toAbsolutePath().normalize();
        // Keep the UUID + original name convention for existing attachments.
        Path path = root.resolve(file.getSaveFileName() + file.getOriginFileName()).normalize();
        if (!root.equals(path.getParent())) {
            throw new IOException("Invalid attachment name");
        }
        return path;
    }

    public static FileVO uploadFile(MultipartFile file, int boardId) throws IOException {
        FileVO metadata = new FileVO();
        String name = file.getOriginalFilename();
        if (name == null || name.isEmpty()) {
            throw new IOException("Missing attachment name");
        }
        metadata.setOriginFileName(Paths.get(name.replace('\\', '/')).getFileName().toString());
        metadata.setSaveFileName(UUID.randomUUID().toString());
        metadata.setBoardId(boardId);
        metadata.setFileSize(Math.toIntExact(file.getSize()));
        metadata.setFileType(file.getContentType());

        Path target = attachment(metadata);
        Files.createDirectories(target.getParent());
        try (java.io.InputStream input = file.getInputStream()) {
            Files.copy(input, target);
        }
        return metadata;
    }

    public static String imgutil(FileVO file) throws IOException {
        Path path = attachment(file);
        if (!Files.isRegularFile(path)) {
            return null;
        }
        String encoded = Base64.getEncoder().encodeToString(Files.readAllBytes(path));
        return "data:" + file.getFileType() + ";base64," + encoded;
    }
}
