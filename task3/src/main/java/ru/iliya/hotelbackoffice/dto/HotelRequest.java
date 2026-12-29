package ru.iliya.hotelbackoffice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.iliya.hotelbackoffice.model.Hotel;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HotelRequest {

    @NotBlank(message = "Укажите название отеля")
    @Size(max = 150, message = "Название не должно превышать 150 символов")
    private String name;

    @Size(max = 5000, message = "Описание не должно превышать 5000 символов")
    private String description;

    @NotNull(message = "Укажите количество звёзд")
    @Min(value = 1, message = "Минимальное количество звёзд — 1")
    @Max(value = 5, message = "Максимальное количество звёзд — 5")
    private Integer stars;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStars() {
        return stars;
    }

    public void setStars(Integer stars) {
        this.stars = stars;
    }

    public Hotel toEntity() {
        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setDescription(description);
        hotel.setStars(stars);
        return hotel;
    }
}
