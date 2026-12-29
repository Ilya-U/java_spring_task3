package ru.iliya.hotelbackoffice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.iliya.hotelbackoffice.model.Hotel;

@Schema(description = "Карточка отеля, возвращаемая API")
public class HotelResponse {

    @Schema(description = "Идентификатор отеля", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private final Long id;

    @Schema(description = "Название отеля", example = "Grand Hotel Aurora")
    private final String name;

    @Schema(description = "Описание отеля",
            example = "Современный отель в центре города с видом на набережную.")
    private final String description;

    @Schema(description = "Количество звёзд отеля", example = "5", minimum = "1", maximum = "5")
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
