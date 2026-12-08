package com.jerzymaj.flightbooking.models;

import com.jerzymaj.flightbooking.models.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reservations_flight_seat",
                columnNames = {"flight_id", "seat_number"}
        ))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Builder.Default
    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true, updatable = false)
    private UUID uuid = UUID.randomUUID();

    @ToString.Include
    @NotBlank
    @Column(nullable = false, unique = true, updatable = false)
    private String reservationNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @ToString.Include
    @NotBlank
    @Pattern(regexp = "^[0-9]{1,2}[A-F]$", message = "Seat number must be a row number followed by a letter A-F, e.g. 12A")
    @Column(nullable = false)
    private String seatNumber;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Transient
    public ReservationStatus getStatus() {
        return flight.getDepartureTime().isBefore(LocalDateTime.now())
                ? ReservationStatus.DEPARTED
                : ReservationStatus.UPCOMING;
    }
}
