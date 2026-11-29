package ru.netology;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class CardDeliveryTest {

    @BeforeEach
    void setUp() {
        Configuration.baseUrl = "http://localhost:9999";
        // Убрали Configuration.timeout = 15000; (антипаттерн)
        open("/");
    }

    @Test
    void shouldSuccessfullyOrderCard() {
        // 1. Генерируем дату (+3 дня)
        String deliveryDate = LocalDate.now()
                .plusDays(3)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        // 2. Заполняем город (ПРОСТО ТЕКСТОМ, как требует задание и преподаватель)
        // Убрали клик по выпадающему списку
        $("[data-test-id='city'] input").setValue("Москва");

        // 3. Заполняем дату (Убрали .clear(), так как поле пустое)
        $("[data-test-id='date'] input").setValue(deliveryDate);

        // 4. Заполняем остальные поля
        $("[data-test-id='name'] input").setValue("Иванов Иван");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $("[data-test-id='agreement']").click();

        // 5. Отправляем форму
        $("button.button").click();

        // 6. Проверяем окно успеха с проверкой даты (как требует преподаватель)
        // Используем duration только здесь, так как это конкретное ожидание
        $(".notification")
                .shouldBe(visible, Duration.ofSeconds(15))
                .shouldHave(text("Успешно"))
                .shouldHave(text("Встреча успешно забронирована на " + deliveryDate));
    }
}