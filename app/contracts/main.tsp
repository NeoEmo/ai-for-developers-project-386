import "@typespec/http";
import "@typespec/openapi";

using Http;
using OpenAPI;

@service(#{ title: "Calendar Booking API" })
@info(#{ version: "1.0.0" })
@doc("""
  API сервиса бронирования календаря.

  Владелец календаря один и предопределён, аутентификации нет.
  Владелец создаёт типы встреч (название, описание, длительность) и видит
  список предстоящих встреч всех типов. Гость выбирает тип встречи и
  записывается на свободный слот.

  Фиксированные правила записи:
  - часовой пояс владельца: Europe/Moscow (UTC+3);
  - рабочие дни: понедельник - пятница;
  - рабочие часы: 09:00 - 18:00 по часовому поясу владельца;
  - шаг доступных стартов: 30 минут (старты кратны 30 минутам от 09:00);
  - окно записи: 14 календарных дней, начиная с завтрашнего дня
    относительно текущей даты в часовом поясе владельца;
  - длительность типа встречи: от 30 до 240 минут, кратна 30 минутам;
  - длительность слота равна длительности выбранного типа встречи,
    слот должен полностью помещаться в рабочие часы (окончание не позже 18:00);
  - пересечение интервалов запрещено, включая частичное наложение разных
    типов встреч; следующая встреча может начинаться в момент окончания
    предыдущей (интервалы полуоткрытые: [start, end));
  - прошедшие слоты недоступны.
""")
namespace CalendarBooking;

@doc("Тип встречи, создаваемый владельцем календаря.")
model EventType {
  @doc("Идентификатор типа встречи.")
  id: int64;

  @doc("Название типа встречи.")
  title: string;

  @doc("Описание типа встречи.")
  description: string;

  @doc("Длительность встречи в минутах (30-240, кратна 30).")
  durationMinutes: int32;

  @doc("Момент создания (UTC).")
  createdAt: utcDateTime;
}

@doc("Данные для создания типа встречи.")
model EventTypeCreate {
  @doc("Название типа встречи.")
  @minLength(1)
  @maxLength(200)
  title: string;

  @doc("Описание типа встречи (может быть пустым).")
  @maxLength(2000)
  description?: string;

  @doc("Длительность встречи в минутах: 30-240, кратна 30.")
  @minValue(30)
  @maxValue(240)
  durationMinutes: int32;
}

@doc("Свободный интервал времени для записи.")
model Slot {
  @doc("Начало слота (UTC).")
  start: utcDateTime;

  @doc("Окончание слота (UTC).")
  end: utcDateTime;
}

@doc("Календарный день окна записи и свободные слоты в нём.")
model SlotDay {
  @doc("Календарная дата в часовом поясе владельца.")
  date: plainDate;

  @doc("Свободные слоты дня в хронологическом порядке; пустой список для выходных и занятых дней.")
  slots: Slot[];
}

@doc("Доступные слоты для типа встречи на всё окно записи (14 календарных дней).")
model Availability {
  @doc("Идентификатор типа встречи.")
  eventTypeId: int64;

  @doc("Часовой пояс владельца, в котором отображаются даты и время.")
  timezone: string;

  @doc("Первый день окна записи (завтра в часовом поясе владельца).")
  windowStart: plainDate;

  @doc("День, следующий за последним днём окна записи (исключительная граница).")
  windowEnd: plainDate;

  @doc("Шаг доступных стартов в минутах.")
  stepMinutes: int32;

  @doc("Все 14 календарных дней окна записи в хронологическом порядке.")
  days: SlotDay[];
}

@doc("Данные для записи гостя на слот.")
model BookingCreate {
  @doc("Начало выбранного свободного слота (UTC).")
  start: utcDateTime;

  @doc("Имя гостя.")
  @minLength(1)
  @maxLength(200)
  guestName: string;

  @doc("Email гостя.")
  @maxLength(254)
  @format("email")
  guestEmail: string;
}

@doc("Запись гостя на встречу.")
model Booking {
  @doc("Идентификатор записи.")
  id: int64;

  @doc("Идентификатор типа встречи.")
  eventTypeId: int64;

  @doc("Название типа встречи.")
  eventTypeTitle: string;

  @doc("Начало встречи (UTC).")
  start: utcDateTime;

  @doc("Окончание встречи (UTC).")
  end: utcDateTime;

  @doc("Имя гостя.")
  guestName: string;

  @doc("Email гостя.")
  guestEmail: string;

  @doc("Момент создания записи (UTC).")
  createdAt: utcDateTime;
}

@doc("Ответ с описанием ошибки.")
model ErrorResponse {
  @doc("Человекочитаемое сообщение об ошибке.")
  message: string;

  @doc("Подробности (например, список ошибок валидации).")
  details?: string[];
}

@doc("Некорректный запрос или данные.")
@error
model BadRequestResponse {
  @statusCode statusCode: 400;
  @body body: ErrorResponse;
}

@doc("Ресурс не найден.")
@error
model NotFoundResponse {
  @statusCode statusCode: 404;
  @body body: ErrorResponse;
}

@doc("Конфликт: выбранное время уже занято другой встречей.")
@error
model ConflictResponse {
  @statusCode statusCode: 409;
  @body body: ErrorResponse;
}

@doc("Созданный тип встречи.")
model EventTypeCreated {
  @statusCode statusCode: 201;
  @body body: EventType;
}

@doc("Созданная запись на встречу.")
model BookingCreated {
  @statusCode statusCode: 201;
  @body body: Booking;
}

@tag("EventTypes")
@route("/api/event-types")
interface EventTypes {
  @doc("Список всех типов встреч.")
  @get
  @operationId("listEventTypes")
  list(): EventType[];

  @doc("Создать тип встречи. Длительность должна быть от 30 до 240 минут и кратна 30.")
  @post
  @operationId("createEventType")
  create(@body body: EventTypeCreate): EventTypeCreated | BadRequestResponse;

  @doc("Получить тип встречи по идентификатору.")
  @get
  @route("/{id}")
  @operationId("getEventType")
  read(@path id: int64): EventType | NotFoundResponse;

  @doc("Свободные слоты типа встречи на окно записи (14 календарных дней с завтрашнего дня).")
  @get
  @route("/{id}/slots")
  @operationId("getEventTypeSlots")
  slots(@path id: int64): Availability | NotFoundResponse;

  @doc("""
    Записать гостя на слот типа встречи.

    Время должно соответствовать правилам расписания (окно записи, рабочий день,
    рабочие часы, шаг 30 минут, длительность типа встречи) и не пересекаться
    с уже существующими записями. Проверка и сохранение атомарны: при двух
    одновременных запросах на одно время успешной будет только одна запись.
  """)
  @post
  @route("/{id}/bookings")
  @operationId("createBooking")
  book(
    @path id: int64,
    @body body: BookingCreate
  ): BookingCreated | BadRequestResponse | NotFoundResponse | ConflictResponse;
}

@tag("Bookings")
@route("/api/bookings")
interface Bookings {
  @doc("Список предстоящих встреч всех типов (время начала не раньше текущего момента), по возрастанию времени начала.")
  @get
  @route("/upcoming")
  @operationId("listUpcomingBookings")
  upcoming(): Booking[];
}
