package ru.iliya.hotelbackoffice.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import ru.iliya.hotelbackoffice.dto.HotelRequest;
import ru.iliya.hotelbackoffice.dto.HotelResponse;
import ru.iliya.hotelbackoffice.service.HotelService;

import java.util.List;

@Controller
public class HotelPageController {

    private final HotelService hotelService;

    public HotelPageController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/")
    public String showHotelList(Model model) {
        fillListModel(model, new HotelRequest());
        return "hotels";
    }

    @GetMapping("/api/v1/hotel/{id}")
    public String showHotelCard(@PathVariable Long id, Model model) {
        model.addAttribute("hotel", HotelResponse.from(hotelService.findById(id)));
        return "hotel";
    }

    @PostMapping("/api/v1/hotel")
    public String createHotel(
            @Valid @ModelAttribute("newHotel") HotelRequest request,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            fillListModel(model, request);
            return "hotels";
        }

        hotelService.create(request.toEntity());
        return "redirect:/";
    }

    private void fillListModel(Model model, HotelRequest form) {
        List<HotelResponse> hotels = hotelService.findAll().stream()
                .map(HotelResponse::from)
                .toList();

        model.addAttribute("hotels", hotels);
        model.addAttribute("newHotel", form);
    }
}
