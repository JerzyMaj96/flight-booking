package com.jerzymaj.flightbooking.models;

import com.jerzymaj.flightbooking.models.enums.TripType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "flights",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_flights_number_departure_time",
                columnNames = {"flight_number", "departure_time"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Builder
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Builder.Default
    @Column(unique = true, nullable = false, updatable = false)
    @EqualsAndHashCode.Include
    private UUID uuid = UUID.randomUUID();

    @ToString.Include
    @NotBlank
    @Column(nullable = false)
    private String flightNumber;

    @NotBlank
    @Column(nullable = false)
    private String departurePlace;

    @NotBlank
    @Column(nullable = false)
    private String arrivalPlace;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime departureTime;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer durationMinutes;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripType tripType;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
