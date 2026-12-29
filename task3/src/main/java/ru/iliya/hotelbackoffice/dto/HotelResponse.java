package ru.iliya.hotelbackoffice.dto;

import ru.iliya.hotelbackoffice.model.Hotel;

public class HotelResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final int stars;

    public HotelResponse(Long id, String name, String description, int stars) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.stars = stars;
    }

    public static HotelResponse from(Hotel hotel) {
        return new HotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getStars()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getStars() {
        return stars;
    }
}
