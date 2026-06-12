package com.ckan.urlShortener.controller;

import com.ckan.urlShortener.urlService.urlService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class urlController {

    private final urlService urlService;

    @GetMapping("/")
    String index(Model model){
        model.addAttribute("urls", urlService.getAllUrls());
        return "index";
    }

    @PostMapping("/shorten")
    String shortenUrl(@RequestParam("url") String originalUrl, HttpServletRequest request, RedirectAttributes redirectAttributes){

        try{
            if(!isValidUrl(originalUrl)){
                redirectAttributes.addFlashAttribute("error", "Please Enter valid URL");
                return "redirect:/";
            }

            var url = urlService.shortenUrl(originalUrl);
            var baseUrl = getBaseUrl(request);
            var shortUrl = String.format("%s/%s", baseUrl, url.getShortCode());

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("shortUrl", shortUrl);
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("error", "Something went wrong");
        }
        return "redirect:/";
    }

    @GetMapping("/{shortCode}")
    public String redirectToOriginalUrl(@PathVariable String shortCode){
        var originalUrl = urlService.getOriginalUrl(shortCode);
        return originalUrl.map(url -> "redirect:" + url.getOriginalUrl())
                .orElse("redirect:/");
    }

    @PostMapping("/delete/{id}")
    public String deleteUrl(@PathVariable Long id, RedirectAttributes redirectAttributes){
        try{
            urlService.deleteUrl(id);
            redirectAttributes.addFlashAttribute("success", "URL deleted successfully");
            return "redirect:/";
        }catch (Exception e){
            redirectAttributes.addFlashAttribute("error", "Something went wrong");
        }

        return "redirect:/";
    }

    private String getBaseUrl(HttpServletRequest request) {
        return String.format("%s://%s:%s", request.getScheme(), request.getServerName(), request.getServerPort());
    }

    private boolean isValidUrl(String url) {
        return Objects.nonNull(url) && (url.startsWith("http://") || url.startsWith("https://"));
    }

}
