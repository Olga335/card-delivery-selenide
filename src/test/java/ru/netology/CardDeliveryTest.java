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
        Configuration.timeout = 15000;
        // Для GitHub Actions это будет проигнорировано (там есть флаг -Dselenide.headless=true),
        // а локально можно запустить с окном, чтобы видеть процесс
        // Configuration.headless = false;
        open("/");
    }

    @Test
    void shouldSuccessfullyOrderCard() {
        String deliveryDate = LocalDate.now()
                .plusDays(3)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        // 1. Заполняем город (через выпадающий список)
        $("[data-test-id='city'] input").setValue("Мос");
        $$(".menu-item__control").findBy(text("Москва")).shouldBe(visible).click();

        // 2. Заполняем остальные поля
        $("[data-test-id='date'] input").clear();
        $("[data-test-id='date'] input").setValue(deliveryDate);
        $("[data-test-id='name'] input").setValue("Иванов Иван");
        $("[data-test-id='phone'] input").setValue("+79999999999");
        $("[data-test-id='agreement']").click();

        // 3. Отправляем форму
        $("button.button").click();

        // 4. ЖДЕМ УСПЕХ.
        // Используем селектор .notification, так как это стандартный класс для всплывашек.
        // Если его нет, то хотя бы ищем по тексту "Успешно".
        $(".notification")
                .shouldBe(visible, Duration.ofSeconds(15))
                .shouldHave(text("Успешно"));

        // Альтернативный вариант (если класс .notification не подходит):
        // $(".notification, [data-test-id='order-success']")
        //        .shouldBe(visible, Duration.ofSeconds(15));
    }
}