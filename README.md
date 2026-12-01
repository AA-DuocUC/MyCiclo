[README.md](https://github.com/user-attachments/files/35648271/README.md)
# MyCiclo — Bitácora digital y canal educativo para el monitoreo ovulatorio

**Asignatura:** DSY1105 · Desarrollo de Aplicaciones Móviles · Duoc UC, sede Viña del Mar
**Caso:** myCiclo SpA (FemTech, Concón) · **Plataforma:** Android (Kotlin + Jetpack Compose)

## Integrantes
- JoseCarvacho — Joce162
- HectoLeon — trompooo
- AbrahamAlvarado - AA-DuocUC

**Repositorio del microservicio (Spring Boot):** https://github.com/joce162/myciclo-api

---

## 1. Explicación del caso

myCiclo SpA es un emprendimiento FemTech chileno que desarrolla **EVA**, un dispositivo portátil y reutilizable basado en saliva. EVA incorpora un microscopio de 50 aumentos que permite observar el patrón de cristalización (similar a helechos) que aparece cuando el estrógeno aumenta antes de la ovulación. Ese patrón ayuda a reconocer el **inicio de la ventana fértil**.

**Problema:** las usuarias observan el patrón en el dispositivo, pero el registro diario (fecha, patrón, día del ciclo, síntomas) depende de métodos manuales o de la memoria. Esto provoca discontinuidad en el seguimiento, olvido de fechas clave y dificultad para comparar lo observado entre meses. Además, las instrucciones de uso están dispersas en manuales impresos y redes sociales.

**Necesidad:** una herramienta digital simple, enfocada en la privacidad, que acompañe el uso del dispositivo físico: una bitácora de seguimiento y un canal educativo.

> EVA es una herramienta de autoconocimiento y educación. No es un método anticonceptivo ni una evaluación clínica.

## 2. Solución propuesta

**MyCiclo** es una aplicación Android (MVP) que permite a la usuaria:

| Funcionalidad | Descripción |
|---|---|
| Registro y acceso | Registro e inicio de sesión (contraseña con hash) y modo invitado. |
| Diario diario | Registra día del ciclo, patrón observado (sin helechos / helechos / marcado), notas y una foto desde cámara o galería. |
| Ventana fértil | Calcula el seguimiento de 8 días a partir del primer patrón de helechos, tal como lo define EVA. |
| Calendario (bitácora) | Muestra los días registrados y su patrón, para comparar a lo largo de los meses. |
| Módulo educativo | Guías y preguntas frecuentes sobre EVA y el ciclo, descargadas desde el microservicio y guardadas para uso sin conexión. |
| Recordatorio diario | Notificación local configurable (hora y minutos) para realizar la observación. |
| Privacidad | Los datos del diario viven solo en el teléfono (Room) y la app bloquea capturas de pantalla. |

### Screenshot

1.login 
<img width="390" height="855" alt="image" src="https://github.com/user-attachments/assets/8707ab11-c51e-48c7-a46b-7c1bb9aa88e2" />
2.crear cuenta
<img width="318" height="882" alt="image" src="https://github.com/user-attachments/assets/05baf455-1e36-44fd-86d5-c5c196e9bc51" />
3. pantalla inciial
<img width="397" height="849" alt="image" src="https://github.com/user-attachments/assets/37c382d2-0f40-4c16-bf0c-c1fcf1e85b58" />
4.camara
<img width="383" height="845" alt="image" src="https://github.com/user-attachments/assets/9c427644-e33e-44a3-a6c1-7b67fb4987bc" />
5.modulo informacion
<img width="243" height="523" alt="image" src="https://github.com/user-attachments/assets/0f01fa82-4f6e-4f4c-bcdd-d2c99bf6e301" />
6.reccordatiorio diario
<img width="246" height="522" alt="image" src="https://github.com/user-attachments/assets/aeb0061c-9f15-42b1-bea7-216d6ff311b5" />
7.calendario
<img width="232" height="531" alt="image" src="https://github.com/user-attachments/assets/5835e995-fc72-4aa9-8e95-85a84eb5049e" />


### Arquitectura

La app sigue el patrón **MVVM**. Los datos personales quedan solo en el teléfono y el servidor solo entrega contenido educativo.

```mermaid
flowchart LR
    subgraph Telefono[Teléfono Android]
        UI[Jetpack Compose<br/>Pantallas] --> VM[ViewModels]
        VM --> REPO[Repositorios]
        REPO --> ROOM[(Room / SQLite<br/>usuarios, diario, calendario,<br/>guías y FAQ en caché)]
        REPO --> RET[Retrofit]
        ALARM[AlarmManager<br/>Notificación diaria]
    end
    subgraph AWS[AWS EC2]
        API[Spring Boot API REST<br/>/api/guias · /api/faqs]
    end
    RET -->|HTTP GET| API
```

### Flujo de datos del módulo educativo

```mermaid
sequenceDiagram
    participant U as Usuaria
    participant App as App MyCiclo
    participant DB as Room (local)
    participant API as API Spring Boot (AWS)
    U->>App: Abre Módulo educativo
    App->>DB: Lee guías y FAQ guardadas
    App->>API: GET /api/guias y /api/faqs
    alt Hay conexión
        API-->>App: JSON con el contenido
        App->>DB: Actualiza el contenido guardado
    else Sin conexión
        App-->>U: Muestra el contenido guardado y avisa
    end
```

## 3. Tecnologías
Kotlin · Jetpack Compose · Material Design 3 · MVVM · Room/SQLite · Retrofit · AlarmManager (notificaciones locales) · JUnit y kotlinx-coroutines-test · Spring Boot (Gradle) · AWS EC2 · GitHub.

## 4. Microservicio (Spring Boot)

Base URL: `http://3.210.11.39:8080/`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/guias` | Lista de guías educativas |
| GET | `/api/guias/{id}` | Detalle de una guía |
| GET | `/api/faqs` | Preguntas frecuentes |

El microservicio no guarda datos de las usuarias: el diario y el calendario permanecen en el teléfono por privacidad.

## 5. APK firmado
El APK firmado está en: `app/release/app-release.apk`

Para instalarlo: copiarlo al teléfono (o arrastrarlo al emulador) y abrirlo. Android puede pedir permiso para instalar apps de origen desconocido.

## 6. Cómo ejecutar el proyecto
1. Clonar este repositorio y abrirlo con **Android Studio**.
2. Esperar a que termine la sincronización de Gradle.
3. Crear un emulador (por ejemplo Pixel, Android 13 o superior) y presionar **Run**.
4. Para ver el contenido desde el servidor, el microservicio debe estar encendido. Si no hay conexión, la app muestra el contenido guardado.
5. Pruebas unitarias: clic derecho en `app/src/test/java/com/example/myciclo` y **Run Tests**.

## 7. Pruebas unitarias
Ubicadas en `app/src/test`: validaciones, utilidades de fechas, lógica de la ventana fértil (`DiarioViewModel`), `LoginViewModel`, `RegistroViewModel`, `EducacionRepository` y cálculo del recordatorio.


