package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.skypro.homework.constant.AppConstants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * DTO для создания или редактирования комментария.
 */
@Data
@Schema(description = "Создание или обновление комментария")
public class CreateOrUpdateComment {
    @NotBlank
    @Size(min = AppConstants.COMMENT_MIN, max = AppConstants.COMMENT_MAX)
    @Schema(description = "текст комментария", minLength = AppConstants.COMMENT_MIN, maxLength = AppConstants.COMMENT_MAX, required = true)
    private String text;
}
