package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.skypro.homework.constant.AppConstants;

import javax.validation.constraints.*;

/**
 * DTO для создания нового или редактирования существующего объявления.
 */
@Data
@Schema(description = "Создание или обновление объявления")
public class CreateOrUpdateAd {
    @NotBlank
    @Size(min = AppConstants.TITLE_MIN, max = AppConstants.TITLE_MAX)
    @Schema(description = "заголовок объявления", minLength = 4, maxLength = 32)
    private String title;

    @NotNull
    @Min(AppConstants.PRICE_MIN)
    @Max(AppConstants.PRICE_MAX)
    @Schema(description = "цена объявления", minimum = AppConstants.PRICE_MIN_STR, maximum = AppConstants.PRICE_MAX_STR)
    private Integer price;

    @NotBlank
    @Size(min = AppConstants.DESCRIPTION_MIN, max = AppConstants.DESCRIPTION_MAX)
    @Schema(description = "описание объявления", minLength = 8, maxLength = 64)
    private String description;
}
