package ru.iliya.hotelbackoffice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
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
@Tag(name = "Отели", description = "Просмотр, создание, обновление и удаление карточек отелей")
public class HotelApiController {

    private static final String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;
    private static final String ID_DESCRIPTION = "Идентификатор отеля";

    private final HotelService hotelService;

    public HotelApiController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/hotels")
    @Operation(summary = "Получить список отелей", operationId = "getAllHotels")
    @ApiResponse(responseCode = "200", description = "Отели отсортированы по возрастанию идентификатора")
    public List<HotelResponse> getAllHotels() {
        return hotelService.findAll().stream()
                .map(HotelResponse::from)
                .toList();
    }

    @GetMapping("/hotels/{id}")
    @Operation(summary = "Получить отель по идентификатору", operationId = "getHotelById")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карточка отеля найдена"),
            @ApiResponse(responseCode = "400", description = "Идентификатор отеля имеет неверный формат",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Отель не найден",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public HotelResponse getHotel(
            @Parameter(description = ID_DESCRIPTION, example = "1")
            @PathVariable Long id
    ) {
        return HotelResponse.from(hotelService.findById(id));
    }

    @PostMapping("/hotels")
    @Operation(summary = "Создать отель", operationId = "createHotel")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Отель создан, ссылка на него возвращается в заголовке Location"),
            @ApiResponse(responseCode = "400", description = "Тело запроса не прошло валидацию",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody HotelRequest request) {
        Hotel createdHotel = hotelService.create(request.toEntity());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdHotel.getId())
                .toUri();

        return ResponseEntity.created(location).body(HotelResponse.from(createdHotel));
    }

    @PutMapping("/hotels/{id}")
    @Operation(summary = "Обновить отель", operationId = "updateHotel",
            description = "Полностью заменяет название, описание и количество звёзд отеля")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Отель обновлён"),
            @ApiResponse(responseCode = "400", description = "Тело запроса не прошло валидацию",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Отель не найден",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public HotelResponse updateHotel(
            @Parameter(description = ID_DESCRIPTION, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody HotelRequest request
    ) {
        return updateHotelInternal(id, request);
    }

    @PutMapping("/hotel/{id}")
    @Operation(summary = "Обновить отель из HTML-карточки", operationId = "updateHotelFromPage",
            description = "Маршрут используется JavaScript готового шаблона hotel.html")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Отель обновлён"),
            @ApiResponse(responseCode = "400", description = "Тело запроса не прошло валидацию",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Отель не найден",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public HotelResponse updateHotelFromPage(
            @Parameter(description = ID_DESCRIPTION, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody HotelRequest request
    ) {
        return updateHotelInternal(id, request);
    }

    @DeleteMapping("/hotels/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить отель", operationId = "deleteHotel")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Отель удалён"),
            @ApiResponse(responseCode = "400", description = "Идентификатор отеля имеет неверный формат",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Отель не найден",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public void deleteHotel(
            @Parameter(description = ID_DESCRIPTION, example = "1")
            @PathVariable Long id
    ) {
        hotelService.delete(id);
    }

    @DeleteMapping("/hotel/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить отель из HTML-списка", operationId = "deleteHotelFromPage",
            description = "Маршрут используется JavaScript готового шаблона hotels.html")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Отель удалён"),
            @ApiResponse(responseCode = "400", description = "Идентификатор отеля имеет неверный формат",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Отель не найден",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public void deleteHotelFromPage(
            @Parameter(description = ID_DESCRIPTION, example = "1")
            @PathVariable Long id
    ) {
        hotelService.delete(id);
    }

    private HotelResponse updateHotelInternal(Long id, HotelRequest request) {
        Hotel updatedHotel = hotelService.update(id, request.toEntity());
        return HotelResponse.from(updatedHotel);
    }
}
