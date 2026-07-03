<?php

namespace App\Infrastructure\Services;

class OpenAiService
{
    private string $apiKey;

    public function __construct(string $apiKey)
    {
        $this->apiKey = $apiKey;
    }

    public function generateResponse(string $prompt): string
    {
        $url = 'https://api.openai.com/v1/chat/completions';
        
        $data = [
            'model' => 'gpt-4o-mini',
            'messages' => [
                ['role' => 'system', 'content' => $prompt]
            ],
            'temperature' => 0.7,
            'max_tokens' => 800
        ];

        $ch = curl_init($url);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));
        
        // Cargar certificado SSL local si existe
        $certPath = dirname(__DIR__, 3) . '/config/cacert.pem';
        if (file_exists($certPath)) {
            curl_setopt($ch, CURLOPT_CAINFO, $certPath);
        } else {
            // Fallback (solo dev) por si acaso no está
            curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);
        }
        
        curl_setopt($ch, CURLOPT_HTTPHEADER, [
            'Content-Type: application/json',
            'Authorization: Bearer ' . $this->apiKey
        ]);

        $response = curl_exec($ch);
        $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        
        if (curl_errno($ch)) {
            $error = curl_error($ch);
            curl_close($ch);
            throw new \Exception("Error en cURL: " . $error);
        }
        curl_close($ch);

        if ($httpCode >= 400) {
            throw new \Exception("Error de OpenAI API (Código $httpCode): " . $response);
        }

        $responseData = json_decode($response, true);
        if (isset($responseData['choices'][0]['message']['content'])) {
            return $responseData['choices'][0]['message']['content'];
        }

        return "Lo siento, no pude procesar la respuesta.";
    }
}
