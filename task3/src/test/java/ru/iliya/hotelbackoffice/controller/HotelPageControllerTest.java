package ru.iliya.hotelbackoffice.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.iliya.hotelbackoffice.dto.HotelRequest;
import ru.iliya.hotelbackoffice.dto.HotelResponse;
import ru.iliya.hotelbackoffice.exception.HotelNotFoundException;
import ru.iliya.hotelbackoffice.model.Hotel;
import ru.iliya.hotelbackoffice.service.HotelService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(HotelPageController.class)
class HotelPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HotelService hotelService;

    @Test
    void showHotelList_returnsHotelsViewWithFormAndItems() throws Exception {
        when(hotelService.findAll()).thenReturn(List.of(
                hotel(1L, "Grand Hotel Aurora", "Вид на набережную", 5)
        ));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("hotels"))
                .andExpect(model().attributeExists("hotels", "newHotel"))
                .andExpect(model().attribute("newHotel", instanceOf(HotelRequest.class)))
                .andExpect(model().attribute("hotels", hasSize(1)));
    }

    @Test
    void showHotelCard_returnsHotelViewWithDetails() throws Exception {
        when(hotelService.findById(4L))
                .thenReturn(hotel(4L, "Sunrise Park", "Семейный отель", 4));

        MvcResult result = mockMvc.perform(get("/api/v1/hotel/4"))
                .andExpect(status().isOk())
                .andExpect(view().name("hotel"))
                .andReturn();

        HotelResponse hotel = (HotelResponse) result.getModelAndView().getModel().get("hotel");
        assertThat(hotel.getId()).isEqualTo(4L);
        assertThat(hotel.getName()).isEqualTo("Sunrise Park");
        assertThat(hotel.getDescription()).isEqualTo("Семейный отель");
        assertThat(hotel.getStars()).isEqualTo(4);
    }

    @Test
    void showHotelCard_whenMissing_returnsNotFound() throws Exception {
        when(hotelService.findById(404L)).thenThrow(new HotelNotFoundException(404L));

        mockMvc.perform(get("/api/v1/hotel/404"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createHotel_validForm_redirectsToListAndCreatesHotel() throws Exception {
        mockMvc.perform(post("/api/v1/hotel")
                        .param("name", "Aurora Palace")
                        .param("description", "Новый отель")
                        .param("stars", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        ArgumentCaptor<Hotel> captor = ArgumentCaptor.forClass(Hotel.class);
        verify(hotelService).create(captor.capture());

        Hotel created = captor.getValue();
        assertThat(created.getId()).isNull();
        assertThat(created.getName()).isEqualTo("Aurora Palace");
        assertThat(created.getDescription()).isEqualTo("Новый отель");
        assertThat(created.getStars()).isEqualTo(4);
    }

    @Test
    void createHotel_invalidForm_returnsHotelsViewWithBindingErrors() throws Exception {
        when(hotelService.findAll()).thenReturn(List.of());

        mockMvc.perform(post("/api/v1/hotel")
                        .param("name", "   ")
                        .param("description", "Описание")
                        .param("stars", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("hotels"))
                .andExpect(model().attributeExists("hotels"))
                .andExpect(model().attributeHasFieldErrors("newHotel", "name", "stars"));

        verify(hotelService, never()).create(any(Hotel.class));
    }

    @Test
    void createHotel_nonNumericStars_returnsHotelsViewWithTypeMismatch() throws Exception {
        when(hotelService.findAll()).thenReturn(List.of());

        mockMvc.perform(post("/api/v1/hotel")
                        .param("name", "Aurora Palace")
                        .param("description", "Описание")
                        .param("stars", "five"))
                .andExpect(status().isOk())
                .andExpect(view().name("hotels"))
                .andExpect(model().attributeHasFieldErrors("newHotel", "stars"));

        verify(hotelService, never()).create(any(Hotel.class));
    }

    private Hotel hotel(Long id, String name, String description, int stars) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setName(name);
        hotel.setDescription(description);
        hotel.setStars(stars);
        return hotel;
    }
}
