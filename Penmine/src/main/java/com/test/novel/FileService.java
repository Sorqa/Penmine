package com.test.novel;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileService {

    private static final String BASE_DIR = "c:" + File.separator + "penorama_test" + File.separator + "Penorama"
            + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "static"
            + File.separator + "img" + File.separator;

    public String saveFile(MultipartFile file, String folder) throws IOException {
        Path folderPath = Paths.get(BASE_DIR, folder);
        Files.createDirectories(folderPath);

        String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = folderPath.resolve(filename);
        file.transferTo(filePath.toFile());

        return filename;
    }

    public void deleteFile(String filename) {
        if (filename != null) {
            File file = new File(BASE_DIR + "cover" + File.separator + filename);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (!deleted) {
                    throw new RuntimeException("파일 삭제 실패: " + filename);
                }
            }
        }
    }
}
