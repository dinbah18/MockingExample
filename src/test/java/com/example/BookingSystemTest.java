package com.example;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class BookingSystemTest {

    @Mock private RoomRepository roomRepository;
    @Mock private NotificationService notificationService;
    @Mock private TimeProvider timeProvider;
    private Room realRoom;

    @InjectMocks
    private BookingSystem bookingSystem;

    private final LocalDateTime now = LocalDateTime.of(2026, 2, 9, 10, 0);

    @BeforeEach
    void setUp() {
        when(timeProvider.getCurrentTime()).thenReturn(now);
        realRoom = new Room("r1", "Standard");
    }

    @Test
    @DisplayName("Boka rum: Framgångsrik bokning")
    void bookRoom_Success() throws NotificationException {
        when(roomRepository.findById("r1")).thenReturn(Optional.of(realRoom));

        boolean result = bookingSystem.bookRoom("r1", now.plusHours(1), now.plusHours(2));

        assertThat(result).isTrue();
        verify(roomRepository).save(any(Room.class));
        verify(notificationService).sendBookingConfirmation(any());
    }

    @Test
    @DisplayName("Boka rum: Felaktiga tider")
    void bookRoom_InvalidTimes() {
        assertThatThrownBy(() -> bookingSystem.bookRoom("r1", now.plusHours(2), now.plusHours(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Hämta lediga rum: Ska returnera lista")
    void getAvailableRooms_Success() {
        when(roomRepository.findAll()).thenReturn(Collections.singletonList(realRoom));
        var available = bookingSystem.getAvailableRooms(now.plusDays(1), now.plusDays(1).plusHours(2));
        assertThat(available).contains(realRoom);
    }

    @Test
    @DisplayName("Avboka: Returnerar false om bokning ej hittas")
    void cancelBooking_NotFound_ReturnsFalse() {
        when(roomRepository.findAll()).thenReturn(Collections.singletonList(realRoom));
        // Eftersom vi inte lagt till bokningen i rummet kommer den inte hittas
        boolean result = bookingSystem.cancelBooking("non-existent");
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Avboka: Kastar IllegalStateException i dåtid")
    void cancelBooking_InPast_ThrowsException() {
        Booking pastBooking = new Booking("b1", "r1", now.minusDays(1), now.minusDays(1).plusHours(2));
        realRoom.addBooking(pastBooking);

        when(roomRepository.findAll()).thenReturn(Collections.singletonList(realRoom));

        // Här matchar vi din kods faktiska beteende: den kastar ett fel!
        assertThatThrownBy(() -> bookingSystem.cancelBooking("b1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Kan inte avboka påbörjad eller avslutad bokning");
    }
}