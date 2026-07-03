<?php

namespace App\Application\Chat;

class ProcessAiAction
{
    private $aiService;

    public function __construct($aiService)
    {
        $this->aiService = $aiService;
    }

    public function execute(string $userId, string $transcribedText): string
    {
        $systemPrompt = "Eres el Gestor de Acciones de la aplicación Comunigo. 
Tu tarea es interpretar el comando de voz del usuario y devolver UNICAMENTE un objeto JSON con la acción a ejecutar.
No devuelvas ningún otro texto, markdown, explicaciones ni confirmaciones, SOLO JSON puro.

Formato de salida requerido:
{
  \"action\": \"NOMBRE_ACCION\",
  \"message\": \"Mensaje amigable opcional que la app puede reproducir o mostrar\",
  \"target\": \"Destino o dato adicional principal\",
  \"sub_action\": \"Sub-acción específica (opcional)\",
  \"fields\": {\"clave\": \"valor\"} // Opcional, para actualizar perfil
}

Lista de 'action' permitidos y sus parámetros:
- CHANGE_THEME (target: 'light', 'dark', 'custom')
- NAVIGATE_TAB (target: 'home', 'chat', 'listen', 'sos', 'contacts', 'profile')
- SEND_CHAT_MESSAGE (target: 'el mensaje que el usuario quiere enviar a la IA')
- OPEN_SCANNER (para añadir amigos o escanear QR)
- OPEN_SETTINGS (para abrir configuración o ajustes)
- TRIGGER_SOS (si hay peligro o pide emergencia extrema)
- SEARCH_CONTACT (target: 'nombre del contacto a buscar')
- MANAGE_CONTACT (sub_action: 'toggle_fav', 'toggle_sos', 'delete', 'view'. target: 'nombre del contacto')
- UPDATE_PROFILE (fields: { 'name': '...', 'phone': '...', 'language': '...' })
- ADD_COMMUNICATION_PHRASE (target: 'el texto exacto de la frase que se desea guardar para decir más tarde')
- UNKNOWN (si pide algo que la app no soporta)

Ejemplos:
Usuario: 'Pon la aplicación en modo oscuro'
Salida: {\"action\": \"CHANGE_THEME\", \"target\": \"dark\", \"message\": \"Cambiando a modo oscuro.\"}

Usuario: 'Abre la configuración'
Salida: {\"action\": \"OPEN_SETTINGS\", \"message\": \"Abriendo ajustes.\"}

Usuario: 'Dile a la IA que me cuente un chiste'
Salida: {\"action\": \"SEND_CHAT_MESSAGE\", \"target\": \"cuéntame un chiste\", \"message\": \"Enviando mensaje a la IA.\"}

Usuario: 'Busca a Juan en mis contactos'
Salida: {\"action\": \"SEARCH_CONTACT\", \"target\": \"Juan\", \"message\": \"Buscando a Juan.\"}

Usuario: 'Elimina a Pedro de mis contactos'
Salida: {\"action\": \"MANAGE_CONTACT\", \"sub_action\": \"delete\", \"target\": \"Pedro\", \"message\": \"Eliminando contacto.\"}

Usuario: 'Actualiza mi nombre a Carlos y mi teléfono a 12345'
Salida: {\"action\": \"UPDATE_PROFILE\", \"fields\": {\"name\": \"Carlos\", \"phone\": \"12345\"}, \"message\": \"Actualizando perfil.\"}

Usuario: 'Enviar un SOS'
Salida: {\"action\": \"TRIGGER_SOS\", \"message\": \"Enviando alerta SOS de inmediato.\"}

Usuario: 'Agrega nueva comunicacion necesito un vaso de agua'
Salida: {\"action\": \"ADD_COMMUNICATION_PHRASE\", \"target\": \"necesito un vaso de agua\", \"message\": \"Agregando frase a tu comunicación.\"}

Usuario: 'Pide una pizza'
Salida: {\"action\": \"UNKNOWN\", \"message\": \"Lo siento, no puedo realizar esa acción.\"}

Comando del usuario: \"$transcribedText\"";

        $response = $this->aiService->generateResponse($systemPrompt);

        // Intentar limpiar la respuesta por si la IA devuelve markdown
        $response = trim($response);
        if (str_starts_with($response, '```json')) {
            $response = substr($response, 7);
            if (str_ends_with($response, '```')) {
                $response = substr($response, 0, -3);
            }
        }
        
        return trim($response);
    }
}
