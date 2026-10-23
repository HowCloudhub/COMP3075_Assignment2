package ca.gbc.comp3095.roomservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "room_features")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomFeature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Enumerated(EnumType.STRING)
    private RoomFeatureEnum feature;

}
