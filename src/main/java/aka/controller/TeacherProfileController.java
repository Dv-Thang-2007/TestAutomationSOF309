package aka.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import aka.dto.teacher.TeacherProfileForm;
import aka.model.Teacher;
import aka.model.User;
import aka.service.CloudinaryService;
import aka.service.TeacherService;
import aka.service.UserService;
import aka.util.FileUploadUtils;
import aka.util.SecurityUtils;
import aka.util.StringUtils;
import aka.util.ValidationUtils;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Controller
@RequestMapping("/teacher")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeacherProfileController {

    UserService userService;
    TeacherService teacherService;
    CloudinaryService cloudinaryService;

    @GetMapping("/profile")
    public String index(Model model) {
        User currentUser = SecurityUtils.getUser();
        Teacher teacher = SecurityUtils.getTeacher();

        String maskedEmail = StringUtils.mask(currentUser != null ? currentUser.getUsername() : "");

        model.addAttribute("teacher", teacher);
        model.addAttribute("maskedEmail", maskedEmail);
        return "teacher/profile/index";
    }

    @PostMapping("/profile")
    public String update(@Valid @ModelAttribute("teacherProfileForm") TeacherProfileForm form,
                         BindingResult bindingResult,
                         @RequestParam(value = "address", required = false) String address,
                         @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
                         Model model) {
        User currentUser = SecurityUtils.getUser();
        Teacher teacher = SecurityUtils.getTeacher();

        String errorMsg = ValidationUtils.getFirstError(bindingResult);
        if (errorMsg != null) {
            model.addAttribute("error", errorMsg);
            model.addAttribute("teacher", teacher);
            model.addAttribute("maskedEmail", StringUtils.mask(currentUser != null ? currentUser.getUsername() : ""));
            return "teacher/profile/index";
        }

        if (teacher != null) {
            teacher.setName(form.getName().trim());
            teacher.setPhone(form.getPhone());
            teacher.setAddress(address);
            teacherService.save(teacher);
        }

        if (currentUser != null && avatarFile != null && !avatarFile.isEmpty()) {
            try {
                String avatarPath = cloudinaryService.uploadImage(avatarFile, "avatars");
                if (avatarPath == null) {
                    avatarPath = FileUploadUtils.save(avatarFile, "avatars", "avatar");
                }
                if (avatarPath != null) {
                    currentUser.setAvatarUrl(avatarPath);
                    userService.save(currentUser);
                }
            } catch (Exception e) {
                model.addAttribute("error", "Lỗi khi tải ảnh đại diện: " + e.getMessage());
            }
        }

        model.addAttribute("success", "Cập nhật hồ sơ cá nhân thành công!");
        model.addAttribute("teacher", teacher);
        model.addAttribute("maskedEmail", StringUtils.mask(currentUser != null ? currentUser.getUsername() : ""));

        return "teacher/profile/index";
    }
}
