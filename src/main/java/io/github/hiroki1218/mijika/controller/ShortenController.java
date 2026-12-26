package io.github.hiroki1218.mijika.controller;

import io.github.hiroki1218.mijika.entity.Link;
import io.github.hiroki1218.mijika.form.ShortenForm;
import io.github.hiroki1218.mijika.service.LinkService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ShortenController {

    private final LinkService linkService;
    private final String baseUrl;

    public ShortenController(LinkService linkService, @Value("${mijika.base-url}") String baseUrl) {
        this.linkService = linkService;
        this.baseUrl = baseUrl;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/")
    public String showForm(ShortenForm shortenForm) {
        return "index";
    }

    @GetMapping("/{shortCode:[a-zA-Z0-9]{6}}")
    public String redirect(@PathVariable String shortCode) {
        return "redirect:" + linkService.getOriginalUrl(shortCode);
    }

    @PostMapping("/")
    public String shorten(
        @Valid ShortenForm shortenForm,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "index";
        }

        Link link = linkService.shorten(shortenForm.getOriginalUrl());
        String shortUrl = baseUrl + "/" + link.getShortCode();
        String statsUrl = baseUrl + "/stats/" + link.getStatsToken();

        redirectAttributes.addFlashAttribute("originalUrl", shortenForm.getOriginalUrl());
        redirectAttributes.addFlashAttribute("shortUrl", shortUrl);
        redirectAttributes.addFlashAttribute("statsUrl", statsUrl);

        return "redirect:/";
    }
}
