package ru.iliya.hotelbackoffice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.iliya.hotelbackoffice.exception.HotelNotFoundException;
import ru.iliya.hotelbackoffice.model.Hotel;
import ru.iliya.hotelbackoffice.repository.HotelRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    public List<Hotel> findAll() {
        return hotelRepository.findAllByOrderByIdAsc();
    }

    public Hotel findById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(id));
    }

    @Transactional
    public Hotel create(Hotel hotel) {
        hotel.setId(null);
        return hotelRepository.save(hotel);
    }

    @Transactional
    public Hotel update(Long id, Hotel changes) {
        Hotel hotel = findById(id);
        hotel.setName(changes.getName());
        hotel.setDescription(changes.getDescription());
        hotel.setStars(changes.getStars());
        return hotel;
    }

    @Transactional
    public void delete(Long id) {
        Hotel hotel = findById(id);
        hotelRepository.delete(hotel);
    }
}
