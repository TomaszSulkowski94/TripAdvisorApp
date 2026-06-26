package com.advisor.app.user.model;

import com.advisor.app.localization.model.CityEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String userName;

    @Column(nullable = false)
    private String password;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_favourite_places",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "city_id")
    )

    private List<CityEntity> favouritePlaces;


    public UserDto mapToDto() {
        return UserDto.builder()
                .id(id)
                .userName(userName)
                .favouritePlaces(favouritePlaces.stream().map(CityEntity::mapToCityDTO).toList())
                .build();
    }
}