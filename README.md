# LenteSur — Sistema de Gestión de Arriendo de Equipos

Evaluación Final Transversal (EFT) — **DSY1102 Programación Orientada a Objetos**

## Integrantes
* Fernanda Sepúlveda
* Gael Triviño

## Descripción del negocio
LenteSur es un negocio de arriendo de cámaras y luces para eventos y grabaciones. Hoy llevan los registros en planillas, lo que causa errores de cobro, códigos repetidos y desorden al devolver los equipos. Necesitan una aplicación de escritorio para registrar los equipos, ver su estado, asociarlos a un cliente y calcular el valor diario del arriendo.

## Propuesta del caso (resumen)
* **Elemento principal y tipos (C1):** Equipo (código único, marca, modelo, año entre 2015 y el año actual, precio base > 0). Tipos: **Cámara** (cantidad de lentes 1 a 4; tipo: foto o video) y **Luz** (potencia 10 a 1000 W; tipo: led o halógena).
* **Valor calculado (C2):** Valor diario de arriendo. Cámara: precio base + $5.000 por cada lente extra sobre 1. Luz: precio base + $3.000 si supera los 300 W.
* **Comportamiento común (C3):** Interfaz `Revisable` implementada por Cámara y Luz.
* **Entidad relacionada (C4):** Cliente (RUT, nombre, correo, teléfono), con relación de uno a muchos hacia los equipos.
* **Identificador único (C5):** Dos letras mayúsculas, guion y tres dígitos (ejemplos: `EQ-101`, `EQ-202`), único y no editable tras el registro.
* **Estados en orden (C6):** `Disponible` → `Arrendado` → `Devuelto`.
* **Parámetros para variantes (R2 y R3):** Máximo 3 equipos por cliente (R2) y máximo 5 cámaras y 5 luces no devueltas (R3).

## Variantes asignadas
* **Regla de negocio:** Pendiente de sorteo
* **Requisito de interfaz:** Pendiente de sorteo

## Estructura del repositorio
* `docs/`: Ficha de propuesta del caso de negocio y documentación.
* `database/`: Script SQL y Modelo Entidad-Relación (MER).
* `src/`: Código fuente de la aplicación JavaFX.
