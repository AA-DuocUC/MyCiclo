package com.example.myciclo.data

import com.example.myciclo.data.room.FaqEntity
import com.example.myciclo.data.room.GuiaEntity

/**
 * Contenido educativo incluido dentro de la app (basado en la guía oficial de EVA).
 * Se usa cuando no hay conexión con el servidor y todavía no se ha descargado nada.
 */
object EducacionSemilla {

    val guias = listOf(
        GuiaEntity(
            id = 1,
            titulo = "¿Qué es EVA?",
            resumen = "Test de ovulación en saliva, reutilizable, con microscopio 50x.",
            contenido = "EVA es un test de ovulación en saliva reutilizable. Integra un microscopio de aumento 50x para observar los patrones que se forman al secarse una muestra de saliva. Su propósito es entregar una señal visual que ayude a reconocer el inicio de la ventana fértil. Es un dispositivo de autoconocimiento y educación: no es una evaluación clínica, un tratamiento ni un método anticonceptivo.",
            categoria = "Dispositivo"
        ),
        GuiaEntity(
            id = 2,
            titulo = "El ciclo menstrual y el estrógeno",
            resumen = "Qué cambia a lo largo del mes y por qué el estrógeno es la señal clave.",
            contenido = "El ciclo menstrual es una secuencia coordinada por hormonas. Se cuenta desde el primer día de sangrado hasta el día anterior al siguiente sangrado. No todas las mujeres tienen ciclos de 28 días: la duración y el momento de la ovulación pueden variar.\n\nDurante la fase folicular, varios folículos se desarrollan en el ovario y uno se vuelve dominante, produciendo cantidades crecientes de estrógeno (principalmente estradiol). Cuando el estrógeno se mantiene elevado, el cerebro desencadena el aumento de la hormona luteinizante (LH), que conduce a la ovulación. Después de ovular predomina la progesterona.\n\nEVA no mide hormonas directamente: observa los efectos que el estrógeno tiene en la saliva.",
            categoria = "Ciclo"
        ),
        GuiaEntity(
            id = 3,
            titulo = "Saliva y patrones de cristalización",
            resumen = "Cómo el estrógeno modifica la saliva y forma patrones al secarse.",
            contenido = "Antes de la ovulación los estrógenos aumentan. Ese cambio puede modificar la concentración de sales de los fluidos corporales femeninos, incluida la saliva. Cuando una muestra se seca, pueden aparecer patrones de cristalización que se observan con aumento.\n\n• Sin helechos visibles: puntos, burbujas o estructuras desorganizadas.\n• Patrón de helechos: aparecen estructuras ramificadas similares a hojas de helecho.\n• Patrón de helechos marcado: estructuras densas y bien definidas.\n\nLos patrones no son idénticos entre sí: varían en densidad y forma. La lectura se hace observando la presencia de estructuras similares a helechos.",
            categoria = "Biomarcador"
        ),
        GuiaEntity(
            id = 4,
            titulo = "Uso de EVA en cuatro pasos",
            resumen = "Tomar, secar, observar y registrar.",
            contenido = "1. Tomar: deposita una pequeña muestra de saliva, tomada desde una lengua limpia, en el portaobjeto.\n2. Secar: espera a que la muestra se seque por completo (aproximadamente una hora).\n3. Observar: enciende EVA y mira el patrón con el aumento 50x.\n4. Registrar: anota el resultado en la bitácora y relaciónalo con el seguimiento de tu ciclo.",
            categoria = "Dispositivo"
        ),
        GuiaEntity(
            id = 5,
            titulo = "La ventana fértil de 8 días",
            resumen = "El seguimiento comienza con el primer helecho y dura ocho días.",
            contenido = "La fertilidad no ocurre solo el día de la ovulación. En EVA, el seguimiento de la ventana fértil comienza cuando aparece el primer patrón de helechos y se mantiene durante los ocho días siguientes.\n\nUn patrón de helechos indica un cambio compatible con la cercanía de la ventana fértil; no predice con exactitud un día único de ovulación, pero da el tiempo suficiente para poder gestionar la fertilidad. EVA identifica el inicio de la ventana fértil, pero no confirma por sí sola que la ovulación ya ocurrió.",
            categoria = "Ciclo"
        ),
        GuiaEntity(
            id = 6,
            titulo = "Cuidado del dispositivo",
            resumen = "Limpieza, batería y recomendaciones de mantención.",
            contenido = "El lente y el portaobjeto son de vidrio: límpialos con un paño, no con agua. EVA es reutilizable y funciona con batería de litio, con carga por USB C.",
            categoria = "Dispositivo"
        ),
        GuiaEntity(
            id = 7,
            titulo = "Alcances y límites de EVA",
            resumen = "Qué puede y qué no puede hacer el dispositivo.",
            contenido = "EVA es una herramienta de autoconocimiento y educación. No es un método anticonceptivo, no constituye una evaluación clínica ni un tratamiento, y no reemplaza la consulta con un profesional de la salud ante dudas sobre tu salud o fertilidad.",
            categoria = "Importante"
        )
    )

    val faqs = listOf(
        FaqEntity(
            id = 1,
            pregunta = "¿EVA mide mis hormonas?",
            respuesta = "No. EVA no mide hormonas directamente; permite observar los efectos que el estrógeno tiene en la saliva."
        ),
        FaqEntity(
            id = 2,
            pregunta = "¿EVA sirve como método anticonceptivo?",
            respuesta = "No. EVA es una herramienta de autoconocimiento y educación, y no es un método anticonceptivo."
        ),
        FaqEntity(
            id = 3,
            pregunta = "¿Cuánto debo esperar para observar la muestra?",
            respuesta = "La muestra se deja secar por completo, aproximadamente una hora, antes de mirarla con el microscopio."
        ),
        FaqEntity(
            id = 4,
            pregunta = "¿Qué muestra debo usar?",
            respuesta = "Saliva tomada desde una lengua limpia, depositada en el portaobjeto de vidrio."
        ),
        FaqEntity(
            id = 5,
            pregunta = "¿Cuánto dura la ventana fértil que registra EVA?",
            respuesta = "El seguimiento comienza con el primer patrón de helechos y se mantiene durante los ocho días siguientes."
        ),
        FaqEntity(
            id = 6,
            pregunta = "¿Un patrón de helechos significa que ya ovulé?",
            respuesta = "No necesariamente. Indica un cambio compatible con la cercanía de la ventana fértil, pero no confirma por sí solo que la ovulación ya ocurrió ni predice un día exacto."
        ),
        FaqEntity(
            id = 7,
            pregunta = "¿Todos los ciclos duran 28 días?",
            respuesta = "No. La duración del ciclo y el momento de la ovulación pueden variar entre personas y entre ciclos."
        ),
        FaqEntity(
            id = 8,
            pregunta = "¿Cómo limpio el dispositivo?",
            respuesta = "Con un paño. El lente y el portaobjeto son de vidrio y no se limpian con agua."
        )
    )
}
