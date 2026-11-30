package com.roomfinder.controller;
import com.roomfinder.model.*;
import com.roomfinder.repository.*;
import com.roomfinder.service.RankingService;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ListingController {
    private final ListingRepository listings;
    private final InquiryRepository inquiries;
    private final RankingService ranking;
    public ListingController(ListingRepository l, InquiryRepository i, RankingService r) { listings = l; inquiries = i; ranking = r; }

    @GetMapping("/")
    public String home(@RequestParam(name = "city", required = false) String city, @RequestParam(name = "type", required = false) String type,
                       @RequestParam(name = "budget", required = false) Integer budget, @RequestParam(name = "landmark", required = false) String landmark,
                       @RequestParam(name = "amenities", required = false) List<String> amenities, Model m) {
        List<Listing> found = listings.findAll().stream()
            .filter(l -> city == null || city.isBlank() || l.getCity().equalsIgnoreCase(city))
            .filter(l -> type == null || type.isBlank() || l.getRoomType().equalsIgnoreCase(type)).toList();
        m.addAttribute("results", ranking.rank(found, budget, landmark == null || landmark.isBlank() ? null : landmark, amenities));
        m.addAttribute("landmarks", RankingService.LANDMARKS.keySet());
        m.addAttribute("q", Map.of("city", city == null ? "" : city, "type", type == null ? "" : type,
                "budget", budget == null ? "" : budget, "landmark", landmark == null ? "" : landmark));
        m.addAttribute("cities", List.of("Butwal", "Pokhara", "Kathmandu"));
        m.addAttribute("types", List.of("Single room", "Shared room", "Flat", "Studio"));
        m.addAttribute("amenityOptions", List.of("Wi-Fi", "Water", "Parking", "Furnished", "Balcony", "Attached bath"));
        return "index";
    }

    @GetMapping("/listings/{id}")
    public String detail(@PathVariable("id") Long id, Model m) {
        Listing l = listings.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        m.addAttribute("l", l);
        m.addAttribute("similar", listings.findAll().stream()
            .filter(o -> !o.getId().equals(id) && o.getCity().equals(l.getCity())).limit(3).toList());
        return "detail";
    }

    @PostMapping("/listings/{id}/inquiry")
    public String inquire(@PathVariable("id") Long id, @RequestParam("name") String name, @RequestParam("email") String email,
                          @RequestParam("phone") String phone, @RequestParam("message") String message, RedirectAttributes ra) {
        Listing l = listings.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Inquiry q = new Inquiry();
        q.setListing(l); q.setName(name); q.setEmail(email); q.setPhone(phone); q.setMessage(message);
        inquiries.save(q);
        ra.addFlashAttribute("sent", "Inquiry sent to " + l.getOwnerName() + ".");
        return "redirect:/listings/" + id;
    }
}
