package ru.iliya.hotelbackoffice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.iliya.hotelbackoffice.dto.HotelRequest;
import ru.iliya.hotelbackoffice.dto.HotelResponse;
import ru.iliya.hotelbackoffice.model.Hotel;
import ru.iliya.hotelbackoffice.service.HotelService;

@RestController
@RequestMapping("/api/v1/hotel")
public class HotelApiController {

    private final HotelService hotelService;

    public HotelApiController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @PutMapping("/{id}")
    public HotelResponse updateHotel(@PathVariable Long id, @Valid @RequestBody HotelRequest request) {
        Hotel updatedHotel = hotelService.update(id, request.toEntity());
        return HotelResponse.from(updatedHotel);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHotel(@PathVariable Long id) {
        hotelService.delete(id);
    }
}
