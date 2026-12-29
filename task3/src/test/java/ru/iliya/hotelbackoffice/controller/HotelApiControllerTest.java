package ru.iliya.hotelbackoffice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.iliya.hotelbackoffice.exception.ApiExceptionHandler;
import ru.iliya.hotelbackoffice.exception.HotelNotFoundException;
import ru.iliya.hotelbackoffice.model.Hotel;
import ru.iliya.hotelbackoffice.service.HotelService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HotelApiController.class)
@Import(ApiExceptionHandler.class)
class HotelApiControllerTest {

    private static final String HOTELS_URL = "/api/v1/hotels";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private HotelService hotelService;

    @Test
    void getAllHotels_returnsHotelList() throws Exception {
        when(hotelService.findAll()).thenReturn(List.of(
                hotel(1L, "Grand Hotel Aurora", "Вид на набережную", 5),
                hotel(2L, "Sunrise Park", "Рядом с парком", 4)
        ));

        mockMvc.perform(get(HOTELS_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Grand Hotel Aurora"))
                .andExpect(jsonPath("$[0].stars").value(5))
                .andExpect(jsonPath("$[1].name").value("Sunrise Park"));
    }

    @Test
    void getHotel_whenExists_returnsHotel() throws Exception {
        when(hotelService.findById(1L))
                .thenReturn(hotel(1L, "Grand Hotel Aurora", "Вид на набережную", 5));

        mockMvc.perform(get(HOTELS_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Grand Hotel Aurora"))
                .andExpect(jsonPath("$.description").value("Вид на набережную"))
                .andExpect(jsonPath("$.stars").value(5));
    }

    @Test
    void getHotel_whenMissing_returnsNotFoundProblem() throws Exception {
        when(hotelService.findById(99L)).thenThrow(new HotelNotFoundException(99L));

        mockMvc.perform(get(HOTELS_URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Отель не найден"))
                .andExpect(jsonPath("$.detail", containsString("99")));
    }

    @Test
    void getHotel_withNonNumericId_returnsBadRequestProblem() throws Exception {
        mockMvc.perform(get(HOTELS_URL + "/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Некорректный параметр запроса"))
                .andExpect(jsonPath("$.detail", containsString("id")));

        verifyNoInteractions(hotelService);
    }

    @Test
    void createHotel_validRequest_returnsCreatedHotelWithLocation() throws Exception {
        Hotel created = hotel(12L, "Aurora Palace", "Новый отель", 4);
        when(hotelService.create(any(Hotel.class))).thenReturn(created);

        mockMvc.perform(post(HOTELS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(
                                "name", "Aurora Palace",
                                "description", "Новый отель",
                                "stars", 4
                        )))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/hotels/12")))
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.name").value("Aurora Palace"))
                .andExpect(jsonPath("$.stars").value(4));

        ArgumentCaptor<Hotel> captor = ArgumentCaptor.forClass(Hotel.class);
        verify(hotelService).create(captor.capture());
        assertThat(captor.getValue().getId()).isNull();
        assertThat(captor.getValue().getName()).isEqualTo("Aurora Palace");
        assertThat(captor.getValue().getDescription()).isEqualTo("Новый отель");
        assertThat(captor.getValue().getStars()).isEqualTo(4);
    }

    @Test
    void createHotel_invalidRequest_returnsValidationProblem() throws Exception {
        mockMvc.perform(post(HOTELS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \",\"stars\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Ошибка валидации"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.stars").exists());

        verifyNoInteractions(hotelService);
    }

    @Test
    void createHotel_malformedJson_returnsBadRequestProblem() throws Exception {
        mockMvc.perform(post(HOTELS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Некорректный JSON"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void updateHotel_validRequest_returnsUpdatedHotel() throws Exception {
        Hotel updated = hotel(7L, "Renamed Hotel", "Обновлённое описание", 5);
        when(hotelService.update(eq(7L), any(Hotel.class))).thenReturn(updated);

        mockMvc.perform(put(HOTELS_URL + "/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(
                                "name", "Renamed Hotel",
                                "description", "Обновлённое описание",
                                "stars", 5
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Renamed Hotel"))
                .andExpect(jsonPath("$.description").value("Обновлённое описание"))
                .andExpect(jsonPath("$.stars").value(5));

        ArgumentCaptor<Hotel> captor = ArgumentCaptor.forClass(Hotel.class);
        verify(hotelService).update(eq(7L), captor.capture());
        assertThat(captor.getValue().getId()).isNull();
        assertThat(captor.getValue().getStars()).isEqualTo(5);
    }

    @Test
    void updateHotel_fromHtmlTemplate_ignoresClientSuppliedId() throws Exception {
        Hotel updated = hotel(7L, "Renamed Hotel", "Обновлённое описание", 4);
        when(hotelService.update(eq(7L), any(Hotel.class))).thenReturn(updated);

        mockMvc.perform(put("/api/v1/hotel/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(
                                "id", "7",
                                "name", "Renamed Hotel",
                                "description", "Обновлённое описание",
                                "stars", 4
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.stars").value(4));

        ArgumentCaptor<Hotel> captor = ArgumentCaptor.forClass(Hotel.class);
        verify(hotelService).update(eq(7L), captor.capture());
        assertThat(captor.getValue().getId()).isNull();
    }

    @Test
    void updateHotel_invalidRequest_returnsValidationProblem() throws Exception {
        mockMvc.perform(put(HOTELS_URL + "/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Renamed Hotel\",\"stars\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Ошибка валидации"))
                .andExpect(jsonPath("$.errors.stars").exists());

        verifyNoInteractions(hotelService);
    }

    @Test
    void updateHotel_whenMissing_returnsNotFoundProblem() throws Exception {
        when(hotelService.update(eq(100L), any(Hotel.class)))
                .thenThrow(new HotelNotFoundException(100L));

        mockMvc.perform(put(HOTELS_URL + "/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("name", "Hotel", "description", "Text", "stars", 3)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Отель не найден"))
                .andExpect(jsonPath("$.detail", containsString("100")));
    }

    @Test
    void deleteHotel_returnsNoContent() throws Exception {
        mockMvc.perform(delete(HOTELS_URL + "/7"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(hotelService).delete(7L);
    }

    @Test
    void deleteHotel_fromHtmlTemplate_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/hotel/7"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(hotelService).delete(7L);
    }

    @Test
    void deleteHotel_whenMissing_returnsNotFoundProblem() throws Exception {
        doThrow(new HotelNotFoundException(77L)).when(hotelService).delete(77L);

        mockMvc.perform(delete(HOTELS_URL + "/77"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Отель не найден"))
                .andExpect(jsonPath("$.detail", containsString("77")));
    }

    private String json(Object... keyValues) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            body.put((String) keyValues[i], keyValues[i + 1]);
        }
        return objectMapper.writeValueAsString(body);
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
