package com.io.stud.studio.common.file;

import com.io.stud.studio.common.exception.InvalidRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Component
public class LocalFileStorage implements FileStorage {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public String upload(MultipartFile file, String directory) {
        try {
            Path targetDir = Path.of(uploadDir, directory);
            Files.createDirectories(targetDir);

            String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String storedFilename = UUID.randomUUID() + (extension != null ? "." + extension : "");
            Path targetPath = targetDir.resolve(storedFilename);

            file.transferTo(targetPath);
            return targetPath.toString().replace('\\', '/');
        } catch (IOException e) {
            throw new InvalidRequestException("파일 업로드에 실패했습니다.", "file");
        }
    }

    @Override
    public void delete(String fileUrl) {
        try {
            Files.deleteIfExists(Path.of(fileUrl));
        } catch (IOException e) {
            log.warn("파일 삭제 실패: {}", fileUrl, e);
        }
    }
}
