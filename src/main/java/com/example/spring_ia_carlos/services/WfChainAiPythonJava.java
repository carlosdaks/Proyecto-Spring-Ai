package com.example.spring_ia_carlos.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Clase que representa una cadena de procesamiento para migrar código Python a Java.
 * Utiliza un modelo de lenguaje para analizar, convertir y validar el código.
 */
@Service
public class WfChainAiPythonJava {

    /**
     * Cliente de chat utilizado para interactuar con el modelo de lenguaje.
     */
    private final ChatClient chatClient;

    /**
     * Constructor que inicializa la cadena de procesamiento con el cliente de chat.
     *
     * @param builder Constructor del cliente de chat.
     */
    public WfChainAiPythonJava(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /**
     * Conjunto de prompts que guían el proceso de migración de código Python a Java.
     * Cada prompt representa un paso en la cadena de procesamiento.
     */
    private static final String[] PASOS_MIGRACION = {

            // CAJA 1: Analizar Python
            """
    Eres un Arquitecto de Software Senior.

    Analiza el siguiente código Python.

    Explica:
    - Qué hace el programa.
    - Cuál es la lógica principal.
    - Qué funciones existen.
    - Qué estructuras de datos utiliza.
    - Qué entradas y salidas maneja.
    - Posibles casos especiales.

    Devuelve SOLO el análisis funcional y técnico.
    No escribas código.
    """,

            // CAJA 2: Convertir a Java
            """
    Eres un desarrollador Java Senior.

    Basándote EXCLUSIVAMENTE en el análisis recibido,
    genera una implementación equivalente en Java.

    Requisitos:
    - Utiliza Java moderno.
    - Sigue buenas prácticas.
    - Usa tipado explícito.
    - Mantén exactamente la misma lógica funcional.
    - Incluye imports necesarios.

    Devuelve SOLO el código Java.
    """,

            // CAJA 3: Validar la migración
            """
    Eres un Arquitecto de Software y Revisor de Código.

    Vas a recibir un código Java generado desde Python.

    Realiza una revisión completa:

    - Verifica que la lógica sea coherente.
    - Detecta posibles errores de compilación.
    - Detecta problemas de tipado.
    - Detecta errores comunes de migración Python → Java.
    - Comprueba que no se haya perdido funcionalidad.
    - Mejora nombres y legibilidad si es necesario.
    - Añade comentarios JavaDoc profesionales.

    Devuelve únicamente la versión final corregida y lista para producción.
    """
    };

    /**
     * Ejecuta la cadena de procesamiento para migrar el código Python proporcionado a Java.
     * @param codigoPythonInput Código Python a migrar.
     * @return Código Java resultante después de la migración.
     */
    public String ejecutarCadena(String codigoPythonInput) {

        int paso = 1;
        String respuestaActual = codigoPythonInput;

        System.out.println("\n=== INICIANDO MIGRACIÓN PYTHON -> JAVA ===");

        for (String promptCaja : PASOS_MIGRACION) {

            System.out.println("-> Ejecutando Caja " + paso + "...");

            String inputCombinado = promptCaja + "\n\nTexto a procesar:\n" + respuestaActual;

            respuestaActual = chatClient
                    .prompt(inputCombinado)
                    .call()
                    .content();

            System.out.println("✅ Caja " + paso + " completada.");
            System.out.println("Resultado temporal:\n" + respuestaActual + "\n-----------------");

            paso++;
        }
        return respuestaActual;
    }



}
