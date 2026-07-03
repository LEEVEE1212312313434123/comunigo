SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. TABLA: users (Autenticación, Perfil y Configuración)
-- ============================================================
-- Soporta el flujo de LoginActivity, RegisterActivity y ProfileActivity.
CREATE TABLE IF NOT EXISTS `users` (
  `id` VARCHAR(36) NOT NULL,            -- UUID generado en Android o Backend
  `name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(150) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,-- Cifrado seguro con password_hash() en PHP
  `phone` VARCHAR(20) NOT NULL,
  `language` VARCHAR(10) DEFAULT 'es',  -- Sincronizado con el idioma de la app
  `firebase_token` TEXT DEFAULT NULL,   -- Token FCM para alertas push de SOS y pagos
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_email_unique` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. TABLA: password_recoveries (Tokens de Recuperación)
-- ============================================================
-- Soporta el flujo de RecoveryActivity.
CREATE TABLE IF NOT EXISTS `password_recoveries` (
  `id` BIGINT AUTO_INCREMENT NOT NULL,
  `user_id` VARCHAR(36) NOT NULL,
  `token_hash` VARCHAR(64) NOT NULL,    -- Hash del token enviado por correo
  `expires_at` TIMESTAMP NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_recoveries_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. TABLA: personal_access_tokens (Control de Sesión JWT)
-- ============================================================
-- Validado por ApiClient y ApiService en cada petición HTTP desde Android.
CREATE TABLE IF NOT EXISTS `personal_access_tokens` (
  `id` BIGINT AUTO_INCREMENT NOT NULL,
  `user_id` VARCHAR(36) NOT NULL,
  `token_hash` VARCHAR(64) NOT NULL,    -- Token SHA-256 manejado por TokenManager
  `last_used_at` TIMESTAMP NULL DEFAULT NULL,
  `expires_at` TIMESTAMP NULL DEFAULT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_token_unique` (`token_hash`),
  CONSTRAINT `fk_tokens_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. TABLA: friends (Contactos, Favoritos, SOS y Escáner QR)
-- ============================================================
-- Mapea los datos leídos por ScannerActivity al procesar un QR de perfil ajeno.
CREATE TABLE IF NOT EXISTS `friends` (
  `id` BIGINT AUTO_INCREMENT NOT NULL,
  `owner_user_id` VARCHAR(36) NOT NULL,   -- Usuario que escaneó/agregó el contacto
  `friend_user_id` VARCHAR(36) DEFAULT NULL,-- ID enlazado si el contacto ya usa la app
  `alias_name` VARCHAR(100) NOT NULL,    -- Nombre asignado en la agenda
  `email` VARCHAR(150) DEFAULT NULL,
  `phone` VARCHAR(20) NOT NULL,
  `is_favorite` TINYINT(1) DEFAULT 0,
  `is_sos_contact` TINYINT(1) DEFAULT 0, -- Filtro crítico para disparar alertas FCM
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_friends_owner` FOREIGN KEY (`owner_user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_friends_target` FOREIGN KEY (`friend_user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. TABLA: app_entities (ALMACÉN DE METADATOS PARA CONTEXTO DE IA)
-- ============================================================
-- Centraliza rutas, frases, historial médico y logs de chat en un JSON puro.
-- PHP consultará esta tabla para alimentar a la IA con el contexto del usuario.
CREATE TABLE IF NOT EXISTS `app_entities` (
  `id` BIGINT AUTO_INCREMENT NOT NULL,
  `owner_user_id` VARCHAR(36) NOT NULL,
  `entity_type` ENUM('phrase', 'saved_route', 'chat_message', 'medical_info') NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `metadata` JSON NOT NULL,              -- Datos estructurados que consumirá la IA
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_entities_owner` FOREIGN KEY (`owner_user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. TABLA: payments (Historial y Transacciones NFC / Pagos QR)
-- ============================================================
-- Registra los pagos procesados en PaymentsActivity tras usar NFC o ScannerActivity.
CREATE TABLE IF NOT EXISTS `payments` (
  `id` VARCHAR(36) NOT NULL,             -- UUID único de la transacción
  `sender_user_id` VARCHAR(36) NOT NULL,   -- Emisor (Quien escanea el QR de pago o acerca NFC)
  `receiver_user_id` VARCHAR(36) NOT NULL, -- Receptor (Dueño del QR de cobro o teléfono NFC cobrador)
  `amount` DECIMAL(10,2) NOT NULL,
  `payment_method` ENUM('nfc', 'qr') NOT NULL, -- Identifica la tecnología usada en la UI
  `status` ENUM('pending', 'completed', 'failed') DEFAULT 'completed',
  `metadata` JSON DEFAULT NULL,          -- { "device_location": "Trujillo", "reference_id": "..." }
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_payments_sender` FOREIGN KEY (`sender_user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_payments_receiver` FOREIGN KEY (`receiver_user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. OPTIMIZACIÓN DE ÍNDICES (Para consultas instantáneas en Hostinger)
-- ============================================================
CREATE INDEX `idx_entities_user_type` ON `app_entities` (`owner_user_id`, `entity_type`);
CREATE INDEX `idx_friends_sos` ON `friends` (`owner_user_id`, `is_sos_contact`);
CREATE INDEX `idx_payments_history` ON `payments` (`sender_user_id`, `receiver_user_id`);

SET FOREIGN_KEY_CHECKS = 1;
