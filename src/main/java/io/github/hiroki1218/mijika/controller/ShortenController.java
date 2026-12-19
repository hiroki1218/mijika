package io.github.hiroki1218.mijika.controller;

import io.github.hiroki1218.mijika.entity.Link;
import io.github.hiroki1218.mijika.service.LinkService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ShortenController {

    private final LinkService linkService;
    private final String baseUrl;

    public ShortenController(LinkService linkService, @Value("${mijika.base-url}") String baseUrl) {
        this.linkService = linkService;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/")
    public String showForm() {
        return "index";
    }

    @PostMapping("/shorten")
    public String shorten(@RequestParam String originalUrl, RedirectAttributes redirectAttributes) {
        Link link = linkService.shorten(originalUrl);
        String shortUrl = baseUrl + "/" + link.getShortCode();
        String statsUrl = baseUrl + "/stats/" + link.getStatsToken();

        redirectAttributes.addFlashAttribute("originalUrl", originalUrl);
        redirectAttributes.addFlashAttribute("shortUrl", shortUrl);
        redirectAttributes.addFlashAttribute("statsUrl", statsUrl);

        return "redirect:/";
    }
}
