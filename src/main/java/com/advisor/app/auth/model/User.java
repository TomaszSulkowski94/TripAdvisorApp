package com.advisor.app.auth.model;

import com.advisor.app.localization.model.CityEntity;
import com.advisor.app.user.model.UserDto;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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

    @NotBlank(message = "Username is required")
    @Column(nullable = false, unique = true)
    private String username;

    @NotBlank(message = "Email is required")
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_favourite_places",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "city_id")
    )
    private List<CityEntity> favouritePlaces;

    @Column(nullable = false)
    private String roles;


    public UserDto mapToDto() {
        return UserDto.builder()
                .id(id)
                .username(username)
                .roles(roles)
                .favouritePlaces(favouritePlaces.stream().map(CityEntity::mapToCityDTO).toList())
                .build();
    }
}