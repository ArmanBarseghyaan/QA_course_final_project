# Тест-кейсы для Toolshop API (Practice Software Testing)

- **Base URL:** `https://api.practicesoftwaretesting.com`
- **Документация (Swagger / OpenAPI 3.2.0):** `https://api.practicesoftwaretesting.com/api/documentation`
- **Всего OpenAPI operations:** 88 (58 path'ов, 15 разделов API)
- **Всего автотестов:** 181
- **Стек автоматизации:** Java 26, Maven, TestNG, REST Assured, Jackson

---

## Содержание
1. [Brand (7 endpoints)](#1-brand-7-endpoints)
2. [Cart (6 endpoints)](#2-cart-6-endpoints)
3. [Category (8 endpoints)](#3-category-8-endpoints)
4. [Contact / Messages (6 endpoints)](#4-contact--messages-6-endpoints)
5. [Favorite (4 endpoints)](#5-favorite-4-endpoints)
6. [Image (1 endpoint)](#6-image-1-endpoint)
7. [Invoice (10 endpoints)](#7-invoice-10-endpoints)
8. [Payment (1 endpoint)](#8-payment-1-endpoint)
9. [Postcode (1 endpoint)](#9-postcode-1-endpoint)
10. [Product (8 endpoints)](#10-product-8-endpoints)
11. [Product Spec (6 endpoints)](#11-product-spec-6-endpoints)
12. [Report (7 endpoints)](#12-report-7-endpoints)
13. [Stream (1 endpoint)](#13-stream-1-endpoint)
14. [TOTP (2 endpoints)](#14-totp-2-endpoints)
15. [User (13 endpoints)](#15-user-13-endpoints)

---

## 1. Brand (7 endpoints)
Класс автотестов: `BrandTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| BR-01 | `GET /brands` | Positive | Нет | Отправить `GET /brands` | Статус `200`, непустой массив брендов с полями `id`, `name`, `slug` | `testGetAllBrandsPositive` |
| BR-02 | `GET /brands` | Negative | Нет | Отправить неподдерживаемый метод `DELETE /brands` | Статус `405` (Method Not Allowed) | `testGetAllBrandsNegativeMethodNotAllowed` |
| BR-03 | `POST /brands` | Positive | Уникальные `name` и `slug` | Отправить `POST /brands` с `{"name":"Brand_...","slug":"brand-..."}` | Статус `201`, возвращается созданный бренд с `id`, `name`, `slug` | `testCreateBrandPositive` |
| BR-04 | `POST /brands` | Negative | Нет | Отправить `POST /brands` с пустым телом `{}` | Статус `422` (ошибка валидации обязательных полей) | `testCreateBrandNegativeEmptyPayload` |
| BR-05 | `POST /brands` | Negative | Существующий `slug` | Отправить `POST /brands` с дублирующимся `slug` | Статус `409` или `422` (конфликт уникальности `slug`) | `testCreateBrandNegativeDuplicateSlug` |
| BR-06 | `GET /brands/{brandId}` | Positive | Создан бренд `brandId` | Отправить `GET /brands/{brandId}` | Статус `200`, поля `id` и `name` соответствуют созданному бренду | `testGetBrandByIdPositive` |
| BR-07 | `GET /brands/{brandId}` | Negative | Несуществующий ID | Отправить `GET /brands/00000000000000000000000000` | Статус `404` (Requested item not found) | `testGetBrandByIdNegativeNotFound` |
| BR-08 | `PUT /brands/{brandId}` | Positive | Создан бренд `brandId` | Отправить `PUT /brands/{brandId}` с новыми `name` и `slug` | Статус `200`, `{"success": true}` | `testUpdateBrandPositive` |
| BR-09 | `PUT /brands/{brandId}` | Negative | Несуществующий ID и пустые поля | Отправить `PUT /brands/{nonExistentId}` с `{"name":"","slug":""}` | Статус `404` или `422` | `testUpdateBrandNegativeInvalidPayload` |
| BR-10 | `PATCH /brands/{brandId}` | Positive | Создан бренд `brandId` | Отправить `PATCH /brands/{brandId}` с `{"name":"PatchedBrand_..."}` | Статус `200`, `{"success": true}` | `testPatchBrandPositive` |
| BR-11 | `PATCH /brands/{brandId}` | Negative | Несуществующий ID | Отправить `PATCH /brands/{nonExistentId}` с `{"name":"GhostBrand"}` | Статус `404` или `422` | `testPatchBrandNegativeNotFound` |
| BR-12 | `GET /brands/search` | Positive | Существует бренд с именем `brandName` | Отправить `GET /brands/search?q={brandName}` | Статус `200`, массив содержит искомый бренд | `testSearchBrandsPositive` |
| BR-13 | `GET /brands/search` | Negative | Несуществующая строка поиска | Отправить `GET /brands/search?q=NoSuchBrand_...` | Статус `200`, пустой массив `[]` | `testSearchBrandsNegativeNoMatch` |
| BR-14 | `DELETE /brands/{brandId}` | Negative | Без токена авторизации | Отправить `DELETE /brands/{brandId}` без заголовка `Authorization` | Статус `401` (Unauthorized) | `testDeleteBrandNegativeUnauthorized` |
| BR-15 | `DELETE /brands/{brandId}` | Positive | Токен администратора | Отправить `DELETE /brands/{brandId}` с Bearer-токеном Admin | Статус `204` (No Content) | `testDeleteBrandPositiveAdmin` |

---

## 2. Cart (6 endpoints)
Класс автотестов: `CartTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| CT-01 | `POST /carts` | Positive | Нет | Отправить `POST /carts` с `{}` | Статус `201`, в ответе присутствует `id` корзины | `testCreateCartPositive` |
| CT-02 | `POST /carts` | Negative | Нет | Отправить `GET /carts` вместо `POST` | Статус `405` (Method Not Allowed) | `testCreateCartNegativeMethodNotAllowed` |
| CT-03 | `POST /carts/{id}` | Positive | Создана корзина `cartId`, найден товар в наличии `inStockProductId` | Отправить `POST /carts/{cartId}` с `{"product_id": ..., "quantity": 1}` | Статус `200`, поле `result` заполнено | `testAddItemToCartPositive` |
| CT-04 | `POST /carts/{id}` | Negative | Создана корзина `cartId` | Отправить `POST /carts/{cartId}` с несуществующим `product_id` | Статус `404` или `422` | `testAddItemToCartNegativeNonExistentProduct` |
| CT-05 | `GET /carts/{cartId}` | Positive | В корзине `cartId` есть товар | Отправить `GET /carts/{cartId}` | Статус `200`, `id == cartId`, `cart_items` содержит добавленный товар | `testGetCartPositive` |
| CT-06 | `GET /carts/{cartId}` | Negative | Несуществующий ID корзины | Отправить `GET /carts/{nonExistentId}` | Статус `404` | `testGetCartNegativeNotFound` |
| CT-07 | `PUT /carts/{cartId}/product/quantity` | Positive | В корзине `cartId` есть товар | Отправить `PUT /carts/{cartId}/product/quantity` с `quantity = 3`, затем проверить `GET /carts/{cartId}` | Статус `200`, количество товара в корзине равно `3` | `testUpdateCartQuantityPositive` |
| CT-08 | `PUT /carts/{cartId}/product/quantity` | Negative | В корзине `cartId` есть товар | Отправить `PUT /carts/{cartId}/product/quantity` с `quantity = 0` | Статус `422` | `testUpdateCartQuantityNegativeInvalidQuantity` |
| CT-09 | `DELETE /carts/{cartId}/product/{productId}` | Positive | В корзине есть товар `inStockProductId` | Отправить `DELETE /carts/{cartId}/product/{inStockProductId}` | Статус `204` | `testDeleteProductFromCartPositive` |
| CT-10 | `DELETE /carts/{cartId}/product/{productId}` | Negative | Несуществующий `productId` | Отправить `DELETE /carts/{cartId}/product/{nonExistentId}` | Демо-сервер выполняет delete идемпотентно: `204` | `testDeleteProductFromCartNegativeNotFound` |
| CT-11 | `DELETE /carts/{cartId}` | Positive | Создана корзина `cartId` | Отправить `DELETE /carts/{cartId}` | Статус `204` | `testDeleteCartPositive` |
| CT-12 | `DELETE /carts/{cartId}` | Negative | Несуществующий ID корзины | Отправить `DELETE /carts/{nonExistentId}` | Статус `404` | `testDeleteCartNegativeNotFound` |

---

## 3. Category (8 endpoints)
Класс автотестов: `CategoryTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| CG-01 | `GET /categories/tree` | Positive | Нет | Отправить `GET /categories/tree` | Статус `200`, непустое дерево категорий с `id` | `testGetCategoriesTreePositive` |
| CG-02 | `GET /categories/tree` | Negative | Несуществующий slug | Отправить `GET /categories/tree?by_category_slug=unknown-slug-...` | Статус `200`, пустой список `[]` | `testGetCategoriesTreeNegativeUnknownSlug` |
| CG-03 | `GET /categories` | Positive | Нет | Отправить `GET /categories` | Статус `200`, непустой массив категорий | `testGetAllCategoriesPositive` |
| CG-04 | `GET /categories` | Negative | Нет | Отправить `DELETE /categories` | Статус `405` | `testGetAllCategoriesNegativeMethodNotAllowed` |
| CG-05 | `POST /categories` | Positive | Уникальные `name` и `slug` | Отправить `POST /categories` с корректными данными | Статус `201`, возвращается созданная категория | `testCreateCategoryPositive` |
| CG-06 | `POST /categories` | Negative | Пустое тело запроса | Отправить `POST /categories` с `{}` | Статус `422` | `testCreateCategoryNegativeEmptyBody` |
| CG-07 | `GET /categories/tree/{categoryId}` | Positive | Создана категория `categoryId` | Отправить `GET /categories/tree/{categoryId}` | Статус `200`, поля `id` и `name` соответствуют созданной категории | `testGetCategoryTreeByIdPositive` |
| CG-08 | `GET /categories/tree/{categoryId}` | Negative | Несуществующий ID | Отправить `GET /categories/tree/{nonExistentId}` | Статус `404` | `testGetCategoryTreeByIdNegativeNotFound` |
| CG-09 | `PUT /categories/{categoryId}` | Positive | Создана категория `categoryId` | Отправить `PUT /categories/{categoryId}` с обновлёнными `name` и `slug` | Статус `200`, `{"success": true}` | `testUpdateCategoryPositive` |
| CG-10 | `PUT /categories/{categoryId}` | Negative | Несуществующий ID | Отправить `PUT /categories/{nonExistentId}` с телом категории | Статус `404` или `422` | `testUpdateCategoryNegativeNotFound` |
| CG-11 | `PATCH /categories/{categoryId}` | Positive | Создана категория `categoryId` | Отправить `PATCH /categories/{categoryId}` с новым `name` | Статус `200`, `{"success": true}` | `testPatchCategoryPositive` |
| CG-12 | `PATCH /categories/{categoryId}` | Negative | Несуществующий ID | Отправить `PATCH /categories/{nonExistentId}` | Статус `404` или `422` | `testPatchCategoryNegativeNotFound` |
| CG-13 | `GET /categories/search` | Positive | Существует категория `categoryName` | Отправить `GET /categories/search?q={categoryName}` | Статус `200`, массив содержит категорию `categoryName` | `testSearchCategoryPositive` |
| CG-14 | `GET /categories/search` | Negative | Несуществующее имя | Отправить `GET /categories/search?q=MissingCategory_...` | Статус `200`, пустой массив `[]` | `testSearchCategoryNegativeNoMatch` |
| CG-15 | `DELETE /categories/{categoryId}` | Negative | Без авторизации | Отправить `DELETE /categories/{categoryId}` без токена | Статус `401` | `testDeleteCategoryNegativeUnauthorized` |
| CG-16 | `DELETE /categories/{categoryId}` | Positive | Токен администратора | Отправить `DELETE /categories/{categoryId}` с токеном Admin | Статус `204` | `testDeleteCategoryPositiveAdmin` |

---

## 4. Contact / Messages (6 endpoints)
Класс автотестов: `ContactTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| CN-01 | `POST /messages` | Positive | Нет | Отправить `POST /messages` с `name`, `email`, `subject`, `message` | Статус `200`, возвращается сообщение с `id` и `status = "NEW"` | `testSendMessagePositive` |
| CN-02 | `POST /messages` | Negative | Пустое тело запроса | Отправить `POST /messages` с `{}` | Статус `422` | `testSendMessageNegativeMissingFields` |
| CN-03 | `POST /messages/{messageId}/attach-file` | Positive | Создано сообщение `messageId` | Отправить `multipart/form-data` с пустым (0 байт) файлом `empty.txt` | Статус `200`, `{"success": true}` | `testAttachEmptyFilePositive` |
| CN-04 | `POST /messages/{messageId}/attach-file` | Negative | Создано сообщение `messageId` | Отправить `multipart/form-data` с непустым файлом `nonempty.txt` | Статус `400` (`Currently we only allow empty files.`) | `testAttachNonEmptyFileNegative` |
| CN-05 | `GET /messages` | Positive | Токен администратора | Отправить `GET /messages?page=1` с токеном Admin | Статус `200`, поле `data` не null | `testGetMessagesPositiveAdmin` |
| CN-06 | `GET /messages` | Negative | Без авторизации | Отправить `GET /messages` без токена | Статус `401` | `testGetMessagesNegativeUnauthorized` |
| CN-07 | `GET /messages/{messageId}` | Positive | Токен администратора, создано сообщение | Отправить `GET /messages/{messageId}` с токеном Admin | Статус `200`, `id == messageId` | `testGetMessageByIdPositiveAdmin` |
| CN-08 | `GET /messages/{messageId}` | Negative | Без авторизации | Отправить `GET /messages/{nonExistentId}` без токена | Статус `401` | `testGetMessageByIdNegativeUnauthorized` |
| CN-09 | `POST /messages/{messageId}/reply` | Positive | Токен администратора, создано сообщение | Отправить `POST /messages/{messageId}/reply` с полем `message` | Статус `201`, создан ответ с `id` | `testReplyToMessagePositiveAdmin` |
| CN-10 | `POST /messages/{messageId}/reply` | Negative | Без авторизации | Отправить `POST /messages/{messageId}/reply` без токена | Статус `401` | `testReplyToMessageNegativeUnauthorized` |
| CN-11 | `PUT /messages/{messageId}/status` | Positive | Токен администратора | Отправить `PUT /messages/{messageId}/status` с `{"status":"IN_PROGRESS"}` | Статус `200`, `{"success": true}` | `testUpdateMessageStatusPositiveAdmin` |
| CN-12 | `PUT /messages/{messageId}/status` | Negative | Токен администратора, невалидный статус | Отправить `PUT /messages/{messageId}/status` с `{"status":"INVALID_STATUS_VALUE"}` | Статус `400` или `422` | `testUpdateMessageStatusNegativeInvalidStatus` |
| CN-13 | `PUT /messages/{messageId}/status` | Negative | Токен обычного пользователя | Отправить `PUT /messages/{messageId}/status` с токеном Customer | Статус `401` или `403` | `testUpdateMessageStatusNegativeUnauthorized` |

---

## 5. Favorite (4 endpoints)
Класс автотестов: `FavoriteTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| FV-01 | `POST /favorites` | Positive | Зарегистрирован пользователь, найден `productId` | Отправить `POST /favorites` с токеном пользователя и `{"product_id": ...}` | Статус `201` (или `200`), в ответе `id` и `product_id` | `testCreateFavoritePositive` |
| FV-02 | `POST /favorites` | Negative | Без авторизации | Отправить `POST /favorites` без токена | Статус `401` | `testCreateFavoriteNegativeUnauthorized` |
| FV-03 | `GET /favorites` | Positive | У пользователя есть избранный товар | Отправить `GET /favorites` с токеном пользователя | Статус `200`, список содержит `favoriteId` | `testGetFavoritesPositive` |
| FV-04 | `GET /favorites` | Negative | Без авторизации | Отправить `GET /favorites` без токена | Статус `401` | `testGetFavoritesNegativeUnauthorized` |
| FV-05 | `GET /favorites/{favoriteId}` | Positive | Создана запись `favoriteId` | Отправить `GET /favorites/{favoriteId}` с токеном пользователя | Статус `200`, `id == favoriteId` | `testGetFavoriteByIdPositive` |
| FV-06 | `GET /favorites/{favoriteId}` | Negative | Несуществующий ID | Отправить `GET /favorites/{nonExistentId}` с токеном пользователя | Статус `404` | `testGetFavoriteByIdNegativeNotFound` |
| FV-07 | `DELETE /favorites/{favoriteId}` | Negative | Без авторизации | Отправить `DELETE /favorites/{favoriteId}` без токена | Статус `401` | `testDeleteFavoriteNegativeUnauthorized` |
| FV-08 | `DELETE /favorites/{favoriteId}` | Positive | Создана запись `favoriteId` | Отправить `DELETE /favorites/{favoriteId}` с токеном пользователя | Статус `204` | `testDeleteFavoritePositive` |

---

## 6. Image (1 endpoint)
Класс автотестов: `ImageTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| IM-01 | `GET /images` | Positive | Нет | Отправить `GET /images` | Статус `200`, непустой массив изображений с `id` и `file_name` | `testGetAllImagesPositive` |
| IM-02 | `GET /images` | Negative | Нет | Отправить неподдерживаемый метод `POST /images` | Статус `405` | `testGetAllImagesNegativeMethodNotAllowed` |

---

## 7. Invoice (10 endpoints)
Класс автотестов: `InvoiceTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| IN-01 | `POST /invoices` | Positive | Авторизованный пользователь, корзина с товаром в наличии, валидный адрес `NL/Steensel` | Отправить `POST /invoices` с `billing_*`, `payment_method="cash-on-delivery"`, `cart_id` | Статус `200`/`201`, возвращаются `id` и `invoice_number` | `testCreateInvoicePositive` |
| IN-02 | `POST /invoices` | Negative | Без авторизации | Отправить `POST /invoices` без токена | Статус `401` | `testCreateInvoiceNegativeUnauthorized` |
| IN-03 | `POST /invoices` | Negative | Несоответствие города и страны | Отправить `POST /invoices` с `billing_country="Austria"`, `billing_city="Steensel"` | Статус `422` (город не принадлежит выбранной стране) | `testCreateInvoiceNegativeMismatchedCityCountry` |
| IN-04 | `POST /invoices/guest` | Positive | Корзина с товаром, валидный адрес `NL/Steensel`, гостевые поля | Отправить `POST /invoices/guest` с `guest_email`, `guest_first_name`, `guest_last_name` | Статус `200`/`201`, возвращаются `id` и `invoice_number` | `testCreateGuestInvoicePositive` |
| IN-05 | `POST /invoices/guest` | Negative | Отсутствуют `guest_*` поля и неверный `cart_id` | Отправить `POST /invoices/guest` без гостевых данных | Статус `422` | `testCreateGuestInvoiceNegativeMissingGuestFields` |
| IN-06 | `GET /invoices` | Positive | У пользователя есть хотя бы 1 счёт | Отправить `GET /invoices?page=1` с токеном пользователя | Статус `200`, `data` содержит записи | `testGetInvoicesPositive` |
| IN-07 | `GET /invoices` | Negative | Без авторизации | Отправить `GET /invoices` без токена | Статус `401` | `testGetInvoicesNegativeUnauthorized` |
| IN-08 | `GET /invoices/{invoiceId}` | Positive | Создан счёт `invoiceId` | Отправить `GET /invoices/{invoiceId}` с токеном владельца | Статус `200`, `id == invoiceId` | `testGetInvoiceByIdPositive` |
| IN-09 | `GET /invoices/{invoiceId}` | Negative | Несуществующий ID | Отправить `GET /invoices/{nonExistentId}` с токеном Admin | Статус `404` | `testGetInvoiceByIdNegativeNotFound` |
| IN-10 | `PUT /invoices/{invoiceId}` | Positive | Создан счёт `invoiceId`, токен Admin | Отправить `PUT /invoices/{invoiceId}` с обновлённым адресом | Статус `200` | `testUpdateInvoicePositive` |
| IN-11 | `PUT /invoices/{invoiceId}` | Negative | Без авторизации | Отправить `PUT /invoices/{nonExistentId}` без токена | Статус `401` | `testUpdateInvoiceNegativeUnauthorized` |
| IN-12 | `PATCH /invoices/{invoiceId}` | Positive | Создан счёт `invoiceId`, токен Admin | Отправить `PATCH /invoices/{invoiceId}` с новым `billing_street` | Статус `200` | `testPatchInvoicePositive` |
| IN-13 | `PATCH /invoices/{invoiceId}` | Negative | Без авторизации | Отправить `PATCH /invoices/{nonExistentId}` без токена | Статус `401` | `testPatchInvoiceNegativeUnauthorized` |
| IN-14 | `PUT /invoices/{invoiceId}/status` | Positive | Токен Admin, создан счёт | Отправить `PUT /invoices/{invoiceId}/status` с `status="AWAITING_SHIPMENT"` и `status_message` | Статус `200`, `{"success": true}` | `testUpdateInvoiceStatusPositiveAdmin` |
| IN-15 | `PUT /invoices/{invoiceId}/status` | Negative | Недопустимый статус | Отправить `PUT /invoices/{invoiceId}/status` с `status="UNKNOWN_STATUS"` | Статус `422` | `testUpdateInvoiceStatusNegativeInvalidStatus` |
| IN-16 | `GET /invoices/search` | Positive | Токен Admin, известен `invoiceNumber` | Отправить `GET /invoices/search?q={invoiceNumber}` | Статус `200`, найдена запись в `data` | `testSearchInvoicesPositive` |
| IN-17 | `GET /invoices/search` | Negative | Без авторизации | Отправить `GET /invoices/search?q=INV` без токена | Статус `401` | `testSearchInvoicesNegativeUnauthorized` |
| IN-18 | `GET /invoices/{invoice_number}/download-pdf-status` | Positive | Создан счёт с `invoiceNumber` | Отправить `GET /invoices/{invoiceNumber}/download-pdf-status` с токеном | Статус `200` или `400`, пока PDF ещё не готов; при `200` поле `status` непустое | `testDownloadPdfStatusPositive` |
| IN-19 | `GET /invoices/{invoice_number}/download-pdf-status` | Negative | Без авторизации | Отправить `GET /invoices/INV-0000000/download-pdf-status` без токена | Статус `401` | `testDownloadPdfStatusNegativeUnauthorized` |
| IN-20 | `GET /invoices/{invoice_number}/download-pdf` | Positive | Создан счёт с `invoiceNumber` | Проверить статус PDF и запросить `GET /invoices/{invoiceNumber}/download-pdf` | При статусе `COMPLETED` статус `200`, либо `404` если асинхронный PDF ещё не сгенерирован на сервере | `testDownloadPdfPositiveOrInitiated` |
| IN-21 | `GET /invoices/{invoice_number}/download-pdf` | Negative | Несуществующий номер счёта | Отправить `GET /invoices/INV-NONEXISTENT-999999/download-pdf` с токеном Admin | Статус `404` | `testDownloadPdfNegativeNotFound` |

---

## 8. Payment (1 endpoint)
Класс автотестов: `PaymentTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| PM-01 | `POST /payment/check` | Positive | Нет | Отправить `POST /payment/check` для `cash-on-delivery` и `bank-transfer` | Статус `200`, `{"message":"Payment was successful"}` | `testCheckPaymentPositiveCashOnDelivery`, `testCheckPaymentPositiveBankTransfer` |
| PM-02 | `POST /payment/check` | Negative | Несуществующий метод оплаты | Отправить `POST /payment/check` с `payment_method="crypto-coin"` | Контракт должен отклонять метод (`400`/`422`); в текущем демо-сервисе наблюдается `200` | `testCheckPaymentNegativeInvalidMethod` |

---

## 9. Postcode (1 endpoint)
Класс автотестов: `PostcodeTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| PC-01 | `GET /postcode-lookup` | Positive | Нет | Отправить `GET /postcode-lookup?country=NL&postcode=1012AB` | Статус `200`, заполнены `country`, `postcode`, `street`, `city` | `testPostcodeLookupPositive` |
| PC-02 | `GET /postcode-lookup` | Negative | Не передан обязательный параметр `postcode` | Отправить `GET /postcode-lookup?country=NL` | Статус `422` | `testPostcodeLookupNegativeMissingRequiredParams` |

---

## 10. Product (8 endpoints)
Класс автотестов: `ProductTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| PR-01 | `GET /products` | Positive | Нет | Отправить `GET /products?page=1` | Статус `200`, `current_page == 1`, непустой массив `data` | `testGetAllProductsPositive` |
| PR-02 | `GET /products` | Negative | Нет | Отправить неподдерживаемый метод `DELETE /products` | Статус `405` | `testGetAllProductsNegativeMethodNotAllowed` |
| PR-03 | `POST /products` | Positive | Существуют `category_id`, `brand_id`, `product_image_id` | Отправить `POST /products` с валидным объектом `ProductRequest` | Статус `200` или `201`, возвращается созданный товар с `id` | `testCreateProductPositive` |
| PR-04 | `POST /products` | Negative | Пустое тело запроса | Отправить `POST /products` с `{}` | Статус `422` | `testCreateProductNegativeMissingRequiredFields` |
| PR-05 | `GET /products/{productId}` | Positive | Создан товар `productId` | Отправить `GET /products/{productId}` | Статус `200`, `id == productId`, `name == productName` | `testGetProductByIdPositive` |
| PR-06 | `GET /products/{productId}` | Negative | Несуществующий ID | Отправить `GET /products/{nonExistentId}` | Статус `404` | `testGetProductByIdNegativeNotFound` |
| PR-07 | `PUT /products/{productId}` | Positive | Создан товар `productId` | Отправить `PUT /products/{productId}` с полным обновлённым телом | Статус `200`, `{"success": true}` | `testUpdateProductPositive` |
| PR-08 | `PUT /products/{productId}` | Negative | Несуществующий ID и пустое тело | Отправить `PUT /products/{nonExistentId}` с `{}` | Статус `404` или `422` | `testUpdateProductNegativeNotFound` |
| PR-09 | `PATCH /products/{productId}` | Positive | Создан товар `productId` | Отправить `PATCH /products/{productId}` с новым `name` | Статус `200`, `{"success": true}` | `testPatchProductPositive` |
| PR-10 | `PATCH /products/{productId}` | Negative | Несуществующий ID | Отправить `PATCH /products/{nonExistentId}` | Статус `404` или `422` | `testPatchProductNegativeNotFound` |
| PR-11 | `GET /products/{productId}/related` | Positive | Существует товар из каталога | Отправить `GET /products/{existingId}/related` | Статус `200`, массив связанных товаров | `testGetRelatedProductsPositive` |
| PR-12 | `GET /products/{productId}/related` | Negative | Несуществующий ID | Отправить `GET /products/{nonExistentId}/related` | Ожидается `404`; демо-сервис может возвращать `500` для некорректного ULID | `testGetRelatedProductsNegativeNotFound` |
| PR-13 | `GET /products/search` | Positive | Существует товар `productName` | Отправить `GET /products/search?q={productName}` | Статус `200`, `data` содержит минимум 1 запись | `testSearchProductsPositive` |
| PR-14 | `GET /products/search` | Negative | Несуществующее название | Отправить `GET /products/search?q=NonExistentProduct_...` | Статус `200`, пустой массив `data` | `testSearchProductsNegativeNoMatch` |
| PR-15 | `DELETE /products/{productId}` | Negative | Без авторизации | Отправить `DELETE /products/{productId}` без токена | Статус `401` | `testDeleteProductNegativeUnauthorized` |
| PR-16 | `DELETE /products/{productId}` | Positive | Токен администратора | Отправить `DELETE /products/{productId}` с токеном Admin | Статус `204` | `testDeleteProductPositiveAdmin` |

---

## 11. Product Spec (6 endpoints)
Класс автотестов: `ProductSpecTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| PS-01 | `GET /product-specs/names` | Positive | Нет | Отправить `GET /product-specs/names` | Статус `200`, непустой массив `value` со спецификациями | `testGetSpecNamesPositive` |
| PS-02 | `GET /product-specs/names` | Negative | Нет | Отправить неподдерживаемый метод `POST /product-specs/names` | Статус `405` | `testGetSpecNamesNegativeMethodNotAllowed` |
| PS-03 | `POST /products/{productId}/specs` | Positive | Токен Admin, существует `productId` | Отправить `POST /products/{productId}/specs` с `spec_name`, `spec_value`, `spec_unit` | Статус `201`, возвращается созданная спецификация с `id` | `testCreateProductSpecPositiveAdmin` |
| PS-04 | `POST /products/{productId}/specs` | Negative | Без авторизации | Отправить `POST /products/{productId}/specs` без токена | Статус `401` | `testCreateProductSpecNegativeUnauthorized` |
| PS-05 | `POST /products/{productId}/specs` | Negative | Токен Admin, пустое тело | Отправить `POST /products/{productId}/specs` с `{}` | Статус `422` | `testCreateProductSpecNegativeMissingRequiredFields` |
| PS-06 | `GET /products/{productId}/specs` | Positive | У товара есть спецификация | Отправить `GET /products/{productId}/specs` | Статус `200`, непустой список спецификаций | `testGetProductSpecsPositive` |
| PS-07 | `GET /products/{productId}/specs` | Negative | Несуществующий ID товара | Отправить `GET /products/{nonExistentId}/specs` | Статус `404` или пустой ответ `200` | `testGetProductSpecsNegativeNotFound` |
| PS-08 | `GET /products/{productId}/specs/{specId}` | Positive | Создана спецификация `specId` | Отправить `GET /products/{productId}/specs/{specId}` | Статус `200`, `id == specId` | `testGetProductSpecByIdPositive` |
| PS-09 | `GET /products/{productId}/specs/{specId}` | Negative | Несуществующий ID спецификации | Отправить `GET /products/{productId}/specs/{nonExistentId}` | Статус `404` | `testGetProductSpecByIdNegativeNotFound` |
| PS-10 | `PUT /products/{productId}/specs/{specId}` | Positive | Токен Admin, создана `specId` | Отправить `PUT /products/{productId}/specs/{specId}` с обновлёнными значениями | Статус `200` | `testUpdateProductSpecPositiveAdmin` |
| PS-11 | `PUT /products/{productId}/specs/{specId}` | Negative | Без авторизации | Отправить `PUT /products/{productId}/specs/{specId}` без токена | Статус `401` | `testUpdateProductSpecNegativeUnauthorized` |
| PS-12 | `DELETE /products/{productId}/specs/{specId}` | Negative | Без авторизации | Отправить `DELETE /products/{productId}/specs/{specId}` без токена | Статус `401` | `testDeleteProductSpecNegativeUnauthorized` |
| PS-13 | `DELETE /products/{productId}/specs/{specId}` | Positive | Токен Admin, создана `specId` | Отправить `DELETE /products/{productId}/specs/{specId}` с токеном Admin | Статус `204` | `testDeleteProductSpecPositiveAdmin` |

---

## 12. Report (7 endpoints)
Класс автотестов: `ReportTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| RP-01 | `GET /reports/total-sales-per-country` | Positive | Токен Admin | Отправить `GET /reports/total-sales-per-country` с токеном Admin | Статус `200`, массив статистики по странам | `testTotalSalesPerCountryPositiveAdmin` |
| RP-02 | `GET /reports/total-sales-per-country` | Negative | Без токена / токен Customer | Отправить `GET /reports/total-sales-per-country` без токена или с ролью Customer | Статус `401` (без токена) / `401` или `403` (Customer) | `testTotalSalesPerCountryNegativeUnauthorized`, `testTotalSalesPerCountryNegativeCustomerRole` |
| RP-03 | `GET /reports/top10-purchased-products` | Positive | Токен Admin | Отправить `GET /reports/top10-purchased-products` с токеном Admin | Статус `200`, не более 10 элементов | `testTop10PurchasedProductsPositiveAdmin` |
| RP-04 | `GET /reports/top10-purchased-products` | Negative | Без авторизации | Отправить `GET /reports/top10-purchased-products` без токена | Статус `401` | `testTop10PurchasedProductsNegativeUnauthorized` |
| RP-05 | `GET /reports/top10-best-selling-categories` | Positive | Токен Admin | Отправить `GET /reports/top10-best-selling-categories` с токеном Admin | Статус `200`, не более 10 элементов | `testTop10BestSellingCategoriesPositiveAdmin` |
| RP-06 | `GET /reports/top10-best-selling-categories` | Negative | Без авторизации | Отправить `GET /reports/top10-best-selling-categories` без токена | Статус `401` | `testTop10BestSellingCategoriesNegativeUnauthorized` |
| RP-07 | `GET /reports/total-sales-of-years` | Positive | Токен Admin | Отправить `GET /reports/total-sales-of-years?years=2` с токеном Admin | Статус `200`, данные отчёта не null | `testTotalSalesOfYearsPositiveAdmin` |
| RP-08 | `GET /reports/total-sales-of-years` | Negative | Без авторизации | Отправить `GET /reports/total-sales-of-years?years=2` без токена | Статус `401` | `testTotalSalesOfYearsNegativeUnauthorized` |
| RP-09 | `GET /reports/average-sales-per-month` | Positive | Токен Admin | Отправить `GET /reports/average-sales-per-month?year=2026` с токеном Admin | Статус `200`, данные отчёта не null | `testAverageSalesPerMonthPositiveAdmin` |
| RP-10 | `GET /reports/average-sales-per-month` | Negative | Без авторизации | Отправить `GET /reports/average-sales-per-month?year=2026` без токена | Статус `401` | `testAverageSalesPerMonthNegativeUnauthorized` |
| RP-11 | `GET /reports/average-sales-per-week` | Positive | Токен Admin | Отправить `GET /reports/average-sales-per-week?year=2026` с токеном Admin | Статус `200`, данные отчёта не null | `testAverageSalesPerWeekPositiveAdmin` |
| RP-12 | `GET /reports/average-sales-per-week` | Negative | Без авторизации | Отправить `GET /reports/average-sales-per-week?year=2026` без токена | Статус `401` | `testAverageSalesPerWeekNegativeUnauthorized` |
| RP-13 | `GET /reports/customers-by-country` | Positive | Токен Admin | Отправить `GET /reports/customers-by-country` с токеном Admin | Статус `200`, массив распределения по странам | `testCustomersByCountryPositiveAdmin` |
| RP-14 | `GET /reports/customers-by-country` | Negative | Без авторизации | Отправить `GET /reports/customers-by-country` без токена | Статус `401` | `testCustomersByCountryNegativeUnauthorized` |

---

## 13. Stream (1 endpoint)
Класс автотестов: `StreamTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| ST-01 | `GET /sales-stream` | Positive | Нет | Отправить `GET /sales-stream?limit=2&interval=50&seed=42` с заголовком `Accept: text/event-stream` | Статус `200`, Content-Type `text/event-stream`, в потоке есть события `event: open`, `event: sale`, `event: end` | `testSalesStreamPositive` |
| ST-02 | `GET /sales-stream` | Negative | Нет | Отправить неподдерживаемый метод `POST /sales-stream` | Статус `405` | `testSalesStreamNegativeMethodNotAllowed` |

---

## 14. TOTP (2 endpoints)
Класс автотестов: `TotpTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| TT-01 | `POST /totp/setup` | Positive | Авторизованный пользователь | Отправить `POST /totp/setup` с токеном пользователя | Статус `200`, в ответе присутствуют `secret` и `qrCodeUrl` (`otpauth://totp/...`) | `testSetupTotpPositive` |
| TT-02 | `POST /totp/setup` | Negative | Без авторизации | Отправить `POST /totp/setup` без токена | Статус `401` | `testSetupTotpNegativeUnauthorized` |
| TT-03 | `POST /totp/verify` | Negative | Настроен `totpSecret`, неверный код | Отправить `POST /totp/verify` с токеном и `totp="000000"` | Статус `400` или `422` | `testVerifyTotpNegativeInvalidCode` |
| TT-04 | `POST /totp/verify` | Negative | Без авторизации | Отправить `POST /totp/verify` без токена | Статус `401` | `testVerifyTotpNegativeUnauthorized` |
| TT-05 | `POST /totp/verify` | Positive | Настроен `totpSecret`, сгенерирован актуальный 6-значный код (RFC 6238 HMAC-SHA1) | Отправить `POST /totp/verify` с `access_token` и валидным `totp` | Статус `200` | `testVerifyTotpPositive` |

---

## 15. User (13 endpoints)
Класс автотестов: `UserTests.java`

| ID | Endpoint | Тип | Предусловия | Входные данные / Шаги | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|---|---|
| US-01 | `POST /users/register` | Positive | Уникальный email и стойкий пароль (не из скомпрометированных баз) | Отправить `POST /users/register` с валидным `UserRequest` | Статус `201`, возвращается созданный пользователь с `id` и `email` | `testRegisterUserPositive` |
| US-02 | `POST /users/register` | Negative | Слабый пароль `"123"` | Отправить `POST /users/register` со слабым паролем | Статус `422` | `testRegisterUserNegativeWeakPassword` |
| US-03 | `POST /users/login` | Positive | Зарегистрирован пользователь | Отправить `POST /users/login` с `email` и `password` | Статус `200`, в ответе непустой JWT `access_token` | `testLoginUserPositive` |
| US-04 | `POST /users/login` | Negative | Зарегистрирован пользователь, неверный пароль | Отправить `POST /users/login` с неверным паролем | Статус `401` | `testLoginUserNegativeWrongPassword` |
| US-05 | `GET /users/me` | Positive | Токен пользователя | Отправить `GET /users/me` с Bearer-токеном | Статус `200`, `id` и `email` совпадают с текущим пользователем | `testGetCurrentUserPositive` |
| US-06 | `GET /users/me` | Negative | Без авторизации | Отправить `GET /users/me` без токена | Статус `401` | `testGetCurrentUserNegativeUnauthorized` |
| US-07 | `GET /users` | Positive | Токен Admin | Отправить `GET /users?page=1` с токеном Admin | Статус `200`, непустой массив `data` | `testGetAllUsersPositiveAdmin` |
| US-08 | `GET /users` | Negative | Без авторизации | Отправить `GET /users` без токена | Статус `401` | `testGetAllUsersNegativeUnauthorized` |
| US-09 | `GET /users/search` | Positive | Токен Admin | Отправить `GET /users/search?q=Auto` с токеном Admin | Статус `200`, поле `data` не null | `testSearchUsersPositiveAdmin` |
| US-10 | `GET /users/search` | Negative | Без авторизации | Отправить `GET /users/search?q=Auto` без токена | Статус `401` | `testSearchUsersNegativeUnauthorized` |
| US-11 | `GET /users/{userId}` | Positive | Токен Admin, создан `userId` | Отправить `GET /users/{userId}` с токеном Admin | Статус `200`, `id == userId` | `testGetUserByIdPositive` |
| US-12 | `GET /users/{userId}` | Negative | Несуществующий ID | Отправить `GET /users/{nonExistentId}` с токеном Admin | Статус `404` | `testGetUserByIdNegativeNotFound` |
| US-13 | `PUT /users/{userId}` | Positive | Токен пользователя | Отправить `PUT /users/{userId}` с обновлёнными `first_name`, `last_name` | Статус `200`, `{"success": true}` | `testUpdateUserPositive` |
| US-14 | `PUT /users/{userId}` | Negative | Без авторизации | Отправить `PUT /users/{nonExistentId}` без токена | Статус `401` | `testUpdateUserNegativeUnauthorized` |
| US-15 | `PATCH /users/{userId}` | Positive | Токен пользователя | Отправить `PATCH /users/{userId}` с `{"first_name":"PatchedAuto"}` | Статус `200`, `{"success": true}` | `testPatchUserPositive` |
| US-16 | `PATCH /users/{userId}` | Negative | Без авторизации | Отправить `PATCH /users/{nonExistentId}` без токена | Статус `401` | `testPatchUserNegativeUnauthorized` |
| US-17 | `POST /users/change-password` | Negative | Неверный текущий пароль | Отправить `POST /users/change-password` с неверным `current_password` | Статус `400`, `401` или `422` | `testChangePasswordNegativeWrongCurrent` |
| US-18 | `POST /users/change-password` | Positive | Верный текущий пароль и новый стойкий пароль | Отправить `POST /users/change-password` с подтверждением нового пароля | Статус `200`, `{"success": true}` | `testChangePasswordPositive` |
| US-19 | `POST /users/forgot-password` | Positive | Существующий email тестового пользователя | Отправить `POST /users/forgot-password` с `{"email": email}` | Статус `200` | `testForgotPasswordPositive` |
| US-20 | `POST /users/forgot-password` | Negative | Невалидный email | Отправить `POST /users/forgot-password` с `{"email":"not-an-email"}` | Статус `400`, `401`, `404` или `422` | `testForgotPasswordNegativeInvalidEmail` |
| US-21 | `GET /users/refresh` | Positive | Действующий токен пользователя | Отправить `GET /users/refresh` с токеном | Статус `200`, возвращается новый `access_token` | `testRefreshTokenPositive` |
| US-22 | `GET /users/refresh` | Negative | Без авторизации | Отправить `GET /users/refresh` без токена | Ожидается `401`; демо-сервис может возвращать `500` при отсутствии refresh cookie/токена | `testRefreshTokenNegativeUnauthorized` |
| US-23 | `GET /users/logout` | Positive | Действующий токен `refreshedToken` | Отправить `GET /users/logout` с токеном | Статус `200` | `testLogoutPositive` |
| US-24 | `GET /users/logout` | Negative | Без авторизации | Отправить `GET /users/logout` без токена | Статус `401` | `testLogoutNegativeUnauthorized` |
| US-25 | `DELETE /users/{userId}` | Negative | Без авторизации | Отправить `DELETE /users/{userId}` без токена | Статус `401` | `testDeleteUserNegativeUnauthorized` |
| US-26 | `DELETE /users/{userId}` | Positive | Токен Admin | Отправить `DELETE /users/{userId}` с токеном Admin | Статус `204` | `testDeleteUserPositiveAdmin` |

---

## HTTP QUERY-операции

Класс `QUERY` является дополнительным HTTP-вариантом поиска. Тело запроса должно использовать `application/json`; неправильный `Content-Type` должен возвращать `415`.

| Endpoint | Тип | Входные данные | Ожидаемый результат | Метод TestNG |
|---|---|---|---|---|
| `QUERY /brands/search` | Positive | `{"q":"Forge"}` | `200`, непустой массив | `testQuerySearchBrandsPositive` |
| `QUERY /brands/search` | Negative | `text/plain`, `"q=Forge"` | `415` | `testQuerySearchBrandsNegativeUnsupportedMediaType` |
| `QUERY /categories/search` | Positive | `{"q":"Hand"}` | `200`, непустой массив | `testQuerySearchCategoryPositive` |
| `QUERY /categories/search` | Negative | `text/plain`, `"q=Hand"` | `415` | `testQuerySearchCategoryNegativeUnsupportedMediaType` |
| `QUERY /categories/tree` | Positive | `{}` | `200` | `testQueryCategoryTreePositive` |
| `QUERY /categories/tree` | Negative | `text/plain`, `"q=test"` | `415` | `testQueryCategoryTreeNegativeUnsupportedMediaType` |
| `QUERY /invoices/search` | Positive | `{"q":"INV"}` | `200`, поле `data` не null | `testQuerySearchInvoicesPositive` |
| `QUERY /invoices/search` | Negative | `text/plain`, `"q=INV"` | `415` | `testQuerySearchInvoicesNegativeUnsupportedMediaType` |
| `QUERY /products/search` | Positive | `{"q":"Hammer"}` | `200`, найдено минимум одно значение в `data` | `testQuerySearchProductsPositive` |
| `QUERY /products/search` | Negative | `text/plain`, `"q=Hammer"` | `415` | `testQuerySearchProductsNegativeUnsupportedMediaType` |
| `QUERY /users/search` | Positive | Токен Admin, `{"q":"Auto"}` | `200`, поле `data` не null | `testQuerySearchUsersPositiveAdmin` |
| `QUERY /users/search` | Negative | Токен Admin, `text/plain`, `"q=Auto"` | `415` | `testQuerySearchUsersNegativeUnsupportedMediaType` |
