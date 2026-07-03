<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Chat\ProcessAiChat;

class ChatController
{
    private ProcessAiChat $processAiChat;
    private \App\Application\Chat\ProcessAiAction $processAiAction;

    public function __construct(ProcessAiChat $processAiChat, \App\Application\Chat\ProcessAiAction $processAiAction)
    {
        $this->processAiChat = $processAiChat;
        $this->processAiAction = $processAiAction;
    }

    public function sendMessage(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $data = json_decode((string)$request->getBody(), true);
        
        $message = $data['message'] ?? '';

        if (empty($message)) {
            $response->getBody()->write(json_encode(['error' => 'Message is required']));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }

        try {
            $reply = $this->processAiChat->execute($userId, $message);
            $response->getBody()->write(json_encode(['reply' => $reply]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(500);
        }
    }

    public function processAction(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $data = json_decode((string)$request->getBody(), true);
        
        $text = $data['text'] ?? '';

        if (empty($text)) {
            $response->getBody()->write(json_encode(['error' => 'Text is required']));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }

        try {
            $jsonAction = $this->processAiAction->execute($userId, $text);
            $response->getBody()->write($jsonAction);
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['action' => 'ERROR', 'message' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(500);
        }
    }
}
