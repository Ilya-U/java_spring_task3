package ru.iliya.hotelbackoffice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.iliya.hotelbackoffice.exception.HotelNotFoundException;
import ru.iliya.hotelbackoffice.model.Hotel;
import ru.iliya.hotelbackoffice.repository.HotelRepository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @InjectMocks
    private HotelService hotelService;

    @Test
    void findAll_returnsHotelsOrderedById() {
        List<Hotel> hotels = List.of(hotel(1L, "Aurora", 5), hotel(2L, "Sunrise", 4));
        when(hotelRepository.findAllByOrderByIdAsc()).thenReturn(hotels);

        assertThat(hotelService.findAll()).containsExactlyElementsOf(hotels);
        verify(hotelRepository).findAllByOrderByIdAsc();
    }

    @Test
    void findById_returnsExistingHotel() {
        Hotel hotel = hotel(3L, "Old Town Inn", 3);
        when(hotelRepository.findById(3L)).thenReturn(Optional.of(hotel));

        assertThat(hotelService.findById(3L)).isSameAs(hotel);
    }

    @Test
    void findById_missingHotel_throwsNotFound() {
        when(hotelRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> hotelService.findById(99L))
                .isInstanceOf(HotelNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_clearsClientIdAndSavesHotel() {
        Hotel input = hotel(42L, "New Hotel", 4);
        AtomicReference<Long> idAtSave = new AtomicReference<>();
        when(hotelRepository.save(any(Hotel.class))).thenAnswer(invocation -> {
            Hotel saved = invocation.getArgument(0);
            idAtSave.set(saved.getId());
            saved.setId(10L);
            return saved;
        });

        Hotel created = hotelService.create(input);

        assertThat(idAtSave.get()).isNull();
        assertThat(created.getId()).isEqualTo(10L);
        verify(hotelRepository).save(input);
    }

    @Test
    void update_changesOnlyEditableFields() {
        Hotel existing = hotel(5L, "Old name", 2);
        existing.setDescription("Old description");
        Hotel changes = hotel(999L, "Fresh name", 5);
        changes.setDescription("Fresh description");
        when(hotelRepository.findById(5L)).thenReturn(Optional.of(existing));

        Hotel updated = hotelService.update(5L, changes);

        assertThat(updated).isSameAs(existing);
        assertThat(updated.getId()).isEqualTo(5L);
        assertThat(updated.getName()).isEqualTo("Fresh name");
        assertThat(updated.getDescription()).isEqualTo("Fresh description");
        assertThat(updated.getStars()).isEqualTo(5);
        verify(hotelRepository, never()).save(any(Hotel.class));
    }

    @Test
    void update_missingHotel_throwsNotFound() {
        when(hotelRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> hotelService.update(77L, hotel(null, "Name", 3)))
                .isInstanceOf(HotelNotFoundException.class)
                .hasMessageContaining("77");
    }

    @Test
    void delete_existingHotel_deletesEntity() {
        Hotel hotel = hotel(8L, "Harbour View", 4);
        when(hotelRepository.findById(8L)).thenReturn(Optional.of(hotel));

        hotelService.delete(8L);

        verify(hotelRepository).delete(hotel);
    }

    @Test
    void delete_missingHotel_throwsNotFoundAndDoesNotDelete() {
        when(hotelRepository.findById(123L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> hotelService.delete(123L))
                .isInstanceOf(HotelNotFoundException.class)
                .hasMessageContaining("123");

        verify(hotelRepository, never()).delete(any(Hotel.class));
    }

    private Hotel hotel(Long id, String name, int stars) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setName(name);
        hotel.setDescription(name + " description");
        hotel.setStars(stars);
        return hotel;
    }
}
