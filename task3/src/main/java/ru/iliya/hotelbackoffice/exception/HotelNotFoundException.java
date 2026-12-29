package ru.iliya.hotelbackoffice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class HotelNotFoundException extends RuntimeException {

    public HotelNotFoundException(Long id) {
        super("Отель с id=%d не найден".formatted(id));
    }
}
