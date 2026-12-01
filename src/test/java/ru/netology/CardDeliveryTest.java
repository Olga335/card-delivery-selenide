package ru.netology;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class CardDeliveryTest {

    @BeforeEach
    void setUp() {
        Configuration.baseUrl = "http://localhost:9999";
        // Убрали глобальный таймаут
        open("/");
    }

    @Test
    void shouldSuccessfullyOrderCard() {
        // 1. Генерируем дату (+3 дня)
        String deliveryDate = LocalDate.now()
                .plusDays(3)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        // 2. Заполняем город (прямым вводом)
        $("[data-test-id='city'] input").setValue("Москва");

        // 3. Заполняем дату (С ОЧИСТКОЙ)
        // Выделяем всё содержимое поля (Ctrl+A) и удаляем (Backspace)
        $("[data-test-id='date'] input").sendKeys(Keys.CONTROL + "a");
        $("[data-test-id='date'] input").sendKeys(Keys.BACK_SPACE);
        // Вводим новую дату
        $("[data-test-id='date'] input").setValue(deliveryDate);

        // 4. Заполняем остальные поля
        $("[data-test-id='name'] input").setValue("Иванов Иван");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $("[data-test-id='agreement']").click();

        // 5. Отправляем форму
        $("button.button").click();

        // 6. Проверяем окно успеха с проверкой даты
        $(".notification")
                .shouldBe(visible, Duration.ofSeconds(15))
                .shouldHave(text("Успешно"))
                .shouldHave(text("Встреча успешно забронирована на " + deliveryDate));
    }
}