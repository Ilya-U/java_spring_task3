package ru.iliya.hotelbackoffice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.iliya.hotelbackoffice.dto.HotelRequest;
import ru.iliya.hotelbackoffice.dto.HotelResponse;
import ru.iliya.hotelbackoffice.model.Hotel;
import ru.iliya.hotelbackoffice.service.HotelService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class HotelApiController {

    private final HotelService hotelService;

    public HotelApiController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/hotels")
    public List<HotelResponse> getAllHotels() {
        return hotelService.findAll().stream()
                .map(HotelResponse::from)
                .toList();
    }

    @GetMapping("/hotels/{id}")
    public HotelResponse getHotel(@PathVariable Long id) {
        return HotelResponse.from(hotelService.findById(id));
    }

    @PostMapping("/hotels")
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody HotelRequest request) {
        Hotel createdHotel = hotelService.create(request.toEntity());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdHotel.getId())
                .toUri();

        return ResponseEntity.created(location).body(HotelResponse.from(createdHotel));
    }

    @PutMapping({"/hotel/{id}", "/hotels/{id}"})
    public HotelResponse updateHotel(@PathVariable Long id, @Valid @RequestBody HotelRequest request) {
        Hotel updatedHotel = hotelService.update(id, request.toEntity());
        return HotelResponse.from(updatedHotel);
    }

    @DeleteMapping({"/hotel/{id}", "/hotels/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHotel(@PathVariable Long id) {
        hotelService.delete(id);
    }
}
