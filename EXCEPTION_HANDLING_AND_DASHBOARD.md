# 📊 Обновление: Exception Handling и Admin Dashboard

## ✅ Завершённые компоненты

### 1. Exception Handling Фреймворк

#### 📦 Custom Exception Classes
**Папка:** `src/main/java/com/example/Furniture/exception/`

- **FurnitureException.java** - Базовый класс для всех furniture exceptions
  - Наследуется от RuntimeException
  - Поддерживает message и cause конструкторы

- **ResourceNotFoundException.java** - Исключение для ненайденных ресурсов
  - Хранит resourceName и resourceId для контекста
  - Используется при поиске товаров/категорий

- **InvalidCategoryException.java** - Исключение для ошибок категорий
  - Специализированное для валидации категорий

#### 🛡️ Global Exception Handler
**Файл:** `src/main/java/com/example/Furniture/config/GlobalExceptionHandler.java`

- `@ControllerAdvice` для обработки всех exceptions
- Методы обработки:
  - `handleResourceNotFound()` → 404 страница
  - `handleInvalidCategory()` → 400 страница
  - `handleFurnitureException()` → 500 страница
  - `handleGeneralException()` → catch-all 500
- SLF4J логирование для всех ошибок

#### 📄 Error Page Templates
**Папка:** `src/main/resources/templates/error/`

- **404.html** - "Page Not Found" (синяя тема)
- **400.html** - "Bad Request" (оранжевая тема)
- **500.html** - "Internal Server Error" (красная тема)
- **403.html** - "Access Forbidden" (красная тема)

Все с:
- Bootstrap 5.3 стилизацией
- Thymeleaf выражениями
- Временными метками
- Навигационными кнопками

### 2. Admin Statistics & Dashboard

#### 📈 AdminStatisticsService
**Файл:** `src/main/java/com/example/Furniture/service/AdminStatisticsService.java`

Методы расчётов (все с error handling):
- `getTotalRevenue()` - общая выручка
- `getMonthlyRevenue()` - выручка за 12 месяцев
- `getTopProducts()` - топ 5 товаров по продажам
- `getTotalOrders()` - количество заказов
- `getTotalFurnitureItems()` - количество товаров
- `getTotalUsers()` - количество пользователей
- `getUserActivity()` - активность топ 10 пользователей
- `getAverageOrderValue()` - средняя цена заказа
- `getLowStockItems()` - товары с запасом < 10
- `getCategorySales()` - продажи по категориям

#### 🎮 AdminDashboardController
**Файл:** `src/main/java/com/example/Furniture/controller/AdminDashboardController.java`

Endpoints:
- `GET /admin/dashboard` - страница дашборда (HTML + данные)
- `GET /admin/api/statistics/revenue` - JSON с выручкой
- `GET /admin/api/statistics/products` - JSON с топ товарами
- `GET /admin/api/statistics/users` - JSON с активностью
- `GET /admin/api/statistics/categories` - JSON с категориями

Все endpoints защищены `@PreAuthorize("hasRole('ADMIN')")`

#### 📊 Admin Dashboard Template
**Файл:** `src/main/resources/templates/admin-dashboard.html`

Компоненты:
- **KPI Cards** (4 шт):
  - Общая выручка
  - Всего заказов
  - Активные пользователи
  - Средний заказ

- **Charts (Chart.js)**:
  - 📈 Line Chart - выручка за 12 месяцев
  - 📊 Bar Chart - топ 5 товаров
  - 👥 Bar Chart - активность пользователей (топ 10)
  - 🍰 Doughnut Chart - продажи по категориям

- **Tables**:
  - Топ товаров
  - Товары с низким запасом
  - Общая статистика

### 3. Security Updates

**Файл:** `src/main/java/com/example/Furniture/config/SecurityConfig.java`

Изменения:
- Добавлены `/error/**` в permitAll
- Добавлены `/admin/api/**` в hasRole('ADMIN')
- Конфигурация `exceptionHandling()` для error страниц
- Все endpoints protected по ролям

## 🔧 Как использовать

### 1. Доступ к дашборду
```
http://localhost:8080/admin/dashboard
```
Требуется ADMIN роль. Учётные данные: `admin/admin123`

### 2. Тестирование error страниц
- 404: `http://localhost:8080/nonexistent`
- 403: Попытка доступа без permissions
- 500: Внутренние ошибки сервера

### 3. API endpoints для дашборда
```bash
# Revenue данные
curl http://localhost:8080/admin/api/statistics/revenue

# Продукты
curl http://localhost:8080/admin/api/statistics/products

# Пользователи
curl http://localhost:8080/admin/api/statistics/users

# Категории
curl http://localhost:8080/admin/api/statistics/categories
```

## 📦 Технический стек

- **Backend**: Spring Boot 3.5.7, Spring Security
- **Frontend**: Thymeleaf, Bootstrap 5.3, Chart.js 4.4
- **Database**: SQLite with JPA
- **Logging**: SLF4J with Lombok @Slf4j

## 🎯 Возможности

✅ Профессиональное обслуживание ошибок с custom exceptions  
✅ Централизованная обработка исключений через @ControllerAdvice  
✅ SLF4J логирование всех ошибок  
✅ Красивые стилизованные error pages  
✅ Полный admin dashboard с интерактивными графиками  
✅ REST API endpoints для статистики  
✅ Responsive дизайн на Bootstrap  
✅ Автоматические расчёты метрик с error handling  

## 📝 Файлы, созданные в этой сессии

1. `src/main/java/com/example/Furniture/exception/FurnitureException.java`
2. `src/main/java/com/example/Furniture/exception/ResourceNotFoundException.java`
3. `src/main/java/com/example/Furniture/exception/InvalidCategoryException.java`
4. `src/main/java/com/example/Furniture/config/GlobalExceptionHandler.java`
5. `src/main/java/com/example/Furniture/service/AdminStatisticsService.java`
6. `src/main/java/com/example/Furniture/controller/AdminDashboardController.java`
7. `src/main/resources/templates/error/404.html`
8. `src/main/resources/templates/error/400.html`
9. `src/main/resources/templates/error/500.html`
10. `src/main/resources/templates/error/403.html`
11. `src/main/resources/templates/admin-dashboard.html`

Всё скомпилировано и протестировано ✅
