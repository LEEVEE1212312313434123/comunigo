<?php

namespace App\Infrastructure\Services;

use Kreait\Firebase\Factory;
use Kreait\Firebase\Http\HttpClientOptions;
use Kreait\Firebase\Messaging\CloudMessage;
use Kreait\Firebase\Messaging\Notification;

class FirebaseFcmService
{
    private string $jsonPath;

    public function __construct(string $jsonPath)
    {
        $this->jsonPath = $jsonPath;
    }

    public function sendMulticast(array $tokens, string $title, string $body, array $data = []): bool
    {
        if (empty($tokens)) {
            return false;
        }

        if (!file_exists($this->jsonPath)) {
            throw new \Exception("Service account JSON file not found at: {$this->jsonPath}");
        }

        // Solución al cURL error 60 (SSL certificate problem) en entornos de desarrollo local
        $caBundlePath = realpath(__DIR__ . '/../../../config/cacert.pem');
        
        $httpClientOptions = HttpClientOptions::default();
        if ($caBundlePath && file_exists($caBundlePath)) {
            // Aquí inyectamos la opción 'verify' dentro del estándar que exige Kreait
            $httpClientOptions = $httpClientOptions->withGuzzleConfigOption('verify', $caBundlePath);
        }

        try {
            // Inicializa Firebase pasándole las opciones del cliente
            $factory = (new Factory)
                ->withServiceAccount($this->jsonPath)
                ->withHttpClientOptions($httpClientOptions);
                
            $messaging = $factory->createMessaging();

            // Convertir data a strings (Requerido por FCM HTTP v1)
            $stringData = [];
            foreach ($data as $key => $value) {
                $stringData[(string)$key] = (string)$value;
            }
            $stringData['type'] = 'sos_alert';

            // Crea la notificación visual obligatoria
            $notification = Notification::create($title, $body);

            foreach ($tokens as $token) {
                try {
                    // Prepara el mensaje con target 'token'
                    $message = CloudMessage::withTarget('token', $token)
                        ->withNotification($notification)
                        ->withData($stringData);

                    // Envía usando la librería Kreait (HTTP v1 internamente)
                    $messaging->send($message);
                    
                    // Si llega aquí, se envió
                    error_log("FCM: ¡Notificación enviada con éxito a $token!");
                    
                } catch (\Exception $e) {
                    // SI HAY UN ERROR, ESTO LO ESCRIBIRÁ EN EL LOG DE TU SERVIDOR
                    error_log("ERROR EN FCM para token $token: " . $e->getMessage());
                    // Lanzamos la excepción para obligar a PHP a responder HTTP 500
                    throw new \Exception("Error enviando FCM: " . $e->getMessage());
                }
            }

            return true;
        } catch (\Exception $e) {
            error_log("Fatal Error in sendMulticast: " . $e->getMessage());
            throw new \Exception("FCM Service Error: " . $e->getMessage());
        }
    }
}
