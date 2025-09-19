package vn.iotstar.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import vn.iotstar.entity.Category;
import vn.iotstar.service.CategoryServices;
import vn.iotstar.util.FileUploadUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    @Autowired
    private CategoryServices categoryService;

    // Hiển thị danh sách với tìm kiếm và phân trang
    @GetMapping
    public String listCategories(Model model,
                                 @RequestParam(name = "name", required = false) String name,
                                 @RequestParam(name = "page", defaultValue = "0") int page,
                                 @RequestParam(name = "size", defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Category> categoryPage;

        if (name != null && !name.trim().isEmpty()) {
            categoryPage = categoryService.findByNameContainingIgnoreCase(name.trim(), pageable);
        } else {
            categoryPage = categoryService.findAll(pageable);
        }

        model.addAttribute("categories", categoryPage.getContent());
        model.addAttribute("categoryPage", categoryPage);
        model.addAttribute("name", name);

        return "admin/categories/list";
    }

    // Thêm mới Category
    @PostMapping("/add")
    public String addCategory(@RequestParam("name") String name,
                              @RequestParam("img") MultipartFile imgFile,
                              @RequestParam(value = "status", required = false) String status) throws IOException {
        Category category = new Category();
        category.setName(name);
        category.setStatus(status != null);

        if (!imgFile.isEmpty()) {
            String fileName = StringUtils.cleanPath(imgFile.getOriginalFilename());
            String uploadDir = System.getProperty("user.dir") + "/upload"; 
            FileUploadUtil.saveFile(uploadDir, fileName, imgFile);
            category.setImg(fileName);
        } else {
            category.setImg("default.png");
        }

        categoryService.save(category);
        return "redirect:/admin/categories";
    }

    // Sửa Category
    @PostMapping("/edit")
    public String editCategory(@RequestParam("id") Integer id,
                               @RequestParam("name") String name,
                               @RequestParam("img") MultipartFile imgFile,
                               @RequestParam(value = "status", required = false) String status) throws IOException {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isPresent()) {
            Category category = opt.get();
            category.setName(name);
            category.setStatus(status != null);

            if (!imgFile.isEmpty()) {
                String fileName = StringUtils.cleanPath(imgFile.getOriginalFilename());
                String uploadDir = System.getProperty("user.dir") + "/upload"; 
                FileUploadUtil.saveFile(uploadDir, fileName, imgFile);
                category.setImg(fileName);
            }
            categoryService.save(category);
        }
        return "redirect:/admin/categories";
    }

    
    // Xóa Category
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            // 1. Kiểm tra category có tồn tại trong DB
            Optional<Category> optionalCategory = categoryService.findById(id);
            if (optionalCategory.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Category không tồn tại hoặc đã bị xóa trước đó.");
                return "redirect:/admin/categories";
            }

            Category category = optionalCategory.get();

            // 2. Kiểm tra và xóa file ảnh nếu tồn tại
            if (category.getImg() != null && !category.getImg().isEmpty()) {
                String uploadDir = "upload/";  // Thư mục lưu ảnh
                Path imgPath = Paths.get(uploadDir + category.getImg());

                if (Files.exists(imgPath)) {
                    Files.delete(imgPath); // Xóa file ảnh
                } else {
                    System.out.println("Ảnh không tồn tại: " + imgPath.toString());
                }
            }

            // 3. Xóa category trong DB
            categoryService.deleteById(id);

            redirectAttributes.addFlashAttribute("successMessage", "Xóa Category thành công!");
            return "redirect:/admin/categories";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đã xảy ra lỗi khi xóa: " + e.getMessage());
            return "redirect:/admin/categories";
        }
    }



    

}
