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
        // Указываем адрес, где будет запущен ваш app-card-delivery.jar
        Configuration.baseUrl = "http://localhost:9999";
        // Глобальный таймаут (15 секунд по условию задачи)
        Configuration.timeout = 15000;
        open("/");
    }

    @Test
    void shouldSuccessfullyOrderCard() {
        // 1. Генерируем дату: текущая дата + 3 дня
        String deliveryDate = LocalDate.now()
                .plusDays(3)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        // 2. Заполняем поля формы (ввод напрямую, без выпадающих списков)
        $("[data-test-id='city'] input").setValue("Москва");
        $("[data-test-id='date'] input").setValue(deliveryDate);
        $("[data-test-id='name'] input").setValue("Иванов Иван");
        $("[data-test-id='phone'] input").setValue("+79999999999");

        // Ставим галочку согласия
        $("[data-test-id='agreement']").click();

        // 3. Отправляем форму
        $("button.button").click();

        // 4. Проверяем состояние загрузки (кнопка должна стать неактивной)
        // Ждем не более 15 секунд (уже задано в Configuration.timeout)
        $("button.button").shouldBe(disabled);

        // 5. Ждем появления всплывающего окна об успехе
        $("[data-test-id='order-success']")
                .shouldBe(visible)
                .shouldHave(text("Успешно"));
    }
}