# Augustus Fabric

source augustus fabric 1.8.9

necesitas jdk 21 y ya gradle viene incluido de mi parte

```
./gradlew build
```

En Windows es `gradlew.bat build`. el build descarga cosas del servidor de mojang, así que tarda algo bastante en compilar después sale el jar

Además del mod para Fabric, el build genera un ejecutable todo-en-uno:

```
java -jar build/libs/augustus-fabric-0.0.28+mc1.8.9-all.jar
```

La primera vez extrae el runtime (Minecraft 1.8.9 + Fabric Loader + el mod) en `%LOCALAPPDATA%\AugustusFabric\runtime` y luego lo arranca. Usa la carpeta `.minecraft` del usuario y, si existe, las assets de `%APPDATA%\.minecraft\assets`.

Los mappings van dentro de la carpeta `mappings`, no tienes que buscar nada el anterior cuando lo estaba haciendo source no tenia mappings ni nada y fue un desvergue por que tuve que hacerlos desde 0 el código está con nombres intermediary de Calamus, por eso se ven clases tipo `C_...` y métodos `m_...`. así venía

compila bien almenos toda la lógica es la og en el juego no lo probe
