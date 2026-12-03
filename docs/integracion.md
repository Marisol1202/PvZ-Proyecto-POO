# Integración del proyecto del equipo
Base: PVZ_V2.zip, más las mejoras de PvZ_Proyecto_Completo.zip y PvZ_Menu_LIIET.zip.
Todas las 18 clases/interfaces originales siguen presentes. Algunas se adaptaron durante las mejoras anteriores.
En esta integración solo se sustituyen Juego.java y AudioJuego.java y se agrega MenuPrincipal.java respecto de PvZ_Proyecto_Completo.zip.
Se añade menu_liiet.png y pausa.wav recortado. La canción personalizada menu.wav no fue compartida; copiarla desde la instalación local a src/Audio/menu.wav. Sin ella se reproduce musica.wav.
Compilado con javac --release 21. No se probó el sonido en Windows ni se verificaron cambios locales posteriores.

## Comparación con el código del equipo
- Actualizable.java: sin cambios
- Animacion.java: sin cambios
- Dibujable.java: sin cambios
- Entidad.java: adaptado
- Girasol.java: adaptado
- Juego.java: adaptado
- Lanzaguisantes.java: sin cambios
- Main.java: sin cambios
- Mina.java: adaptado
- Nuez.java: sin cambios
- Planta.java: sin cambios
- Proyectil.java: adaptado
- Recursos.java: adaptado
- Sol.java: sin cambios
- Zombie.java: adaptado
- ZombieBalde.java: adaptado
- ZombieCono.java: adaptado
- ZombieNormal.java: adaptado

### Actualización del menú por capas
- Modificados únicamente `MenuPrincipal.java` y `Juego.java` respecto al ZIP LIIET completo anterior. En Juego solo se conecta el temporizador al menú y se ajusta el cursor. Las demás clases Java son idénticas.
- Recursos nuevos en `src/Sprites/Menu`: 59 fotogramas, estados de botones y capas del fondo. No se usa la imagen de menú plana anterior.
- Verificación: compilación Java 21 y prueba automatizada de secuencia completa 0–58, callback único y renderizado. El audio personalizado no está disponible en este entorno.


## Corrección del menú animado
Se modifica exclusivamente MenuPrincipal.java y recursos Sprites/Menu respecto al ZIP animado anterior. Cinco nubes se trasladan horizontalmente a distintas velocidades y reaparecen fuera del borde. Se usa el ancho completo del juego y se amplía la mano, sin omitir fotogramas. Compilación y pruebas de desplazamiento, reinicio de nube, secuencia de 59 fotogramas y zonas de clic realizadas con Java 21.

## V6 — Mano original de PC
- Reemplazo de la secuencia arcade por los recursos `Zombie_hand` del ZIP de General Sprites suministrado por el usuario.
- 25 poses originales de `Zombie_hand.reanim`, reconstruidas por capas con transformaciones e interpolación a 97 imágenes PNG; se aplica recorte de suelo y ajuste de escala.
- Movimiento de 2,6 s y pose final mantenida hasta los 5,201270833 s de `aventura.wav`. Es una adaptación temporal, no la velocidad nativa de 30 fps del archivo original.
- Se mantiene la sincronización con el reloj de audio de V5. El resto de clases y recursos de juego permanecen sin cambios.
- Prueba headless: 97 imágenes cargadas, renderizado de poses, transición única al superar la duración del sonido. Compilación Ant con JDK 21.
