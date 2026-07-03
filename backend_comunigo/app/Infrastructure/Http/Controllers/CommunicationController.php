<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Communication\SavePhrase;
use App\Application\Communication\ListPhrases;
use App\Application\Communication\UpdatePhrase;
use App\Application\Communication\DeletePhrase;

class CommunicationController
{
    private SavePhrase $savePhrase;
    private ListPhrases $listPhrases;
    private UpdatePhrase $updatePhrase;
    private DeletePhrase $deletePhrase;

    public function __construct(
        SavePhrase $savePhrase,
        ListPhrases $listPhrases,
        UpdatePhrase $updatePhrase,
        DeletePhrase $deletePhrase
    ) {
        $this->savePhrase = $savePhrase;
        $this->listPhrases = $listPhrases;
        $this->updatePhrase = $updatePhrase;
        $this->deletePhrase = $deletePhrase;
    }

    public function getPhrases(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');

        try {
            $entities = $this->listPhrases->execute($userId);
            
            $formatted = array_map(function($e) {
                return [
                    'id' => $e->getId(),
                    'owner_user_id' => $e->getOwnerUserId(),
                    'entity_type' => $e->getEntityType(),
                    'metadata' => $e->getMetadata(),
                    'created_at' => $e->getCreatedAt()
                ];
            }, $entities);

            $response->getBody()->write(json_encode([
                'status' => 'success',
                'data' => $formatted
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }

    public function savePhrase(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $data = json_decode((string)$request->getBody(), true) ?? [];

        try {
            $entity = $this->savePhrase->execute($userId, $data);
            
            $response->getBody()->write(json_encode([
                'status' => 'success',
                'data' => [
                    'id' => $entity->getId(),
                    'metadata' => $entity->getMetadata()
                ]
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(201);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }

    public function updatePhrase(Request $request, Response $response, array $args): Response
    {
        $userId = $request->getAttribute('user_id');
        $phraseId = (int)($args['id'] ?? 0);
        $data = json_decode((string)$request->getBody(), true) ?? [];

        try {
            $this->updatePhrase->execute($userId, $phraseId, $data);
            
            $response->getBody()->write(json_encode([
                'status' => 'success',
                'message' => 'Frase actualizada'
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }

    public function deletePhrase(Request $request, Response $response, array $args): Response
    {
        $userId = $request->getAttribute('user_id');
        $phraseId = (int)($args['id'] ?? 0);

        try {
            $this->deletePhrase->execute($userId, $phraseId);
            
            $response->getBody()->write(json_encode([
                'status' => 'success',
                'message' => 'Frase eliminada'
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }
}
