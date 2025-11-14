package com.example.managementmusicapp.service.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path rootLocation; // Thư mục gốc (./uploads)

    // Tự động tiêm giá trị từ application.properties
    public FileStorageService(@Value("${file.upload-dir}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir);
        // Tạo thư mục gốc nếu chưa tồn tại
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Không thể khởi tạo thư mục upload", e);
        }
    }

    /**
     * Lưu file
     *
     * @param file         File nhận từ request
     * @param subDirectory Thư mục con (ví dụ: "images" hoặc "audio")
     * @return Đường dẫn web tương đối (ví dụ: /uploads/images/file.jpg)
     */
    public String storeFile(MultipartFile file, String subDirectory) {
        if (file.isEmpty()) {
            return null; // Bỏ qua nếu không có file
        }

        try {
            // 1. Tạo thư mục con (ví dụ: ./uploads/images)
            Path destinationDirectory = rootLocation.resolve(subDirectory);
            Files.createDirectories(destinationDirectory);

            // 2. Chuẩn hóa tên file (lấy tên gốc)
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());

            // 3. Tạo tên file độc nhất (UUID + tên gốc)
            // Ví dụ: 123e4567-e89b-12d3-a456-426614174000_artist-photo.jpg
            String uniqueFilename = UUID.randomUUID().toString() + "_" + originalFilename;

            // 4. Tạo đường dẫn đến file đích
            Path destinationFile = destinationDirectory.resolve(uniqueFilename)
                    .normalize().toAbsolutePath();

            // 5. Copy file vào thư mục đích
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // 6. Trả về đường dẫn web (cho DB)
            // Ví dụ: /uploads/images/123e4567_artist-photo.jpg
            return "/uploads/" + subDirectory + "/" + uniqueFilename;

        } catch (IOException e) {
            throw new RuntimeException("Lưu file thất bại: " + e.getMessage(), e);
        }
    }

    /**
     * Xóa một file vật lý dựa trên đường dẫn web
     *
     * @param fileUrl Đường dẫn web lưu trong DB (ví dụ: /uploads/images/file.jpg)
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty() || !fileUrl.startsWith("/uploads/")) {
            // Không làm gì nếu URL không hợp lệ
            return;
        }

        try {
            // 1. Lấy đường dẫn tương đối (ví dụ: "images/file.jpg")
            // bằng cách xóa "/uploads/" (7 ký tự) ở đầu
            String relativePath = fileUrl.substring("/uploads/".length());

            // 2. Tạo đường dẫn vật lý đầy đủ
            // (ví dụ: ./uploads/images/file.jpg)
            Path filePath = this.rootLocation.resolve(relativePath).normalize();

            // 3. Xóa file nếu nó tồn tại
            Files.deleteIfExists(filePath);

        } catch (IOException e) {
            // (Nên log lỗi này ra)
            System.err.println("Không thể xóa file: " + fileUrl + ". Lỗi: " + e.getMessage());
        }
    }
}
