package ru.skypro.homework.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.skypro.homework.constant.AppConstants;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.Objects;

/**
 * JPA-сущность объявления, отображаемая на таблицу {@code ads}.
 */
@Entity
@Table(name = "ads")
@Getter
@Setter
@NoArgsConstructor
public class AdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Size(min = AppConstants.TITLE_MIN, max = AppConstants.TITLE_MAX)
    @Column(nullable = false, length = AppConstants.TITLE_MAX)
    private String title;

    @NotNull
    @Min(AppConstants.PRICE_MIN)
    @Max(AppConstants.PRICE_MAX)
    @Column(nullable = false)
    private Integer price;

    @NotBlank
    @Size(min = AppConstants.DESCRIPTION_MIN, max = AppConstants.DESCRIPTION_MAX)
    @Column(nullable = false, length = AppConstants.DESCRIPTION_MAX)
    private String description;

    private String image;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AdEntity)) return false;
        AdEntity that = (AdEntity) o;
        return id != null && Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
