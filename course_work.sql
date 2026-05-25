-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Хост: 127.0.0.1
-- Время создания: Май 26 2026 г., 01:45
-- Версия сервера: 10.4.32-MariaDB
-- Версия PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- База данных: `course_work`
--

-- --------------------------------------------------------

--
-- Структура таблицы `care_log_entries`
--

CREATE TABLE `care_log_entries` (
  `id` int(11) NOT NULL,
  `health_status` varchar(255) DEFAULT NULL,
  `image_path` varchar(255) DEFAULT NULL,
  `note` text DEFAULT NULL,
  `plant_height` float DEFAULT NULL,
  `timestamp` datetime(6) NOT NULL,
  `plant_id` int(11) NOT NULL,
  `action_type` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

-- --------------------------------------------------------

--
-- Структура таблицы `care_tasks`
--

CREATE TABLE `care_tasks` (
  `id` int(11) NOT NULL,
  `scheduled_date` date NOT NULL,
  `status` varchar(255) NOT NULL,
  `task_type` varchar(255) NOT NULL,
  `plant_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

-- --------------------------------------------------------

--
-- Структура таблицы `locations`
--

CREATE TABLE `locations` (
  `id` int(11) NOT NULL,
  `name` varchar(255) NOT NULL,
  `room_type` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Дамп данных таблицы `locations`
--

INSERT INTO `locations` (`id`, `name`, `room_type`) VALUES
(1, 'Подоконник в спальне', 'Спальня'),
(2, 'Полка в гостиной', 'Гостиная'),
(3, 'Шкаф', 'Кухня');

-- --------------------------------------------------------

--
-- Структура таблицы `plants`
--

CREATE TABLE `plants` (
  `id` int(11) NOT NULL,
  `custom_watering_interval` int(11) DEFAULT NULL,
  `date_added` date NOT NULL,
  `image_path` varchar(255) DEFAULT NULL,
  `is_active` bit(1) NOT NULL,
  `nickname` varchar(255) NOT NULL,
  `location_id` int(11) NOT NULL,
  `species_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

-- --------------------------------------------------------

--
-- Структура таблицы `species`
--

CREATE TABLE `species` (
  `id` int(11) NOT NULL,
  `common_name` varchar(255) NOT NULL,
  `feeding_interval` int(11) NOT NULL,
  `watering_interval` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Дамп данных таблицы `species`
--

INSERT INTO `species` (`id`, `common_name`, `feeding_interval`, `watering_interval`) VALUES
(1, 'Фикус Бенджамина', 31, 20),
(2, 'Роза Кустовая', 15, 6),
(3, 'Гиацинт', 30, 14),
(4, 'Стрелиция', 15, 10),
(5, 'Монтера', 20, 5);

-- --------------------------------------------------------

--
-- Структура таблицы `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `email` varchar(255) NOT NULL,
  `login` varchar(255) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

--
-- Индексы сохранённых таблиц
--

--
-- Индексы таблицы `care_log_entries`
--
ALTER TABLE `care_log_entries`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK1y8ihypgrehok0u9t3nfpwgej` (`plant_id`);

--
-- Индексы таблицы `care_tasks`
--
ALTER TABLE `care_tasks`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKav5vg2q2brggb3u76ytva35wt` (`plant_id`);

--
-- Индексы таблицы `locations`
--
ALTER TABLE `locations`
  ADD PRIMARY KEY (`id`);

--
-- Индексы таблицы `plants`
--
ALTER TABLE `plants`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK5hye1xwynw25ooks011v91djg` (`location_id`),
  ADD KEY `FK3o3bo53lvmnms6v5l84nnkk7q` (`species_id`),
  ADD KEY `FKobr4pknd4t8mj5brx0du97c3j` (`user_id`);

--
-- Индексы таблицы `species`
--
ALTER TABLE `species`
  ADD PRIMARY KEY (`id`);

--
-- Индексы таблицы `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  ADD UNIQUE KEY `UKow0gan20590jrb00upg3va2fn` (`login`);

--
-- AUTO_INCREMENT для сохранённых таблиц
--

--
-- AUTO_INCREMENT для таблицы `care_log_entries`
--
ALTER TABLE `care_log_entries`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT для таблицы `care_tasks`
--
ALTER TABLE `care_tasks`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT для таблицы `locations`
--
ALTER TABLE `locations`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT для таблицы `plants`
--
ALTER TABLE `plants`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT для таблицы `species`
--
ALTER TABLE `species`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT для таблицы `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Ограничения внешнего ключа сохраненных таблиц
--

--
-- Ограничения внешнего ключа таблицы `care_log_entries`
--
ALTER TABLE `care_log_entries`
  ADD CONSTRAINT `FK1y8ihypgrehok0u9t3nfpwgej` FOREIGN KEY (`plant_id`) REFERENCES `plants` (`id`);

--
-- Ограничения внешнего ключа таблицы `care_tasks`
--
ALTER TABLE `care_tasks`
  ADD CONSTRAINT `FKav5vg2q2brggb3u76ytva35wt` FOREIGN KEY (`plant_id`) REFERENCES `plants` (`id`);

--
-- Ограничения внешнего ключа таблицы `plants`
--
ALTER TABLE `plants`
  ADD CONSTRAINT `FK3o3bo53lvmnms6v5l84nnkk7q` FOREIGN KEY (`species_id`) REFERENCES `species` (`id`),
  ADD CONSTRAINT `FK5hye1xwynw25ooks011v91djg` FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`),
  ADD CONSTRAINT `FKobr4pknd4t8mj5brx0du97c3j` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
