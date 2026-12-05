package ru.skypro.homework.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.skypro.homework.constant.AppConstants;
import ru.skypro.homework.dto.Role;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.Objects;

/**
 * JPA-сущность пользователя, отображаемая на таблицу {@code users}.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Size(min = 4, max = 32)
    @Column(nullable = false, unique = true, length = 32)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @NotBlank
    @Size(min = AppConstants.NAME_MIN, max = AppConstants.NAME_MAX)
    @Column(name = "first_name", nullable = false, length = AppConstants.NAME_MAX)
    private String firstName;

    @NotBlank
    @Size(min = AppConstants.NAME_MIN, max = AppConstants.NAME_MAX)
    @Column(name = "last_name", nullable = false, length = AppConstants.NAME_MAX)
    private String lastName;

    @NotBlank
    @Pattern(regexp = AppConstants.PHONE_PATTERN)
    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Role role;

    private String image;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserEntity)) return false;
        UserEntity that = (UserEntity) o;
        return id != null && Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
