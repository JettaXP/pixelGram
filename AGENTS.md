# pixelGram Desktop

pixelGram Desktop — клиент Telegram для Windows, Linux и macOS. Он написан на Kotlin и Compose Multiplatform. Для работы с Telegram используется TDLib через TDLight. Интерфейс следует Material 3 Expressive.

## Интерфейс

- Пиши интерфейс на Kotlin и Compose. Используй только официальные компоненты Google Material 3 и Material 3 Expressive, доступные в Compose Multiplatform через `androidx.compose.material3`.
- Собирай экраны из готовых компонентов. Для настройки используй их публичные параметры, стандартные `Defaults` и тему приложения `MaterialTheme`.
- Не создавай собственные аналоги компонентов Material на Java, Kotlin или любом другом языке. Не имитируй кнопки, меню, диалоги, переключатели и другие элементы через Swing, AWT, JavaFX, `Canvas` или ручную отрисовку.
- Не подключай сторонние библиотеки, имитирующие Material Design. Если нужного компонента нет в текущей версии, подбери сочетание официальных компонентов с тем же назначением.

## Код

Не добавляй комментарии в код. Выбирай понятные имена и выноси сложную логику в отдельные функции.
