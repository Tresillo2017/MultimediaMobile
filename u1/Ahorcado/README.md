# Ahorcado

Práctica 2 de Programación multimedia y dispositivos móviles. El enunciado completo está en `Practica 2.pdf`.

Juego del ahorcado para Android (Kotlin, layouts XML con ConstraintLayout, ViewBinding):

- Se elige al azar una palabra de 5 letras de una lista (`res/values/palabras.xml`).
- Un campo de texto y el botón **Enviar** comprueban si la letra está en la palabra (`String.contains`).
- Cada acierto rellena las casillas de la palabra; cada fallo resta un intento (6 en total), se anota en **Errores** y cambia el dibujo del ahorcado.
- Al adivinar la palabra se muestra **¡¡¡ HAS GANADO !!!**; al agotar los intentos, **¡¡¡ HAS PERDIDO !!!** y se revela la palabra.
- El botón **Reset** empieza una partida nueva con otra palabra.
- La partida se conserva al girar el dispositivo (hay un layout específico para horizontal).

La lógica está en `Ahorcado.kt` (sin dependencias de Android) y tiene tests unitarios: `./gradlew testDebugUnitTest`.

La parte opcional del enunciado (palabras en Firebase) no está implementada.

Se entrega un PDF con la memoria (`memoria.pdf`, generado desde `memoria.Rmd`) y un `.zip` con el proyecto.
