package ru.iliya.hotelbackoffice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.iliya.hotelbackoffice.model.Hotel;

import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findAllByOrderByIdAsc();
}
