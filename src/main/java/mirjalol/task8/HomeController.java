package mirjalol.task8;

import lombok.experimental.PackagePrivate;
import org.apache.catalina.loader.ResourceEntry;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Controller
public class HomeController {
    private final Path root = Path.of(System.getProperty("user.home"),"Desktop","uploads");
    @GetMapping("/home")
    public String  home() {
        return "home";
    }
    @PostMapping("/books/upload")
    @ResponseBody
    public String upload(@RequestParam("files") MultipartFile[] files, @ModelAttribute BookCreated dto) throws IOException {
        for (MultipartFile file : files) {
            System.out.println(dto.getBookName());
            String newName = UUID.randomUUID() + "." + StringUtils.getFilenameExtension(file.getOriginalFilename());
            Path path = root.resolve(Objects.requireNonNull(newName));
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

        }
        return "redirect:/home";
    }
    @GetMapping("/books/download/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> download(@PathVariable String filename) {
        FileSystemResource fileSystemResource = new FileSystemResource(root.resolve(filename));
        return  ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition","attachment; filename =\""+filename+"\"")
                .body(fileSystemResource);
    }
}
