package com.example.hawza.controller;

import com.example.hawza.model.ContactMessage;
import com.example.hawza.service.ContactService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {
    private final ContactService contactService;

    public HomeController(ContactService contactService) {
        this.contactService = contactService;
    }


    @GetMapping("/")
    public String homePage() {
        return "Test";  // Maps to src/main/resources/templates/Test.html
    }

    @GetMapping("/about/hawza")
    public String aboutHawza() {
        return "about-hawza";
    }

    @GetMapping("/about/faq")
    public String faqPage() {
        return "about-faq";
    }

    @GetMapping("/about/marahel")
        public String marahelPage(){
        return "about-marahel";
    }

    @GetMapping("/about/roznama")
    public String aboutRoznama() {
        return "about-roznama";
    }

    @GetMapping("/about/clubs")
    public String aboutClubs() {
        return "about-clubs";
    }


    @GetMapping("/about/contact")
    public String aboutContact(Model model) {
        // Add empty message object for form binding
        if (!model.containsAttribute("contactMessage")) {
            model.addAttribute("contactMessage", new ContactMessage());
        }
        return "about-contact";
    }

    @PostMapping("/about/contact")
    public String handleContactForm(
            @ModelAttribute("contactMessage") ContactMessage contactMessage,
            @RequestParam(value = "consent", required = false) Boolean consent,
            RedirectAttributes redirectAttributes) {

        // Validate consent
        if (consent == null || !consent) {
            redirectAttributes.addFlashAttribute("errorMessage", "يجب الموافقة على الشروط");
            return "redirect:/about/contact";
        }

        try {
            contactService.saveContactMessage(contactMessage);
            redirectAttributes.addFlashAttribute("successMessage", "تم إرسال رسالتك بنجاح!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "حدث خطأ أثناء الإرسال");
        }

        return "redirect:/about/contact";
    }
}

