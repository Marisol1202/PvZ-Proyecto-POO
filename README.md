# Plantas vs Zombies — Proyecto final de POO

## Cómo abrirlo
1. Descomprime el ZIP completo.
2. En Apache NetBeans usa File > Open Project y selecciona la carpeta PvZ (la que contiene nbproject y build.xml).
3. Ejecuta con Run Project (F6). El proyecto está configurado para JDK 21. No requiere librerías externas.

## Cómo jugar
- Start Adventure o Enter para empezar. Options permite ajustar la música y los efectos; Quit cierra el juego.
- Coloca plantas con el mouse o con 1 (lanzaguisantes), 2 (girasol), 3 (nuez), 4 (mina).
- Recoge los soles con clic. La pala (5) quita plantas sin devolver soles.
- P para pausa, M para silenciar audio y Esc para cancelar la selección.
- Tienes 100 soles de inicio y 50 segundos de preparación antes del primer enemigo. Las podadoras se activan por contacto y sólo se usan una vez por fila.
- Oleadas: 11, 15 y 19 enemigos (45 en total). Primera: 8 normales y 3 conos. Segunda: 7 normales, 5 conos, 2 cubetas y 1 bandera. Final: 6 normales, 7 conos, 5 cubetas y 1 bandera.
- La mina se activa al contacto en su fila y elimina a todos los enemigos vivos dentro de su radio de 1.15 casillas al estallar. Puede alcanzar una fila contigua si los enemigos están suficientemente cerca.
- Al eliminar al último zombie, recoge la nota para ver la carta y regresar al menú. Al perder, el zombie entra en la casa y el nivel se reinicia automáticamente.

## Por dónde empezar a leer el código
Todos los archivos Java están en src/PvZ. Incluyen comentarios en español que explican la función de la clase, los atributos importantes y las decisiones de lógica.
- Main y Juego: ventana, tablero y ciclo del videojuego.
- Entidad, Planta y Zombie: abstracción, encapsulamiento y herencia.
- Actualizable y Dibujable: interfaces.
- Girasol, Lanzaguisantes, Nuez, Mina y las variantes de Zombie: constructores, super, Override y polimorfismo.
- Oleada, Proyectil, Podadora, Sol, Pala: reglas y objetos del combate.
- MenuPrincipal, Recursos, Animacion, ParteZombie, AudioJuego: presentación y recursos.

## Verificación
Compilado con javac 21. Pruebas automatizadas: cantidades exactas de las tres rondas, armado de la mina, contacto y explosión múltiple (incluidas armaduras y una fila vecina; los enemigos fuera del radio sobreviven), activación de podadora, nota y retorno al menú. Se inspeccionó el render del menú con el nuevo LIIET y una sola calle. No se pudo reproducir audio en el entorno de pruebas ni verificar la dificultad mediante una partida completa manual.

Los gráficos y audios incluidos se basan en los recursos aportados para el proyecto; antes de distribuirlos públicamente, verificar sus permisos de uso.
