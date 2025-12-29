# Где добавить изображения комнат

## Расположение изображений

Создайте папку для изображений комнат:
```
src/resources/images/rooms/
```

## Именование файлов

Используйте следующий формат именования:
- `room_1.jpg` - для комнаты с ID = 1
- `room_2.jpg` - для комнаты с ID = 2
- `room_3.jpg` - для комнаты с ID = 3
- и т.д.

**Пример:** Если в базе данных есть комната с `id = 1`, изображение должно называться `room_1.jpg`

## Рекомендуемые размеры

- **Ширина:** 300px
- **Высота:** 200px
- **Формат:** JPG или PNG
- **Соотношение сторон:** 3:2

## Как добавить изображения в код

### Вариант 1: В Scene Builder
1. Откройте `main.fxml` в Scene Builder
2. Найдите карточку комнаты (в `roomsContainer`)
3. Замените `Label` с текстом "[IMAGE PLACEHOLDER]" на `ImageView`
4. В свойствах ImageView укажите путь к изображению

### Вариант 2: В контроллере (MainController.java)

В методе `createRoomCards()` замените:

```java
Label imagePlaceholder = new Label("[IMAGE PLACEHOLDER]...");
```

на:

```java
ImageView roomImage = new ImageView();
try {
    String imagePath = "/resources/images/rooms/room_" + room.getID() + ".jpg";
    roomImage.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream(imagePath)));
    roomImage.setFitWidth(300);
    roomImage.setFitHeight(200);
    roomImage.setPreserveRatio(true);
} catch (Exception e) {
    // Fallback to placeholder if image not found
    roomImage = new ImageView(); // или оставьте Label
}
```

## Структура папок

```
src/
└── resources/
    ├── fxml/
    │   ├── login.fxml
    │   ├── main.fxml
    │   └── register.fxml
    └── images/
        └── rooms/
            ├── room_1.jpg    ← Добавьте сюда
            ├── room_2.jpg    ← Добавьте сюда
            ├── room_3.jpg    ← Добавьте сюда
            └── ...
```

## Примечания

- Если изображение не найдено, будет показан placeholder с текстом
- Изображения загружаются автоматически на основе ID комнаты из базы данных
- Можно использовать разные форматы: JPG, PNG, GIF
- Рекомендуется оптимизировать изображения для веб (размер файла)

## Пример добавления изображения

1. Поместите файл `room_1.jpg` в `src/resources/images/rooms/`
2. Убедитесь, что в базе данных есть комната с `id = 1`
3. При запуске приложения изображение загрузится автоматически

